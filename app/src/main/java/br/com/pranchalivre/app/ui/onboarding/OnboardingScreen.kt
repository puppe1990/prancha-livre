package br.com.pranchalivre.app.ui.onboarding

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.AppContainer
import br.com.pranchalivre.app.speech.VoiceState
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.Pictogram
import br.com.pranchalivre.app.ui.SecondaryBigButton
import br.com.pranchalivre.app.ui.SectionCard
import br.com.pranchalivre.app.ui.SoundBars
import br.com.pranchalivre.app.ui.VoiceWaveform
import br.com.pranchalivre.app.ui.pranchaViewModel
import br.com.pranchalivre.app.ui.theme.PranchaColors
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
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            ) {
                Text(
                    text = "Passo ${step + 1} de 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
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
                        onOpenSoundSettings = { openSoundSettings(context) },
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
}

@Composable
private fun WelcomeStep(onNext: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WelcomeMotifTile("💧")
        WelcomeMotifTile("📄")
        WelcomeMotifTile("🏠")
    }
    Spacer(Modifier.height(24.dp))
    Text(
        text = "Prancha Livre",
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Prancha que fala e rotina visual para o dia a dia.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(28.dp))
    FeatureRow("Funciona sem internet", "Modo avião, consultório, carro.")
    FeatureRow("Sem anúncios, sem conta", "Nada de login, coleta ou propaganda.")
    FeatureRow("Seus cartões, fotos, voz e rotina", "Ficam neste aparelho; exporte quando quiser.")
    FeatureRow("Modo criança com PIN", "A saída fica trancada atrás de um PIN de 4 dígitos.")
    Spacer(Modifier.height(28.dp))
    BigButton("Começar", onClick = onNext, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun WelcomeMotifTile(emoji: String) {
    Surface(
        modifier = Modifier.size(68.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Pictogram(emoji = emoji, modifier = Modifier.size(44.dp))
        }
    }
}

@Composable
private fun FeatureRow(title: String, detail: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(8.dp)
                .background(color = PranchaColors.Marigold, shape = RoundedCornerShape(50)),
        )
        Spacer(Modifier.size(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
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
    Text(
        text = "Testar a voz",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "O app fala pelo aparelho, sem internet. Vamos conferir se a voz em português está funcionando.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(24.dp))

    SectionCard {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(50),
                    color = PranchaColors.Ink,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        SoundBars(color = PranchaColors.Marigold)
                    }
                }
                Spacer(Modifier.size(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Voz do aparelho",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = voiceStatusTitle(voiceState),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            VoiceWaveform(
                color = PranchaColors.Ink,
                accent = PranchaColors.Marigold,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = if (tested && voiceState == VoiceState.READY) {
                    "Se ouviu a voz, pode continuar."
                } else {
                    voiceStatusDetail(voiceState)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (voiceState != VoiceState.READY) {
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onOpenTtsSettings,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Ajustes de voz")
            }
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Tentar de novo")
            }
        }
    }
    if (volumeMuted) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "O volume de mídia está no zero. Aumente o volume para ouvir a voz.",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onOpenSoundSettings,
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Abrir ajustes de som")
        }
    }

    Spacer(Modifier.height(24.dp))
    BigButton(
        text = "Ouvir teste",
        onClick = onTest,
        modifier = Modifier.fillMaxWidth(),
        enabled = voiceState == VoiceState.READY,
    )
    Spacer(Modifier.height(12.dp))
    SecondaryBigButton(
        text = "Continuar",
        onClick = onContinue,
        modifier = Modifier.fillMaxWidth(),
        enabled = voiceState == VoiceState.READY && tested,
    )
    Spacer(Modifier.height(4.dp))
    TextButton(onClick = onBack) {
        Text("Voltar", style = MaterialTheme.typography.bodyMedium)
    }
}

private fun voiceStatusTitle(state: VoiceState): String = when (state) {
    VoiceState.LOADING -> "Carregando a voz"
    VoiceState.READY -> "Voz pronta"
    VoiceState.LANGUAGE_MISSING -> "Voz pt-BR não instalada"
    VoiceState.ENGINE_MISSING -> "Motor de voz indisponível"
    VoiceState.ERROR -> "Erro no motor de voz"
}

private fun voiceStatusDetail(state: VoiceState): String = when (state) {
    VoiceState.LOADING -> "Aguardando o motor de voz do aparelho."
    VoiceState.READY -> "Toque em Ouvir teste para conferir o som."
    VoiceState.LANGUAGE_MISSING -> "Instale a voz em português do Brasil nos ajustes do Android e tente de novo."
    VoiceState.ENGINE_MISSING -> "Não encontramos um motor de voz neste aparelho."
    VoiceState.ERROR -> "O motor de voz respondeu com erro."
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
    Text(
        text = "O que começar",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Você pode editar tudo depois no modo cuidador.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(20.dp))

    ChoiceCard(
        selected = selectedSeed,
        title = "Vocabulário do dia a dia",
        subtitle = "29 cartões prontos: xixi, água, comer, folha, YouTube, casa…",
        onClick = { onSeed(true) },
    )
    Spacer(Modifier.height(10.dp))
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
                Text(
                    text = "Incluir rotina de exemplo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "6 passos editáveis: Chegar, Comer, Folhas, Banho, McDonald's, Voltar para casa.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.size(12.dp))
            Switch(checked = selectedRoutine, onCheckedChange = onRoutine)
        }
    }

    Spacer(Modifier.height(24.dp))
    BigButton("Continuar", onClick = onContinue, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(4.dp))
    TextButton(onClick = onBack) {
        Text("Voltar", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ChoiceCard(selected: Boolean, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.size(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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

    Text(
        text = "PIN do cuidador",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Para sair do modo criança e mexer nos cartões, o adulto digita este PIN de 4 dígitos. Guarde bem: se esquecer, só recupera limpando os dados do app.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(20.dp))
    OutlinedTextField(
        value = pin,
        onValueChange = { value ->
            pin = value.filter(Char::isDigit).take(4)
            error = null
        },
        label = { Text("PIN de 4 dígitos") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = confirm,
        onValueChange = { value ->
            confirm = value.filter(Char::isDigit).take(4)
            error = null
        },
        label = { Text("Repita o PIN") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    )
    error?.let { message ->
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    Spacer(Modifier.height(24.dp))
    BigButton(
        text = if (finishing) "Preparando…" else "Pronto, abrir o app",
        onClick = {
            error = when {
                pin.length != 4 -> "O PIN precisa ter exatamente 4 dígitos."
                pin != confirm -> "Os dois PINs não são iguais."
                else -> null
            }
            if (error == null) {
                onFinish(pin, { message -> error = message })
            }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = !finishing,
    )
    Spacer(Modifier.height(4.dp))
    TextButton(onClick = onBack, enabled = !finishing) {
        Text("Voltar", style = MaterialTheme.typography.bodyMedium)
    }
}

private fun openTtsSettings(context: android.content.Context) {
    val opened = runCatching {
        context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
    }.isSuccess
    if (!opened) runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
}

private fun openSoundSettings(context: android.content.Context) {
    runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
}

@Preview(name = "04-onboarding-voz", group = "readme", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun OnboardingVozPreview() {
    PranchaLivreTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp)) {
                Text(
                    text = "Passo 2 de 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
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
                    onOpenSoundSettings = {},
                )
            }
        }
    }
}
