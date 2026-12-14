package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AudioRecorderHelper
import com.example.data.ai.ChatTurnMessage
import com.example.data.ai.GeminiChatModel
import com.example.data.ai.GeminiPersona
import com.example.data.ai.GroundedAiResult
import com.example.data.ai.NexusAiStudioRepository
import com.example.data.remote.AiSessionLogDoc
import com.example.data.remote.FirestoreSyncRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "NexusAiStudioVM"

sealed interface StudioOpState<out T> {
    data object Idle : StudioOpState<Nothing>
    data class Loading(val label: String) : StudioOpState<Nothing>
    data class Success<T>(val data: T) : StudioOpState<T>
    data class Error(val message: String) : StudioOpState<Nothing>
}

data class GeneratedImageOutput(
    val bitmap: Bitmap,
    val caption: String?,
    val prompt: String
)

class NexusAiStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepo = NexusAiStudioRepository(application)
    private val syncRepo = FirestoreSyncRepository(application)
    private val audioRecorder = AudioRecorderHelper(application)

    private var chatSession: Chat? = null
    private var chatJob: Job? = null
    private var groundingJob: Job? = null
    private var imageJob: Job? = null
    private var audioJob: Job? = null

    private val _selectedModel = MutableStateFlow(GeminiChatModel.FLASH_38)
    val selectedModel: StateFlow<GeminiChatModel> = _selectedModel.asStateFlow()

    private val _selectedPersona = MutableStateFlow(GeminiPersona.OPS_ARCHITECT)
    val selectedPersona: StateFlow<GeminiPersona> = _selectedPersona.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatTurnMessage>>(
        listOf(
            ChatTurnMessage(
                id = "welcome",
                isUser = false,
                text = "Hola. Soy el asistente Gemini de Nexus Ops Pro. Puedes consultarme sobre ventas, inventario, alcaldías LOPPM, rutas GPS o automatización.",
                modelLabel = GeminiChatModel.FLASH_38.label
            )
        )
    )
    val chatMessages: StateFlow<List<ChatTurnMessage>> = _chatMessages.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _groundingState = MutableStateFlow<StudioOpState<GroundedAiResult>>(StudioOpState.Idle)
    val groundingState: StateFlow<StudioOpState<GroundedAiResult>> = _groundingState.asStateFlow()

    private val _imageState = MutableStateFlow<StudioOpState<GeneratedImageOutput>>(StudioOpState.Idle)
    val imageState: StateFlow<StudioOpState<GeneratedImageOutput>> = _imageState.asStateFlow()

    private val _referenceBitmap = MutableStateFlow<Bitmap?>(null)
    val referenceBitmap: StateFlow<Bitmap?> = _referenceBitmap.asStateFlow()

    private val _isRecordingAudio = MutableStateFlow(false)
    val isRecordingAudio: StateFlow<Boolean> = _isRecordingAudio.asStateFlow()

    private val _audioState = MutableStateFlow<StudioOpState<String>>(StudioOpState.Idle)
    val audioState: StateFlow<StudioOpState<String>> = _audioState.asStateFlow()

    val aiSessionLogs: StateFlow<List<AiSessionLogDoc>> =
        (Firebase.auth.currentUser?.uid?.let { syncRepo.observeAiLogs(it) }
            ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectModel(model: GeminiChatModel) {
        if (_selectedModel.value != model) {
            _selectedModel.value = model
            chatSession = null
        }
    }

    fun selectPersona(persona: GeminiPersona) {
        if (_selectedPersona.value != persona) {
            _selectedPersona.value = persona
            chatSession = null
        }
    }

    fun clearChat() {
        chatJob?.cancel()
        chatSession = null
        _isChatStreaming.value = false
        _chatError.value = null
        _chatMessages.value = listOf(
            ChatTurnMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = "Nueva conversación iniciada con ${_selectedModel.value.label} (${_selectedPersona.value.label}).",
                modelLabel = _selectedModel.value.label
            )
        )
    }

    fun sendChatMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank() || _isChatStreaming.value) return
        _chatError.value = null
        val model = _selectedModel.value
        val persona = _selectedPersona.value

        val userMsg = ChatTurnMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = prompt
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val priorHistory = _chatMessages.value.filter { it.id != "welcome" }
        _chatMessages.value = _chatMessages.value + userMsg + ChatTurnMessage(
            id = assistantMsgId,
            isUser = false,
            text = "...",
            modelLabel = model.label
        )

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            _isChatStreaming.value = true
            try {
                val activeChat = chatSession ?: aiRepo.createChatSession(model, persona, priorHistory).also {
                    chatSession = it
                }
                var finalAnswer = ""
                aiRepo.streamChatMessage(activeChat, prompt).collect { partial ->
                    finalAnswer = partial
                    updateAssistantMessage(assistantMsgId, partial)
                }
                logCloud("CHAT", model.modelId, prompt, finalAnswer)
            } catch (e: TimeoutCancellationException) {
                _chatError.value = "Tiempo de espera agotado (60s) con ${model.label}."
                removeEmptyAssistantPlaceholder(assistantMsgId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat error", e)
                _chatError.value = e.localizedMessage ?: "Error en el chat de Gemini."
                removeEmptyAssistantPlaceholder(assistantMsgId)
            } finally {
                _isChatStreaming.value = false
            }
        }
    }

    private fun updateAssistantMessage(id: String, text: String) {
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg.id == id) msg.copy(text = text) else msg
        }
    }

    private fun removeEmptyAssistantPlaceholder(id: String) {
        _chatMessages.value = _chatMessages.value.filterNot { it.id == id && it.text == "..." }
    }

    fun runGoogleSearchGrounding(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return
        groundingJob?.cancel()
        groundingJob = viewModelScope.launch {
            _groundingState.value = StudioOpState.Loading("Consultando Google Search en tiempo real...")
            try {
                val result = aiRepo.queryWithGoogleSearch(clean)
                _groundingState.value = StudioOpState.Success(result)
                logCloud("SEARCH", "gemini-3.8-flash", clean, result.text)
            } catch (e: TimeoutCancellationException) {
                _groundingState.value = StudioOpState.Error("La búsqueda con Google superó 60s.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Search grounding failed", e)
                _groundingState.value = StudioOpState.Error(e.localizedMessage ?: "Error consultando Google Search.")
            }
        }
    }

    fun runGoogleMapsGrounding(query: String, lat: Double, lng: Double) {
        val clean = query.trim()
        if (clean.isBlank()) return
        groundingJob?.cancel()
        groundingJob = viewModelScope.launch {
            _groundingState.value = StudioOpState.Loading("Consultando lugares en Google Maps...")
            try {
                val result = aiRepo.queryWithGoogleMaps(clean, lat, lng)
                _groundingState.value = StudioOpState.Success(result)
                logCloud("MAPS", "gemini-3.8-flash", "$clean ($lat,$lng)", result.text)
            } catch (e: TimeoutCancellationException) {
                _groundingState.value = StudioOpState.Error("La consulta de Google Maps superó 60s.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Maps grounding failed", e)
                _groundingState.value = StudioOpState.Error(e.localizedMessage ?: "Error consultando Google Maps.")
            }
        }
    }

    fun setReferenceImageUri(context: Context, uri: Uri?) {
        if (uri == null) {
            _referenceBitmap.value = null
            return
        }
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val src = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(src) { d, _, _ -> d.isMutableRequired = false }
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    }
                }
            }.onSuccess { bmp ->
                _referenceBitmap.value = bmp
            }.onFailure { err ->
                _imageState.value = StudioOpState.Error("No se pudo cargar la foto de referencia: ${err.localizedMessage}")
            }
        }
    }

    fun generateOrEditImage(prompt: String, aspectRatio: AspectRatio) {
        val clean = prompt.trim()
        if (clean.isBlank()) return
        imageJob?.cancel()
        imageJob = viewModelScope.launch {
            val ref = _referenceBitmap.value
            _imageState.value = StudioOpState.Loading(
                if (ref != null) "Editando imagen con Nano Banana 2.1..." else "Generando imagen con Nano Banana 2.1..."
            )
            try {
                val (bmp, caption) = aiRepo.generateOrEditImage(clean, ref, aspectRatio)
                _imageState.value = StudioOpState.Success(GeneratedImageOutput(bmp, caption, clean))
                logCloud("IMAGE", "gemini-nano-banana-2.1", clean, caption ?: "Imagen generada (${bmp.width}x${bmp.height})")
            } catch (e: TimeoutCancellationException) {
                _imageState.value = StudioOpState.Error("La generación de imagen superó 75s.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation error", e)
                _imageState.value = StudioOpState.Error(e.localizedMessage ?: "Error generando imagen con Nano Banana 2.1.")
            }
        }
    }

    fun startVoiceRecording() {
        if (_isRecordingAudio.value) return
        runCatching {
            audioRecorder.startRecording()
            _isRecordingAudio.value = true
            _audioState.value = StudioOpState.Idle
        }.onFailure { err ->
            Log.e(TAG, "Voice recorder start error", err)
            _audioState.value = StudioOpState.Error(err.localizedMessage ?: "No se pudo iniciar el micrófono.")
        }
    }

    fun stopAndTranscribeVoice() {
        if (!_isRecordingAudio.value) return
        _isRecordingAudio.value = false
        audioJob?.cancel()
        audioJob = viewModelScope.launch {
            _audioState.value = StudioOpState.Loading("Procesando y transcribiendo audio con Gemini...")
            try {
                val audioBytes = withContext(Dispatchers.IO) {
                    audioRecorder.stopAndReadBytes()
                }
                val transcript = aiRepo.transcribeAudio(audioBytes)
                _audioState.value = StudioOpState.Success(transcript)
                logCloud("AUDIO", "gemini-3.8-flash", "Nota de voz (${audioBytes.size / 1024} KB)", transcript)
            } catch (e: TimeoutCancellationException) {
                _audioState.value = StudioOpState.Error("La transcripción de audio expiró.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audio transcription failed", e)
                _audioState.value = StudioOpState.Error(e.localizedMessage ?: "Error transcribiendo el audio.")
            }
        }
    }

    private fun logCloud(mode: String, model: String, prompt: String, responsePreview: String) {
        if (syncRepo.currentUidOrNull() == null) return
        viewModelScope.launch {
            syncRepo.logAiSession(mode, model, prompt.take(500), responsePreview.take(1500))
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder.cancelRecording()
    }
}
