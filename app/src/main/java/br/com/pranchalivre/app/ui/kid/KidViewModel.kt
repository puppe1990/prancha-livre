package br.com.pranchalivre.app.ui.kid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pranchalivre.app.data.PranchaRepository
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.data.settings.AppSettings
import br.com.pranchalivre.app.data.settings.SettingsStore
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.RoutineProgress
import br.com.pranchalivre.app.domain.RoutineProgressState
import br.com.pranchalivre.app.domain.RoutineStep
import br.com.pranchalivre.app.domain.StoredRoutine
import br.com.pranchalivre.app.speech.Speaker
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@OptIn(ExperimentalCoroutinesApi::class)
class KidViewModel(
    private val repository: PranchaRepository,
    private val speaker: Speaker,
    private val assets: AssetFiles,
    private val settings: SettingsStore
) : ViewModel() {
    private val appSettings = settings.flow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AppSettings()
    )
    private val today = MutableStateFlow(LocalDate.now().toEpochDay())

    val cards: StateFlow<List<Card>> = appSettings.flatMapLatest { current ->
        val boardId = current.activeBoardId
        if (boardId == null) flowOf(emptyList()) else repository.observeCards(boardId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val steps: StateFlow<List<RoutineStep>> = appSettings.flatMapLatest { current ->
        val routineId = current.activeRoutineId
        if (routineId == null) flowOf(emptyList()) else repository.observeSteps(routineId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val routineState: StateFlow<RoutineProgressState> = combine(steps, appSettings, today) {
            stepList,
            current,
            epochDay
        ->
        RoutineProgress.normalize(
            stored = StoredRoutine(
                stepIndex = current.routineStepIndex,
                epochDay = current.routineEpochDay
            ),
            today = epochDay,
            stepCount = stepList.size
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        RoutineProgressState(stepIndex = 0, finished = false)
    )

    val voiceState = speaker.state
    val speakingCardId = speaker.speakingCardId

    private val _lastSpoken = MutableStateFlow("")
    val lastSpoken: StateFlow<String> = _lastSpoken.asStateFlow()

    fun refreshToday() {
        today.value = LocalDate.now().toEpochDay()
    }

    fun speak(card: Card) {
        _lastSpoken.value = card.label
        speaker.speak(card, card.audioFile?.let { assets.audioFile(it) })
    }

    fun speakStep(step: RoutineStep) {
        _lastSpoken.value = step.label
        speaker.speakText(step.label)
    }

    fun advanceRoutine() {
        viewModelScope.launch {
            routineMutex.withLock {
                val current = settings.current()
                val state = RoutineProgress.normalize(
                    stored = StoredRoutine(current.routineStepIndex, current.routineEpochDay),
                    today = today.value,
                    stepCount = steps.value.size
                )
                val next = RoutineProgress.advance(state, steps.value.size)
                settings.setRoutineProgress(next.stepIndex, today.value)
            }
        }
    }

    fun resetRoutine() {
        viewModelScope.launch {
            routineMutex.withLock {
                settings.setRoutineProgress(0, today.value)
            }
        }
    }

    private val routineMutex = Mutex()
}
