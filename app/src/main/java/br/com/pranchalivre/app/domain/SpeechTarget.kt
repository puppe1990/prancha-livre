package br.com.pranchalivre.app.domain

data class SpeechTarget(
    val text: String,
    val audioFile: String?,
)

fun spokenTextFor(card: Card): String {
    val spoken = card.spokenText?.trim()
    return if (spoken.isNullOrEmpty()) card.label else spoken
}

fun speechTargetFor(card: Card): SpeechTarget = SpeechTarget(
    text = spokenTextFor(card),
    audioFile = card.audioFile,
)
