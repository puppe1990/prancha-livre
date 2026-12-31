package br.com.pranchalivre.app.ui.caregiver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.ui.AssetImage
import br.com.pranchalivre.app.ui.ConfirmDialog
import br.com.pranchalivre.app.ui.ScreenHeader

@Composable
fun CardsScreen(vm: CaregiverViewModel, onBack: () -> Unit, onEdit: (String?) -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val cards by vm.cards.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<Card?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Cartões",
            onBack = onBack,
            actions = {
                if (settings.activeBoardId != null) {
                    TextButton(onClick = { onEdit(null) }) { Text("Adicionar") }
                }
            }
        )

        if (settings.activeBoardId == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Nenhuma prancha ainda.", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = vm::createBoardIfMissing) { Text("Criar prancha") }
                }
            }
            return
        }

        if (cards.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Nenhum cartão ainda.", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { onEdit(null) }) { Text("Adicionar cartão") }
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(cards, key = { _, card -> card.id }) { index, card ->
                CardRow(
                    card = card,
                    assets = vm.assets,
                    canMoveUp = index > 0,
                    canMoveDown = index < cards.lastIndex,
                    onMoveUp = { vm.moveCard(card.id, -1) },
                    onMoveDown = { vm.moveCard(card.id, 1) },
                    onEdit = { onEdit(card.id) },
                    onDelete = { pendingDelete = card }
                )
            }
        }
    }

    val cardToDelete = pendingDelete
    if (cardToDelete != null) {
        ConfirmDialog(
            title = "Apagar cartão?",
            text = "\"${cardToDelete.label}\" será removido da prancha. Não dá para desfazer.",
            confirmLabel = "Apagar",
            onConfirm = {
                vm.deleteCard(cardToDelete.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun CardRow(
    card: Card,
    assets: AssetFiles,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    AssetImage(
                        imageKind = card.imageKind,
                        emoji = card.emoji,
                        photoFile = card.photoFile,
                        assets = assets,
                        modifier = Modifier.size(52.dp),
                        emojiSize = 28
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        card.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val details = buildString {
                        if (!card.spokenText.isNullOrBlank() && card.spokenText != card.label) {
                            append("fala: ${card.spokenText} · ")
                        }
                        append(
                            if (card.imageKind ==
                                br.com.pranchalivre.app.domain.ImageKind.PHOTO
                            ) {
                                "foto"
                            } else {
                                "emoji"
                            }
                        )
                        if (card.audioFile != null) append(" · voz gravada")
                    }
                    Text(
                        details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RowAction("Subir", enabled = canMoveUp, onClick = onMoveUp)
                RowAction("Descer", enabled = canMoveDown, onClick = onMoveDown)
                RowAction("Editar", enabled = true, onClick = onEdit)
                RowAction("Apagar", enabled = true, onClick = onDelete)
            }
        }
    }
}

@Composable
private fun RowAction(label: String, enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(label, fontSize = 13.sp)
    }
}
