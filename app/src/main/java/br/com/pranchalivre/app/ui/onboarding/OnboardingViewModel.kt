package br.com.pranchalivre.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pranchalivre.app.data.PranchaRepository
import br.com.pranchalivre.app.data.settings.SettingsStore
import br.com.pranchalivre.app.domain.PinLock
import br.com.pranchalivre.app.platform.MediaVolumeProbe
import br.com.pranchalivre.app.speech.Speaker
import br.com.pranchalivre.app.speech.VoiceState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val repository: PranchaRepository,
    private val settings: SettingsStore,
    private val speaker: Speaker,
    private val volumeProbe: MediaVolumeProbe,
) : ViewModel() {
    private val _step = MutableStateFlow(0)
    val step: StateFlow<Int> = _step.asStateFlow()

    private val _selectedSeed = MutableStateFlow(true)
    val selectedSeed: StateFlow<Boolean> = _selectedSeed.asStateFlow()

    private val _selectedRoutine = MutableStateFlow(true)
    val selectedRoutine: StateFlow<Boolean> = _selectedRoutine.asStateFlow()

    private val _tested = MutableStateFlow(false)
    val tested: StateFlow<Boolean> = _tested.asStateFlow()

    private val _volumeMuted = MutableStateFlow(volumeProbe.isMuted())
    val volumeMuted: StateFlow<Boolean> = _volumeMuted.asStateFlow()

    private val _finishing = MutableStateFlow(false)
    val finishing: StateFlow<Boolean> = _finishing.asStateFlow()

    val voiceState = speaker.state
    val isSpeaking = speaker.isSpeaking

    fun next() {
        _step.value = (_step.value + 1).coerceAtMost(LAST_STEP)
    }

    fun back() {
        _step.value = (_step.value - 1).coerceAtLeast(0)
    }

    fun setSeed(enabled: Boolean) {
        _selectedSeed.value = enabled
    }

    fun setRoutine(enabled: Boolean) {
        _selectedRoutine.value = enabled
    }

    fun testVoice() {
        _tested.value = true
        speaker.speakText("Oi! O Prancha Livre está pronto.")
    }

    fun refreshVolume() {
        _volumeMuted.value = volumeProbe.isMuted()
    }

    fun refreshVoice() {
        refreshVolume()
        if (speaker.state.value != VoiceState.READY) speaker.reinitialize()
    }

    fun finish(pin: String, onError: (String) -> Unit) {
        if (_finishing.value) return
        _finishing.value = true
        viewModelScope.launch {
            try {
                val boardId = repository.createBoardWithSeed(_selectedSeed.value)
                val routineId = repository.createRoutine(_selectedRoutine.value)
                settings.setPin(PinLock.hashPin(pin))
                settings.completeOnboarding(boardId = boardId, routineId = routineId)
            } catch (error: Throwable) {
                _finishing.value = false
                onError(error.message ?: "Não foi possível concluir a configuração")
            }
        }
    }

    private companion object {
        const val LAST_STEP = 3
    }
}
