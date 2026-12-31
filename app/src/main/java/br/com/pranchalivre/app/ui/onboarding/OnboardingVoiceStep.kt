package br.com.pranchalivre.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.speech.VoiceState
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.SecondaryBigButton
import br.com.pranchalivre.app.ui.SectionCard
import br.com.pranchalivre.app.ui.SoundBars
import br.com.pranchalivre.app.ui.VoiceWaveform
import br.com.pranchalivre.app.ui.theme.PranchaColors

@Composable
internal fun VoiceStep(
    voiceState: VoiceState,
    tested: Boolean,
    volumeMuted: Boolean,
    onTest: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onOpenSoundSettings: () -> Unit
) {
    Text(
        text = "Testar a voz",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "O app fala pelo aparelho, sem internet. Vamos conferir se a voz em português está funcionando.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(24.dp))

    SectionCard {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(50),
                    color = PranchaColors.Ink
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = voiceStatusTitle(voiceState),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            VoiceWaveform(
                color = PranchaColors.Ink,
                accent = PranchaColors.Marigold,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = if (tested && voiceState == VoiceState.READY) {
                    "Se ouviu a voz, pode continuar."
                } else {
                    voiceStatusDetail(voiceState)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (voiceState != VoiceState.READY) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenTtsSettings,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Ajustes de voz")
            }
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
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
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onOpenSoundSettings,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Abrir ajustes de som")
        }
    }

    Spacer(Modifier.height(24.dp))
    BigButton(
        text = "Ouvir teste",
        onClick = onTest,
        modifier = Modifier.fillMaxWidth(),
        enabled = voiceState == VoiceState.READY
    )
    Spacer(Modifier.height(12.dp))
    SecondaryBigButton(
        text = "Continuar",
        onClick = onContinue,
        modifier = Modifier.fillMaxWidth(),
        enabled = voiceState == VoiceState.READY && tested
    )
    Spacer(Modifier.height(4.dp))
    TextButton(onClick = onBack) {
        Text("Voltar", style = MaterialTheme.typography.bodyMedium)
    }
}

internal fun voiceStatusTitle(state: VoiceState): String = when (state) {
    VoiceState.LOADING -> "Carregando a voz"
    VoiceState.READY -> "Voz pronta"
    VoiceState.LANGUAGE_MISSING -> "Voz pt-BR não instalada"
    VoiceState.ENGINE_MISSING -> "Motor de voz indisponível"
    VoiceState.ERROR -> "Erro no motor de voz"
}

internal fun voiceStatusDetail(state: VoiceState): String = when (state) {
    VoiceState.LOADING -> "Aguardando o motor de voz do aparelho."
    VoiceState.READY -> "Toque em Ouvir teste para conferir o som."
    VoiceState.LANGUAGE_MISSING -> "Instale a voz em português do Brasil nos ajustes do Android e tente de novo."
    VoiceState.ENGINE_MISSING -> "Não encontramos um motor de voz neste aparelho."
    VoiceState.ERROR -> "O motor de voz respondeu com erro."
}
