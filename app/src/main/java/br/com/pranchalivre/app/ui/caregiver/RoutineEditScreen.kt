package br.com.pranchalivre.app.ui.caregiver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.domain.RoutineStep
import br.com.pranchalivre.app.ui.AssetImage
import br.com.pranchalivre.app.ui.ConfirmDialog
import br.com.pranchalivre.app.ui.ScreenHeader

@Composable
fun RoutineEditScreen(vm: CaregiverViewModel, assets: AssetFiles, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val steps by vm.steps.collectAsStateWithLifecycle()
    val cards by vm.cards.collectAsStateWithLifecycle()

    var editingStep by remember { mutableStateOf<RoutineStep?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var showPickCard by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<RoutineStep?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Rotina", onBack = onBack)

        if (settings.activeRoutineId == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Sem rotina ainda.", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = vm::createRoutineIfMissing) { Text("Criar rotina") }
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Os passos aparecem no modo criança na ordem abaixo. O passo atual fica em destaque.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (steps.isEmpty()) {
                Text(
                    "Nenhum passo ainda. Adicione um passo ou puxe um cartão.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            steps.forEachIndexed { index, step ->
                StepRow(
                    step = step,
                    assets = assets,
                    canMoveUp = index > 0,
                    canMoveDown = index < steps.lastIndex,
                    onMoveUp = { vm.moveStep(step.id, -1) },
                    onMoveDown = { vm.moveStep(step.id, 1) },
                    onEdit = { editingStep = step },
                    onDelete = { pendingDelete = step }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {
                    showAdd = true
                }, modifier = Modifier.weight(1f)) { Text("Novo passo") }
                OutlinedButton(onClick = {
                    showPickCard = true
                }, modifier = Modifier.weight(1f)) { Text("Puxar cartão") }
            }
            OutlinedButton(
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Resetar rotina para o começo")
            }
        }
    }

    val showStepDialog = showAdd || editingStep != null
    if (showStepDialog) {
        StepEditDialog(
            initial = editingStep,
            assets = assets,
            onDismiss = {
                showAdd = false
                editingStep = null
            },
            onSave = { label, imageKind, emoji, photoFile ->
                vm.saveStep(
                    existing = editingStep,
                    label = label,
                    imageKind = imageKind,
                    emoji = emoji,
                    photoFile = photoFile
                ) {
                    showAdd = false
                    editingStep = null
                }
            }
        )
    }
    if (showPickCard) {
        PickCardDialog(
            cards = cards,
            assets = assets,
            onDismiss = { showPickCard = false },
            onPick = { card ->
                vm.addStepFromCard(card) { showPickCard = false }
            }
        )
    }
    pendingDelete?.let { step ->
        ConfirmDialog(
            title = "Apagar passo?",
            text = "\"${step.label}\" sai da rotina.",
            confirmLabel = "Apagar",
            onConfirm = {
                vm.deleteStep(step.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
    if (confirmReset) {
        ConfirmDialog(
            title = "Resetar rotina?",
            text = "A rotina volta ao primeiro passo.",
            confirmLabel = "Resetar",
            onConfirm = {
                vm.resetRoutine()
                confirmReset = false
            },
            onDismiss = { confirmReset = false }
        )
    }
}

@Composable
private fun StepRow(
    step: RoutineStep,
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
                AssetImage(
                    imageKind = step.imageKind,
                    emoji = step.emoji,
                    photoFile = step.photoFile,
                    assets = assets,
                    modifier = Modifier.size(48.dp),
                    emojiSize = 28
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        step.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (step.imageKind == ImageKind.PHOTO) "foto" else "emoji",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Text("Subir", fontSize = 13.sp)
                }
                TextButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Text("Descer", fontSize = 13.sp)
                }
                TextButton(onClick = onEdit) { Text("Editar", fontSize = 13.sp) }
                TextButton(onClick = onDelete) { Text("Apagar", fontSize = 13.sp) }
            }
        }
    }
}
