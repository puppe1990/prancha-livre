package br.com.pranchalivre.app.platform

import android.content.Context
import android.media.AudioManager

class MediaVolumeProbe(context: Context) {
    private val audioManager = context.applicationContext.getSystemService(
        Context.AUDIO_SERVICE
    ) as AudioManager

    fun isMuted(): Boolean = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0

    fun levelText(): String {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        return "$current/$max"
    }
}
