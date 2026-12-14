package com.example.data.ai

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AudioRecorderHelper(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording(): File {
        stopRecordingInternal(deleteOnError = true)
        val file = File(context.cacheDir, "nexus_voice_${System.currentTimeMillis()}.m4a")
        val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        try {
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setMaxDuration(120_000)
                setMaxFileSize(18L * 1024L * 1024L)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            outputFile = file
            return file
        } catch (e: Exception) {
            runCatching { mediaRecorder.release() }
            runCatching { file.delete() }
            recorder = null
            outputFile = null
            throw e
        }
    }

    fun stopAndReadBytes(): ByteArray {
        val file = outputFile
        stopRecordingInternal(deleteOnError = false)
        if (file == null || !file.exists() || file.length() == 0L) {
            throw IllegalStateException("No se capturó audio válido desde el micrófono.")
        }
        val bytes = file.readBytes()
        runCatching { file.delete() }
        if (bytes.size > 19 * 1024 * 1024) {
            throw IllegalStateException("El audio excede el límite de 19 MB para transcripción inline.")
        }
        return bytes
    }

    fun cancelRecording() {
        stopRecordingInternal(deleteOnError = true)
    }

    private fun stopRecordingInternal(deleteOnError: Boolean) {
        val r = recorder
        recorder = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.release() }
        }
        if (deleteOnError) {
            outputFile?.let { runCatching { it.delete() } }
            outputFile = null
        }
    }
}
