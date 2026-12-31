package br.com.pranchalivre.app.ui.caregiver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.ui.AssetImage
import br.com.pranchalivre.app.ui.SectionCard

@Composable
internal fun CardEditPreview(
    imageKind: ImageKind,
    emoji: String?,
    photoFile: String?,
    label: String,
    hasAudio: Boolean,
    assets: AssetFiles
) {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AssetImage(
                imageKind = imageKind,
                emoji = emoji,
                photoFile = photoFile,
                assets = assets,
                modifier = Modifier.size(76.dp),
                emojiSize = 48
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Prévia", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = label.ifBlank { "Palavra do cartão" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasAudio) "Com voz gravada" else "Voz do aparelho (TTS)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun CardEditImageSection(
    emoji: String,
    imageKind: ImageKind,
    photoFile: String?,
    enabled: Boolean,
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onEmojiChange: (String) -> Unit
) {
    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Imagem", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPickPhoto, modifier = Modifier.weight(1f), enabled = enabled) {
                    Text("Escolher foto")
                }
                OutlinedButton(onClick = onTakePhoto, modifier = Modifier.weight(1f), enabled = enabled) {
                    Text("Tirar foto")
                }
            }
            OutlinedTextField(
                value = emoji,
                onValueChange = onEmojiChange,
                label = { Text("Ou use um emoji (ex.: 💧)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val usingPhoto = imageKind == ImageKind.PHOTO && photoFile != null
            Text(
                text = if (usingPhoto) "Usando foto." else "Usando emoji.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun CardEditVoiceSection(
    audioFile: String?,
    recording: Boolean,
    maxSeconds: Int,
    onRecord: () -> Unit,
    onStop: () -> Unit,
    onPreview: () -> Unit,
    onClear: () -> Unit
) {
    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Voz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = if (audioFile == null) {
                    "Usando a voz do aparelho (TTS)."
                } else {
                    "Voz gravada neste cartão (até ${maxSeconds}s)."
                },
                style = MaterialTheme.typography.bodyMedium
            )
            if (recording) {
                Button(onClick = onStop, modifier = Modifier.fillMaxWidth()) {
                    Text("Parar gravação")
                }
            } else {
                OutlinedButton(onClick = onRecord, modifier = Modifier.fillMaxWidth()) {
                    Text("Gravar voz")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onPreview,
                    enabled = audioFile != null && !recording,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ouvir voz")
                }
                OutlinedButton(
                    onClick = onClear,
                    enabled = audioFile != null && !recording,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Apagar voz")
                }
            }
        }
    }
}
