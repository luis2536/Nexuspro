package com.example.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.util.ensureDefaultFirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.RetrievalConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.ToolConfig
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import com.google.firebase.ai.type.LatLng as AiLatLng

private const val TAG = "NexusAiStudioRepo"

enum class GeminiChatModel(val modelId: String, val label: String) {
    FLASH_38("gemini-3.8-flash", "Gemini 3.8 Flash"),
    FLASH_LITE_35("gemini-3.5-flash-lite", "Gemini 3.5 Lite"),
    ARGON_4("gemini-4-argon", "Gemini 4 Argon")
}

enum class GeminiPersona(val label: String, val systemInstruction: String) {
    OPS_ARCHITECT(
        label = "Arquitecto Ops & Web3",
        systemInstruction = "Eres el Arquitecto Técnico de Nexus Ops Pro. Responde en español claro, preciso y orientado a operación comercial, logística GPS, inventario y automatización."
    ),
    MAYOR_LOPPM(
        label = "Asesor Alcaldía LOPPM",
        systemInstruction = "Eres Asesor Municipal experto en la LOPPM de Venezuela para City Smart. Responde en español ejecutivo con base legal, tributaria y operativa."
    ),
    GROWTH_SALES(
        label = "Director Ventas & Redes",
        systemInstruction = "Eres Director Comercial y Marketing en Venezuela. Redacta promociones, estrategias de ventas y respuestas rápidas en español."
    )
}

enum class GroundingSourceType(val label: String) {
    GOOGLE_SEARCH("Google Search"),
    GOOGLE_MAPS("Google Maps")
}

data class GroundedWebLink(
    val title: String,
    val uri: String,
    val domain: String
)

data class GroundedMapPlace(
    val title: String,
    val uri: String,
    val placeId: String
)

data class GroundedAiResult(
    val sourceType: GroundingSourceType,
    val text: String,
    val searchQueries: List<String> = emptyList(),
    val webLinks: List<GroundedWebLink> = emptyList(),
    val mapPlaces: List<GroundedMapPlace> = emptyList(),
    val searchEntryPointHtml: String? = null
)

data class ChatTurnMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modelLabel: String = ""
)

class NexusAiStudioRepository(private val context: Context) {

    private fun requireFirebaseReady() {
        if (ensureDefaultFirebaseApp(context.applicationContext) == null) {
            throw IllegalStateException("FirebaseApp no inicializado en este dispositivo.")
        }
    }

    fun createChatSession(
        model: GeminiChatModel,
        persona: GeminiPersona,
        historyTurns: List<ChatTurnMessage>
    ): Chat {
        requireFirebaseReady()
        val level = when (model) {
            GeminiChatModel.FLASH_LITE_35 -> ThinkingLevel.MINIMAL
            GeminiChatModel.FLASH_38, GeminiChatModel.ARGON_4 -> ThinkingLevel.LOW
        }
        val generativeModel = Firebase.ai.generativeModel(
            modelName = model.modelId,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(persona.systemInstruction) }
        )
        val sdkHistory: List<Content> = historyTurns
            .filter { it.text.isNotBlank() }
            .takeLast(14)
            .map { turn ->
                content(role = if (turn.isUser) "user" else "model") {
                    text(turn.text)
                }
            }
        return generativeModel.startChat(history = sdkHistory)
    }

    fun streamChatMessage(chat: Chat, userPrompt: String): Flow<String> = flow {
        val sb = StringBuilder()
        withTimeout(60_000L) {
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val partText = chunk.text.orEmpty()
                if (partText.isNotEmpty()) {
                    sb.append(partText)
                    emit(sb.toString())
                }
            }
        }
        if (sb.isBlank()) {
            throw IllegalStateException("Gemini devolvió una respuesta vacía.")
        }
    }

    suspend fun queryWithGoogleSearch(prompt: String): GroundedAiResult {
        requireFirebaseReady()
        return try {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-3.8-flash",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                },
                tools = listOf(Tool.googleSearch())
            )
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val meta = response.candidates.firstOrNull()?.groundingMetadata
            val webLinks = meta?.groundingChunks.orEmpty().mapNotNull { chunk ->
                val w = chunk.web ?: return@mapNotNull null
                val uri = w.uri ?: return@mapNotNull null
                GroundedWebLink(
                    title = w.title ?: w.domain ?: uri,
                    uri = uri,
                    domain = w.domain ?: ""
                )
            }
            GroundedAiResult(
                sourceType = GroundingSourceType.GOOGLE_SEARCH,
                text = response.text ?: "Sin respuesta textual de Google Search Grounding.",
                searchQueries = meta?.webSearchQueries.orEmpty(),
                webLinks = webLinks,
                searchEntryPointHtml = meta?.searchEntryPoint?.renderedContent
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Google Search grounding timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Search grounding failed", e)
            throw e
        }
    }

    suspend fun queryWithGoogleMaps(
        prompt: String,
        lat: Double,
        lng: Double
    ): GroundedAiResult {
        requireFirebaseReady()
        return try {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-3.8-flash",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                },
                tools = listOf(Tool.googleMaps()),
                toolConfig = ToolConfig(
                    retrievalConfig = RetrievalConfig.builder()
                        .setLatLng(AiLatLng(lat, lng))
                        .setLanguageCode("es")
                        .build()
                )
            )
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val meta = response.candidates.firstOrNull()?.groundingMetadata
            val mapPlaces = meta?.groundingChunks.orEmpty().mapNotNull { chunk ->
                val m = chunk.maps ?: return@mapNotNull null
                val uri = m.uri ?: return@mapNotNull null
                GroundedMapPlace(
                    title = m.title ?: "Ubicación Google Maps",
                    uri = uri,
                    placeId = m.placeId ?: ""
                )
            }
            val webLinks = meta?.groundingChunks.orEmpty().mapNotNull { chunk ->
                val w = chunk.web ?: return@mapNotNull null
                val uri = w.uri ?: return@mapNotNull null
                GroundedWebLink(
                    title = w.title ?: uri,
                    uri = uri,
                    domain = w.domain ?: ""
                )
            }
            GroundedAiResult(
                sourceType = GroundingSourceType.GOOGLE_MAPS,
                text = response.text ?: "Sin lugares encontrados para las coordenadas dadas.",
                mapPlaces = mapPlaces,
                webLinks = webLinks
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Google Maps grounding timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Maps grounding failed", e)
            throw e
        }
    }

    suspend fun generateOrEditImage(
        prompt: String,
        referenceBitmap: Bitmap? = null,
        aspectRatio: AspectRatio = AspectRatio.SQUARE_1x1
    ): Pair<Bitmap, String?> {
        requireFirebaseReady()
        return try {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-nano-banana-2.1",
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.IMAGE, ResponseModality.TEXT)
                    imageConfig = ImageConfig.builder()
                        .setAspectRatio(aspectRatio)
                        .setImageSize(ImageSize.SIZE_1K)
                        .build()
                }
            )
            val response = withTimeout(75_000L) {
                if (referenceBitmap != null) {
                    val scaled = scaleBitmapIfNeeded(referenceBitmap, 1024)
                    model.generateContent(
                        content {
                            image(scaled)
                            text(prompt)
                        }
                    )
                } else {
                    model.generateContent(prompt)
                }
            }
            val imageBitmap = response.candidates.firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
                ?.image
                ?: throw IllegalStateException(
                    "El modelo Nano Banana 2.1 no devolvió una imagen generada."
                )
            imageBitmap to response.text
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Image generation timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Image generation failed", e)
            throw e
        }
    }

    suspend fun transcribeAudio(
        audioBytes: ByteArray,
        mimeType: String = "audio/mp4",
        instruction: String = "Transcribe literalmente en español el siguiente audio operativo y añade un resumen ejecutivo breve con acciones clave:"
    ): String {
        requireFirebaseReady()
        return try {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-3.8-flash",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                }
            )
            val inputContent = content {
                inlineData(audioBytes, mimeType)
                text(instruction)
            }
            val response = withTimeout(60_000L) {
                model.generateContent(inputContent)
            }
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("No se obtuvo transcripción de audio desde Gemini.")
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Audio transcription timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Audio transcription failed", e)
            throw e
        }
    }

    private fun scaleBitmapIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / w.toFloat(), maxDim.toFloat() / h.toFloat())
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }
}
