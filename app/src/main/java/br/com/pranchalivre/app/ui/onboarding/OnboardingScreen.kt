package br.com.pranchalivre.app.ui.onboarding

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.AppContainer
import br.com.pranchalivre.app.speech.VoiceState
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.SectionCard
import br.com.pranchalivre.app.ui.pranchaViewModel
import br.com.pranchalivre.app.ui.theme.PranchaLivreTheme

@Composable
fun OnboardingScreen(container: AppContainer) {
    val vm: OnboardingViewModel = pranchaViewModel(key = "onboarding") {
        OnboardingViewModel(
            repository = container.repository,
            settings = container.settings,
            speaker = container.speaker,
            volumeProbe = container.volumeProbe,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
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
                    onOpenTtsSettings = {
                        val opened = runCatching {
                            context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                        }.isSuccess
                        if (!opened) {
                            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                        }
                    },
                    onOpenSoundSettings = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
                    },
                )
                2 -> ContentStep(
                    selectedSeed = selectedSeed,
                    selectedRoutine = selectedRoutine,
                    onSeed = vm::setSeed,
                    onRoutine = vm::setRoutine,
                    onBack = vm::back,
                    onContinue = vm::next,
                )
                else -> PinStep(
                    finishing = finishing,
                    onBack = vm::back,
                    onFinish = { pin, onError -> vm.finish(pin, onError) },
                )
            }
        }
    }
}

@Composable
private fun WelcomeStep(onNext: () -> Unit) {
    Text("Prancha Livre", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Prancha que fala e rotina visual para o dia a dia.",
        style = MaterialTheme.typography.titleMedium,
    )
    Spacer(Modifier.height(20.dp))
    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("● Funciona sem internet (modo avião)", style = MaterialTheme.typography.bodyLarge)
            Text("● Sem anúncios, sem conta, sem coleta", style = MaterialTheme.typography.bodyLarge)
            Text("● Seus cartões, fotos, voz e rotina ficam no aparelho", style = MaterialTheme.typography.bodyLarge)
            Text("● Modo criança protegido por PIN", style = MaterialTheme.typography.bodyLarge)
        }
    }
    Spacer(Modifier.height(28.dp))
    BigButton("Começar", onClick = onNext, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun VoiceStep(
    voiceState: VoiceState,
    tested: Boolean,
    volumeMuted: Boolean,
    onTest: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onOpenSoundSettings: () -> Unit,
) {
    Text("Testar a voz", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("O app fala pelo aparelho, sem internet. Vamos conferir se a voz em português está funcionando.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(16.dp))

    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val statusText = when (voiceState) {
                VoiceState.LOADING -> "Carregando a voz do aparelho…"
                VoiceState.READY -> "Voz pronta ✓"
                VoiceState.LANGUAGE_MISSING -> "A voz em português do Brasil não está instalada neste aparelho."
                VoiceState.ENGINE_MISSING -> "Não encontramos um motor de voz neste aparelho."
                VoiceState.ERROR -> "O motor de voz respondeu com erro."
            }
            Text(statusText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (voiceState != VoiceState.READY) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenTtsSettings, modifier = Modifier.weight(1f)) {
                        Text("Abrir ajustes de voz")
                    }
                    OutlinedButton(onClick = onRetry, modifier = Modifier.weight(1f)) {
                        Text("Tentar de novo")
                    }
                }
            }
            if (volumeMuted) {
                Text(
                    text = "O volume de mídia está no zero. Aumente o volume para ouvir a voz.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(onClick = onOpenSoundSettings) {
                    Text("Abrir ajustes de som")
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    BigButton("Ouvir teste", onClick = onTest, modifier = Modifier.fillMaxWidth(), enabled = voiceState == VoiceState.READY)
    Spacer(Modifier.height(8.dp))
    if (tested && voiceState == VoiceState.READY) {
        Text("Se ouviu a voz, pode continuar.", style = MaterialTheme.typography.bodyMedium)
    }
    Spacer(Modifier.height(16.dp))
    BigButton(
        text = "Continuar",
        onClick = onContinue,
        modifier = Modifier.fillMaxWidth(),
        enabled = voiceState == VoiceState.READY && tested,
    )
    TextButton(onClick = onBack) { Text("Voltar") }
}

@Composable
private fun ContentStep(
    selectedSeed: Boolean,
    selectedRoutine: Boolean,
    onSeed: (Boolean) -> Unit,
    onRoutine: (Boolean) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    Text("O que começar", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("Você pode editar tudo depois no modo cuidador.", style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(16.dp))

    ChoiceCard(
        selected = selectedSeed,
        title = "Vocabulário do dia a dia",
        subtitle = "29 cartões prontos (xixi, água, comer, folha, YouTube, casa…)",
        onClick = { onSeed(true) },
    )
    Spacer(Modifier.height(8.dp))
    ChoiceCard(
        selected = !selectedSeed,
        title = "Começar vazio",
        subtitle = "Eu mesmo monto os cartões no modo cuidador",
        onClick = { onSeed(false) },
    )
    Spacer(Modifier.height(16.dp))
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Incluir rotina de exemplo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("6 passos editáveis: Chegar → Comer → Folhas → Banho → McDonald's → Voltar para casa", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = selectedRoutine, onCheckedChange = onRoutine)
        }
    }

    Spacer(Modifier.height(24.dp))
    BigButton("Continuar", onClick = onContinue, modifier = Modifier.fillMaxWidth())
    TextButton(onClick = onBack) { Text("Voltar") }
}

@Composable
private fun ChoiceCard(selected: Boolean, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        tonalElevation = 1.dp,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PinStep(
    finishing: Boolean,
    onBack: () -> Unit,
    onFinish: (pin: String, onError: (String) -> Unit) -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Text("PIN do cuidador", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text(
        "Para sair do modo criança e mexer nos cartões, o adulto digita este PIN de 4 dígitos. Guarde bem: se esquecer, só recupera limpando os dados do app.",
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(Modifier.height(16.dp))
    OutlinedTextField(
        value = pin,
        onValueChange = { value -> pin = value.filter(Char::isDigit).take(4); error = null },
        label = { Text("PIN de 4 dígitos") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
        value = confirm,
        onValueChange = { value -> confirm = value.filter(Char::isDigit).take(4); error = null },
        label = { Text("Repita o PIN") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    error?.let { message ->
        Spacer(Modifier.height(8.dp))
        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
    Spacer(Modifier.height(20.dp))
    BigButton(
        text = if (finishing) "Preparando…" else "Pronto, abrir o app",
        onClick = {
            error = when {
                pin.length != 4 -> "O PIN precisa ter exatamente 4 dígitos."
                pin != confirm -> "Os dois PINs não são iguais."
                else -> null
            }
            if (error == null) onFinish(pin, { message -> error = message })
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = !finishing,
    )
    TextButton(onClick = onBack, enabled = !finishing) { Text("Voltar") }
}

@Preview(name = "04-onboarding-voz", group = "readme", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun OnboardingVozPreview() {
    PranchaLivreTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                VoiceStep(
                    voiceState = VoiceState.READY,
                    tested = true,
                    volumeMuted = false,
                    onTest = {},
                    onContinue = {},
                    onBack = {},
                    onRetry = {},
                    onOpenTtsSettings = {},
                    onOpenSoundSettings = {},
                )
            }
        }
    }
}
