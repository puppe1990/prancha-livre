package br.com.pranchalivre.app.speech

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class ClipRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null

    val isRecording: Boolean
        get() = recorder != null

    fun start(output: File): Boolean {
        cancel()
        return try {
            val created = createRecorder()
            created.setAudioSource(MediaRecorder.AudioSource.MIC)
            created.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            created.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            created.setAudioChannels(1)
            created.setAudioSamplingRate(44_100)
            created.setAudioEncodingBitRate(96_000)
            created.setOutputFile(output.absolutePath)
            created.prepare()
            created.start()
            recorder = created
            currentFile = output
            true
        } catch (error: Exception) {
            output.delete()
            recorder = null
            currentFile = null
            false
        }
    }

    fun stop(): File? {
        val active = recorder ?: return null
        val file = currentFile
        recorder = null
        currentFile = null
        return try {
            active.stop()
            active.release()
            file?.takeIf { it.exists() && it.length() > 0 }
        } catch (error: Exception) {
            runCatching { active.release() }
            file?.delete()
            null
        }
    }

    fun cancel() {
        val active = recorder
        val file = currentFile
        recorder = null
        currentFile = null
        runCatching { active?.stop() }
        runCatching { active?.release() }
        file?.delete()
    }

    private fun createRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
}
