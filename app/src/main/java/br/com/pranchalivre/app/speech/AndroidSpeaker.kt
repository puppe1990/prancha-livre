package br.com.pranchalivre.app.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.spokenTextFor
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull

class AndroidSpeaker(context: Context) : Speaker {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val focusRequest: AudioFocusRequest = AudioFocusRequest.Builder(
        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
    )
        .setAudioAttributes(audioAttributes)
        .setOnAudioFocusChangeListener { }
        .build()

    private val _state = MutableStateFlow(VoiceState.LOADING)
    override val state: StateFlow<VoiceState> = _state.asStateFlow()

    private val _speakingCardId = MutableStateFlow<String?>(null)
    override val speakingCardId: StateFlow<String?> = _speakingCardId.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    override val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private var tts: TextToSpeech? = null
    private var player: MediaPlayer? = null
    private var activeUtteranceId: String? = null
    private var lastSpeakAt = 0L
    private val released = AtomicBoolean(false)
    private val pending = ConcurrentHashMap<String, PendingSpeech>()

    private data class PendingSpeech(val deferred: kotlinx.coroutines.CompletableDeferred<Boolean>, val cardId: String?)

    init {
        initializeTts()
    }

    override fun speak(card: Card, audioFile: File?) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastSpeakAt < DEBOUNCE_MS) return
        lastSpeakAt = now
        startCard(card, audioFile, waitForCompletion = false)
    }

    override fun speakText(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        stopCurrent()
        startTts(clean, cardId = null, waitForCompletion = false)
    }

    override fun stop() {
        stopCurrent()
    }

    override suspend fun testAll(cards: List<Card>, audioFile: (Card) -> File?): List<TestResult> {
        val results = mutableListOf<TestResult>()
        cards.forEach { card ->
            if (_state.value != VoiceState.READY) {
                results +=
                    TestResult(card.id, card.label, ok = false, message = messageFor(_state.value))
                return@forEach
            }
            stopCurrent()
            val deferred = kotlinx.coroutines.CompletableDeferred<Boolean>()
            startCard(card, audioFile(card), waitForCompletion = true, externalDeferred = deferred)
            val completed = withTimeoutOrNull(TEST_TIMEOUT_MS) { deferred.await() }
            val ok = completed == true
            results += if (ok) {
                TestResult(card.id, card.label, ok = true)
            } else {
                TestResult(
                    card.id,
                    card.label,
                    ok = false,
                    message = if (completed ==
                        null
                    ) {
                        "sem resposta em ${TEST_TIMEOUT_MS / 1000}s"
                    } else {
                        "falha ao tocar"
                    }
                )
            }
            delay(300)
        }
        return results
    }

    override fun reinitialize() {
        if (released.get()) return
        stopCurrent()
        runCatching { tts?.shutdown() }
        tts = null
        _state.value = VoiceState.LOADING
        initializeTts()
    }

    override fun release() {
        if (!released.compareAndSet(false, true)) return
        stopCurrent()
        pending.values.forEach { it.deferred.cancel() }
        pending.clear()
        runCatching { tts?.shutdown() }
        tts = null
    }

    private fun initializeTts() {
        tts = TextToSpeech(appContext) { status ->
            val engine = tts
            if (engine == null || released.get()) return@TextToSpeech
            if (status != TextToSpeech.SUCCESS) {
                _state.value = VoiceState.ENGINE_MISSING
                return@TextToSpeech
            }
            configureEngine(engine)
        }
    }

    private fun configureEngine(engine: TextToSpeech) {
        val locale = Locale.Builder().setLanguage("pt").setRegion("BR").build()
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            _state.value = VoiceState.LANGUAGE_MISSING
            return
        }
        engine.setSpeechRate(0.88f)
        engine.setPitch(1.0f)
        engine.setAudioAttributes(audioAttributes)
        engine.setOnUtteranceProgressListener(progressListener)
        _state.value = VoiceState.READY
    }

    private val progressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
            val id = utteranceId ?: return
            _isSpeaking.value = true
            _speakingCardId.value = pending[id]?.cardId
        }

        override fun onDone(utteranceId: String?) {
            val id = utteranceId ?: return
            val item = pending.remove(id)
            if (item?.deferred != null) item.deferred.complete(true)
            if (activeUtteranceId == id) {
                activeUtteranceId = null
                clearSpeaking()
                abandonFocus()
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            val id = utteranceId ?: return
            val item = pending.remove(id)
            if (item?.deferred != null) item.deferred.complete(false)
            if (activeUtteranceId == id) {
                activeUtteranceId = null
                clearSpeaking()
                abandonFocus()
            }
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
            onError(utteranceId)
        }
    }

    private fun startCard(
        card: Card,
        audioFile: File?,
        waitForCompletion: Boolean,
        externalDeferred: kotlinx.coroutines.CompletableDeferred<Boolean>? = null
    ) {
        stopCurrent()
        val clip = audioFile?.takeIf { it.isFile && it.length() > 0 }
        if (clip != null && playClip(card, clip, externalDeferred)) return
        startTts(
            spokenTextFor(card),
            cardId = card.id,
            waitForCompletion = waitForCompletion,
            externalDeferred = externalDeferred
        )
    }

    private fun startTts(
        text: String,
        cardId: String?,
        waitForCompletion: Boolean,
        externalDeferred: kotlinx.coroutines.CompletableDeferred<Boolean>? = null
    ) {
        val engine = tts
        if (engine == null || _state.value != VoiceState.READY) {
            externalDeferred?.complete(false)
            return
        }
        val utteranceId = "utt-${UUID.randomUUID()}"
        val deferred = externalDeferred ?: kotlinx.coroutines.CompletableDeferred()
        pending[utteranceId] = PendingSpeech(deferred, cardId)
        activeUtteranceId = utteranceId
        _isSpeaking.value = true
        _speakingCardId.value = cardId
        requestFocus()
        val params = Bundle()
        val code = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (code != TextToSpeech.SUCCESS) {
            pending.remove(utteranceId)
            if (activeUtteranceId == utteranceId) {
                activeUtteranceId = null
                clearSpeaking()
                abandonFocus()
            }
            deferred.complete(false)
        }
    }

    private fun playClip(
        card: Card,
        clip: File,
        externalDeferred: kotlinx.coroutines.CompletableDeferred<Boolean>?
    ): Boolean {
        val deferred = externalDeferred ?: kotlinx.coroutines.CompletableDeferred()
        return try {
            val mediaPlayer = MediaPlayer()
            player = mediaPlayer
            mediaPlayer.setAudioAttributes(audioAttributes)
            mediaPlayer.setDataSource(clip.absolutePath)
            mediaPlayer.setOnCompletionListener { finished ->
                finishPlayer(finished, deferred, ok = true)
            }
            mediaPlayer.setOnErrorListener { failed, _, _ ->
                finishPlayer(failed, deferred, ok = false)
                true
            }
            mediaPlayer.prepare()
            _isSpeaking.value = true
            _speakingCardId.value = card.id
            requestFocus()
            mediaPlayer.start()
            true
        } catch (error: Exception) {
            runCatching { player?.release() }
            player = null
            clearSpeaking()
            abandonFocus()
            // Não completa o deferred: quem chamou ainda pode cair no TTS.
            false
        }
    }

    private fun finishPlayer(
        finished: MediaPlayer,
        deferred: kotlinx.coroutines.CompletableDeferred<Boolean>,
        ok: Boolean
    ) {
        deferred.complete(ok)
        if (player === finished) {
            player = null
            clearSpeaking()
            abandonFocus()
        }
        runCatching { finished.release() }
    }

    private fun stopCurrent() {
        activeUtteranceId = null
        runCatching { tts?.stop() }
        player?.let { current ->
            runCatching { current.stop() }
            runCatching { current.release() }
        }
        player = null
        if (pending.isNotEmpty()) {
            pending.values.forEach { it.deferred.complete(false) }
            pending.clear()
        }
        clearSpeaking()
        abandonFocus()
    }

    private fun clearSpeaking() {
        _isSpeaking.value = false
        _speakingCardId.value = null
    }

    private fun requestFocus() {
        runCatching { audioManager.requestAudioFocus(focusRequest) }
    }

    private fun abandonFocus() {
        runCatching { audioManager.abandonAudioFocusRequest(focusRequest) }
    }

    private fun messageFor(voiceState: VoiceState): String = when (voiceState) {
        VoiceState.LOADING -> "voz ainda carregando"
        VoiceState.LANGUAGE_MISSING -> "voz pt-BR não instalada no aparelho"
        VoiceState.ENGINE_MISSING -> "motor de voz do Android indisponível"
        VoiceState.ERROR -> "erro no motor de voz"
        VoiceState.READY -> "voz pronta"
    }

    private companion object {
        const val DEBOUNCE_MS = 400L
        const val TEST_TIMEOUT_MS = 6_000L
    }
}
