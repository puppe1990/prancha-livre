package br.com.pranchalivre.app.ui.caregiver

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.speech.VoiceState
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.ScreenHeader
import br.com.pranchalivre.app.ui.SectionCard

@Composable
fun VoiceScreen(vm: CaregiverViewModel, onBack: () -> Unit) {
    val voiceState by vm.voiceState.collectAsStateWithLifecycle()
    val volumeMuted by vm.volumeMuted.collectAsStateWithLifecycle()
    val volumeText by vm.volumeText.collectAsStateWithLifecycle()
    val testing by vm.testing.collectAsStateWithLifecycle()
    val results by vm.testResults.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshVoiceAndVolume() }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Voz e som", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Motor de voz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = voiceStateLabel(voiceState),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (voiceState != VoiceState.READY) {
                        Text(
                            text = "Sem a voz em português, os cartões sem gravação ficam mudos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    BigButton(
                        text = "Testar voz",
                        onClick = { vm.speakText("Teste de voz do Prancha Livre") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = voiceState == VoiceState.READY
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = vm::refreshVoice, modifier = Modifier.weight(1f)) {
                            Text("Recarregar voz")
                        }
                        OutlinedButton(onClick = {
                            openTtsSettings(context)
                        }, modifier = Modifier.weight(1f)) {
                            Text("Ajustes de voz")
                        }
                    }
                }
            }

            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Volume de mídia",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Nível atual: $volumeText", style = MaterialTheme.typography.bodyLarge)
                    if (volumeMuted) {
                        Text(
                            text = "O volume está no zero. O app não muda o volume sozinho.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = vm::refreshVolume,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Atualizar")
                        }
                        OutlinedButton(onClick = {
                            openSoundSettings(context)
                        }, modifier = Modifier.weight(1f)) {
                            Text("Ajustes de som")
                        }
                    }
                }
            }

            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Falar todas as figuras",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Toca cada cartão em sequência (voz gravada ou TTS) e mostra o que falhou.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = vm::runTestAll,
                        enabled = !testing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (testing) "Testando…" else "Falar todas as figuras")
                    }
                    val currentResults = results
                    if (currentResults != null) {
                        if (currentResults.isEmpty()) {
                            Text("Nenhum cartão para testar.")
                        } else {
                            val okCount = currentResults.count { it.ok }
                            Text(
                                text = "$okCount de ${currentResults.size} falaram.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            currentResults.forEach { result ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (result.ok) "✓" else "✗",
                                        color = if (result.ok) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            result.label,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        result.message?.let { message ->
                                            Text(
                                                text = message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun voiceStateLabel(state: VoiceState): String = when (state) {
    VoiceState.LOADING -> "Carregando a voz…"
    VoiceState.READY -> "Voz pronta ✓"
    VoiceState.LANGUAGE_MISSING -> "Voz pt-BR não instalada"
    VoiceState.ENGINE_MISSING -> "Motor de voz indisponível"
    VoiceState.ERROR -> "Erro no motor de voz"
}

private fun openTtsSettings(context: Context) {
    val opened = runCatching {
        context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
    }.isSuccess
    if (!opened) runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
}

private fun openSoundSettings(context: Context) {
    runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
}
