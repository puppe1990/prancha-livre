package br.com.pranchalivre.app.speech

import br.com.pranchalivre.app.domain.Card
import kotlinx.coroutines.flow.StateFlow
import java.io.File

enum class VoiceState {
    LOADING,
    READY,
    LANGUAGE_MISSING,
    ENGINE_MISSING,
    ERROR,
}

data class TestResult(
    val cardId: String,
    val label: String,
    val ok: Boolean,
    val message: String? = null,
)

interface Speaker {
    val state: StateFlow<VoiceState>
    val speakingCardId: StateFlow<String?>
    val isSpeaking: StateFlow<Boolean>

    fun speak(card: Card, audioFile: File?)

    fun speakText(text: String)

    fun stop()

    suspend fun testAll(cards: List<Card>, audioFile: (Card) -> File?): List<TestResult>

    fun reinitialize()

    fun release()
}
