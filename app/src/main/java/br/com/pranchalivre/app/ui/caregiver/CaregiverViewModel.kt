package br.com.pranchalivre.app.ui.caregiver

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pranchalivre.app.AppContainer
import br.com.pranchalivre.app.data.backup.BoardPdfWriter
import br.com.pranchalivre.app.data.backup.PranchaArchive
import br.com.pranchalivre.app.data.settings.AppSettings
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.domain.PinLock
import br.com.pranchalivre.app.domain.RoutineStep
import br.com.pranchalivre.app.speech.TestResult
import br.com.pranchalivre.app.speech.VoiceState
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class CaregiverViewModel(private val container: AppContainer) : ViewModel() {
    private val repository = container.repository
    private val settingsStore = container.settings
    val assets = container.assets
    private val speaker = container.speaker
    private val volumeProbe = container.volumeProbe
    private val archive = container.archive

    val settings: StateFlow<AppSettings> = settingsStore.flow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val cards: StateFlow<List<Card>> = settings.flatMapLatest { current ->
        val boardId = current.activeBoardId
        if (boardId == null) flowOf(emptyList()) else repository.observeCards(boardId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val steps: StateFlow<List<RoutineStep>> = settings.flatMapLatest { current ->
        val routineId = current.activeRoutineId
        if (routineId == null) flowOf(emptyList()) else repository.observeSteps(routineId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val voiceState: StateFlow<VoiceState> = speaker.state
    val speakingCardId: StateFlow<String?> = speaker.speakingCardId

    private val _testResults = MutableStateFlow<List<TestResult>?>(null)
    val testResults: StateFlow<List<TestResult>?> = _testResults.asStateFlow()

    private val _testing = MutableStateFlow(false)
    val testing: StateFlow<Boolean> = _testing.asStateFlow()

    private val _volumeMuted = MutableStateFlow(volumeProbe.isMuted())
    val volumeMuted: StateFlow<Boolean> = _volumeMuted.asStateFlow()

    private val _volumeText = MutableStateFlow(volumeProbe.levelText())
    val volumeText: StateFlow<String> = _volumeText.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    fun notify(message: String) {
        _message.value = message
    }

    fun refreshVoiceAndVolume() {
        refreshVolume()
        if (speaker.state.value != VoiceState.READY) speaker.reinitialize()
    }

    fun refreshVolume() {
        _volumeMuted.value = volumeProbe.isMuted()
        _volumeText.value = volumeProbe.levelText()
    }

    fun refreshVoice() {
        speaker.reinitialize()
    }

    fun speakText(text: String) {
        speaker.speakText(text)
    }

    fun speakCard(card: Card) {
        speaker.speak(card, card.audioFile?.let { assets.audioFile(it) })
    }

    fun previewAudio(fileName: String) {
        val preview = Card(
            id = "preview-${System.nanoTime()}",
            boardId = "",
            label = "",
            spokenText = "",
            imageKind = ImageKind.EMOJI,
            emoji = null,
            photoFile = null,
            audioFile = fileName,
            position = 0
        )
        speaker.speak(preview, assets.audioFile(fileName))
    }

    fun stopSpeech() {
        speaker.stop()
    }

    fun runTestAll() {
        if (_testing.value) return
        val list = cards.value
        if (list.isEmpty()) {
            _message.value = "Nenhum cartão para testar"
            return
        }
        viewModelScope.launch {
            _testing.value = true
            _testResults.value = null
            try {
                _testResults.value =
                    speaker.testAll(list) { card -> card.audioFile?.let { assets.audioFile(it) } }
            } finally {
                _testing.value = false
            }
        }
    }

    fun clearTestResults() {
        _testResults.value = null
    }

    fun saveCard(
        existing: Card?,
        label: String,
        spokenText: String?,
        imageKind: ImageKind,
        emoji: String?,
        photoFile: String?,
        audioFile: String?,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                val cleanLabel = label.trim()
                require(cleanLabel.isNotEmpty()) { "Digite a palavra do cartão." }
                val cleanEmoji = if (imageKind ==
                    ImageKind.EMOJI
                ) {
                    emoji?.trim()?.takeIf { it.isNotEmpty() }
                } else {
                    null
                }
                val cleanPhoto = if (imageKind == ImageKind.PHOTO) photoFile else null
                require(imageKind != ImageKind.EMOJI || cleanEmoji != null) {
                    "Escolha um emoji ou uma foto."
                }
                require(imageKind != ImageKind.PHOTO || cleanPhoto != null) { "Escolha uma foto." }
                val cleanSpoken = spokenText?.trim()?.takeIf { it.isNotEmpty() }
                if (existing == null) {
                    repository.addCard(
                        cleanLabel,
                        cleanSpoken,
                        imageKind,
                        cleanEmoji,
                        cleanPhoto,
                        audioFile
                    )
                } else {
                    repository.upsertCard(
                        existing.copy(
                            label = cleanLabel,
                            spokenText = cleanSpoken,
                            imageKind = imageKind,
                            emoji = cleanEmoji,
                            photoFile = cleanPhoto,
                            audioFile = audioFile
                        )
                    )
                }
                onSaved()
            } catch (error: Throwable) {
                _message.value = error.message ?: "Não foi possível salvar o cartão"
            }
        }
    }

    fun deleteCard(cardId: String) {
        viewModelScope.launch {
            runCatching { repository.deleteCard(cardId) }
                .onFailure { _message.value = "Não foi possível apagar: ${it.message}" }
        }
    }

    fun moveCard(cardId: String, delta: Int) {
        viewModelScope.launch { repository.moveCard(cardId, delta) }
    }

    fun createBoardIfMissing() {
        viewModelScope.launch {
            val boardId = repository.createBoardWithSeed(includeSeedCards = false)
            settingsStore.setActiveBoard(boardId)
        }
    }

    fun saveStep(
        existing: RoutineStep?,
        label: String,
        imageKind: ImageKind,
        emoji: String?,
        photoFile: String?,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                val cleanLabel = label.trim()
                require(cleanLabel.isNotEmpty()) { "Digite o nome do passo." }
                val cleanEmoji = if (imageKind ==
                    ImageKind.EMOJI
                ) {
                    emoji?.trim()?.takeIf { it.isNotEmpty() }
                } else {
                    null
                }
                val cleanPhoto = if (imageKind == ImageKind.PHOTO) photoFile else null
                require(imageKind != ImageKind.EMOJI || cleanEmoji != null) {
                    "Escolha um emoji ou uma foto."
                }
                require(imageKind != ImageKind.PHOTO || cleanPhoto != null) { "Escolha uma foto." }
                if (existing == null) {
                    repository.addStep(cleanLabel, imageKind, cleanEmoji, cleanPhoto)
                } else {
                    repository.upsertStep(
                        existing.copy(
                            label = cleanLabel,
                            imageKind = imageKind,
                            emoji = cleanEmoji,
                            photoFile = cleanPhoto
                        )
                    )
                }
                onSaved()
            } catch (error: Throwable) {
                _message.value = error.message ?: "Não foi possível salvar o passo"
            }
        }
    }

    fun addStepFromCard(card: Card, onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                val copiedPhoto = if (card.imageKind == ImageKind.PHOTO && card.photoFile != null) {
                    val bytes = assets.imageFile(card.photoFile)?.readBytes()
                        ?: throw IllegalStateException("Foto do cartão não encontrada no aparelho")
                    assets.savePhotoBytes(bytes)
                } else {
                    null
                }
                if (copiedPhoto != null) {
                    repository.addStep(card.label, ImageKind.PHOTO, null, copiedPhoto)
                } else {
                    repository.addStep(card.label, ImageKind.EMOJI, card.emoji ?: "•", null)
                }
                onDone()
            } catch (error: Throwable) {
                _message.value = error.message ?: "Não foi possível copiar o cartão"
            }
        }
    }

    fun deleteStep(stepId: String) {
        viewModelScope.launch {
            runCatching { repository.deleteStep(stepId) }
                .onFailure { _message.value = "Não foi possível apagar o passo: ${it.message}" }
        }
    }

    fun moveStep(stepId: String, delta: Int) {
        viewModelScope.launch { repository.moveStep(stepId, delta) }
    }

    fun resetRoutine() {
        viewModelScope.launch {
            settingsStore.setRoutineProgress(0, LocalDate.now().toEpochDay())
            _message.value = "Rotina voltou ao início"
        }
    }

    fun createRoutineIfMissing() {
        viewModelScope.launch {
            val routineId = repository.createRoutine(withSeedSteps = false)
            settingsStore.setActiveRoutine(routineId)
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { settingsStore.setGridColumns(columns) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setKeepScreenOn(enabled) }
    }

    fun setLockTaskEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setLockTaskEnabled(enabled) }
    }

    fun changePin(pin: String) {
        viewModelScope.launch {
            runCatching { settingsStore.setPin(PinLock.hashPin(pin)) }
                .onSuccess { _message.value = "PIN alterado" }
                .onFailure { _message.value = it.message ?: "Não foi possível trocar o PIN" }
        }
    }

    fun exportTo(uri: Uri, resolver: ContentResolver) {
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val output = resolver.openOutputStream(uri)
                        ?: throw IllegalStateException(
                            "Não foi possível abrir o arquivo de destino"
                        )
                    output.use { archive.exportTo(it) }
                }
            }
            _message.value = result.fold(
                { "Backup exportado" },
                { "Falha ao exportar: ${it.message}" }
            )
        }
    }

    fun previewImport(bytes: ByteArray, onResult: (PranchaArchive.ImportPreview) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = runCatching { withContext(Dispatchers.IO) { archive.preview(bytes) } }
            result.onSuccess(onResult).onFailure { onError(it.message ?: "Arquivo inválido") }
        }
    }

    fun importFrom(bytes: ByteArray, onDone: () -> Unit) {
        viewModelScope.launch {
            val result = runCatching { withContext(Dispatchers.IO) { archive.importFrom(bytes) } }
            result.onSuccess {
                _message.value = "Backup importado"
                onDone()
            }.onFailure {
                _message.value = "Falha ao importar: ${it.message}"
            }
        }
    }

    fun savePdf(uri: Uri, resolver: ContentResolver) {
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val output = resolver.openOutputStream(uri)
                        ?: throw IllegalStateException(
                            "Não foi possível abrir o arquivo de destino"
                        )
                    output.use { BoardPdfWriter(repository, assets).writeTo(it) }
                }
            }
            _message.value = result.fold(
                { "PDF salvo" },
                { "Falha ao salvar PDF: ${it.message}" }
            )
        }
    }
}
