package br.com.pranchalivre.app.platform

import android.content.Context
import android.content.Intent
import android.provider.Settings

fun openTtsSettings(context: Context) {
    val opened = runCatching {
        context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
    }.isSuccess
    if (!opened) runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
}

fun openSoundSettings(context: Context) {
    runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
}
