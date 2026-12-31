package br.com.pranchalivre.app.ui.caregiver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.domain.RoutineStep
import br.com.pranchalivre.app.ui.AssetImage

@Composable
internal fun StepEditDialog(
    initial: RoutineStep?,
    assets: AssetFiles,
    onDismiss: () -> Unit,
    onSave: (label: String, imageKind: ImageKind, emoji: String?, photoFile: String?) -> Unit
) {
    var label by remember { mutableStateOf(initial?.label ?: "") }
    var emoji by remember { mutableStateOf(initial?.emoji ?: "") }
    var imageKind by remember { mutableStateOf(initial?.imageKind ?: ImageKind.EMOJI) }
    var photoFile by remember { mutableStateOf(initial?.photoFile) }
    var error by remember { mutableStateOf<String?>(null) }
    val galleryPicker = rememberGalleryPhotoPicker(
        assets = assets,
        onPicked = {
            photoFile = it
            imageKind = ImageKind.PHOTO
            error = null
        },
        onError = { error = it }
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initial == null) "Novo passo" else "Editar passo",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                AssetImage(
                    imageKind = imageKind,
                    emoji = emoji.ifBlank { null },
                    photoFile = photoFile,
                    assets = assets,
                    modifier = Modifier.size(64.dp).align(Alignment.CenterHorizontally),
                    emojiSize = 40
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it.take(40)
                        error = null
                    },
                    label = { Text("Nome do passo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(onClick = { galleryPicker() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Escolher foto")
                }
                OutlinedTextField(
                    value = emoji,
                    onValueChange = {
                        emoji = it.take(8)
                        imageKind = ImageKind.EMOJI
                        error = null
                    },
                    label = { Text("Ou use um emoji") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { message ->
                    Text(
                        message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            if (label.isBlank()) {
                                error = "Digite o nome do passo."
                            } else {
                                onSave(label, imageKind, emoji, photoFile)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Salvar")
                    }
                }
            }
        }
    }
}

@Composable
internal fun PickCardDialog(cards: List<Card>, assets: AssetFiles, onDismiss: () -> Unit, onPick: (Card) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    "Puxar cartão",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Copia o nome e a imagem do cartão para um novo passo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.padding(top = 8.dp))
                if (cards.isEmpty()) {
                    Text("Nenhum cartão na prancha.")
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cards.forEach { card ->
                            Surface(
                                onClick = { onPick(card) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                tonalElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AssetImage(
                                        imageKind = card.imageKind,
                                        emoji = card.emoji,
                                        photoFile = card.photoFile,
                                        assets = assets,
                                        modifier = Modifier.size(40.dp),
                                        emojiSize = 24
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(card.label, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Fechar")
                }
            }
        }
    }
}
