package br.com.pranchalivre.app.ui.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.AppContainer
import br.com.pranchalivre.app.platform.openSoundSettings
import br.com.pranchalivre.app.platform.openTtsSettings
import br.com.pranchalivre.app.speech.VoiceState
import br.com.pranchalivre.app.ui.pranchaViewModel
import br.com.pranchalivre.app.ui.theme.PranchaLivreTheme

@Composable
fun OnboardingScreen(container: AppContainer) {
    val vm: OnboardingViewModel = pranchaViewModel(key = "onboarding") {
        OnboardingViewModel(
            repository = container.repository,
            settings = container.settings,
            speaker = container.speaker,
            volumeProbe = container.volumeProbe
        )
    }
    val step by vm.step.collectAsStateWithLifecycle()
    val voiceState by vm.voiceState.collectAsStateWithLifecycle()
    val tested by vm.tested.collectAsStateWithLifecycle()
    val volumeMuted by vm.volumeMuted.collectAsStateWithLifecycle()
    val selectedSeed by vm.selectedSeed.collectAsStateWithLifecycle()
    val selectedRoutine by vm.selectedRoutine.collectAsStateWithLifecycle()
    val finishing by vm.finishing.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshVoice() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Passo ${step + 1} de 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(12.dp))
                when (step) {
                    0 -> WelcomeStep(onNext = vm::next)
                    1 -> VoiceStep(
                        voiceState = voiceState,
                        tested = tested,
                        volumeMuted = volumeMuted,
                        onTest = vm::testVoice,
                        onContinue = vm::next,
                        onBack = vm::back,
                        onRetry = vm::refreshVoice,
                        onOpenTtsSettings = { openTtsSettings(context) },
                        onOpenSoundSettings = { openSoundSettings(context) }
                    )
                    2 -> ContentStep(
                        selectedSeed = selectedSeed,
                        selectedRoutine = selectedRoutine,
                        onSeed = vm::setSeed,
                        onRoutine = vm::setRoutine,
                        onBack = vm::back,
                        onContinue = vm::next
                    )
                    else -> PinStep(
                        finishing = finishing,
                        onBack = vm::back,
                        onFinish = { pin, onError -> vm.finish(pin, onError) }
                    )
                }
            }
        }
    }
}

@Preview(
    name = "04-onboarding-voz",
    group = "readme",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Composable
fun OnboardingVozPreview() {
    PranchaLivreTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Passo 2 de 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(12.dp))
                VoiceStep(
                    voiceState = VoiceState.READY,
                    tested = true,
                    volumeMuted = false,
                    onTest = {},
                    onContinue = {},
                    onBack = {},
                    onRetry = {},
                    onOpenTtsSettings = {},
                    onOpenSoundSettings = {}
                )
            }
        }
    }
}
