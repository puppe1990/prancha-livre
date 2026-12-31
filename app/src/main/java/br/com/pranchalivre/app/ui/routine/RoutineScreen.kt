package br.com.pranchalivre.app.ui.routine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.RoutineProgressState
import br.com.pranchalivre.app.domain.RoutineStep
import br.com.pranchalivre.app.ui.AssetImage
import br.com.pranchalivre.app.ui.BigButton

@Composable
fun RoutineScreen(
    steps: List<RoutineStep>,
    state: RoutineProgressState,
    assets: AssetFiles,
    onStepTap: (RoutineStep) -> Unit,
    onAdvance: () -> Unit,
    onReset: () -> Unit,
) {
    if (steps.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "Sem rotina ainda.\nPeça a um adulto para montar a rotina no cadeado.",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    if (state.finished) {
        FinishedRoutine(onReset)
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(steps, key = { _, step -> step.id }) { index, step ->
                val current = index == state.stepIndex
                val done = index < state.stepIndex
                RoutineRow(
                    step = step,
                    assets = assets,
                    current = current,
                    done = done,
                    onClick = { onStepTap(step) },
                )
            }
        }
        BigButton(
            text = "Feito ✓",
            onClick = onAdvance,
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            height = 64.dp,
        )
    }
}

@Composable
private fun RoutineRow(
    step: RoutineStep,
    assets: AssetFiles,
    current: Boolean,
    done: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val background = if (current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val contentColor = if (current) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (current) 104.dp else 72.dp)
            .clickable(onClick = onClick),
        shape = shape,
        color = background,
        border = if (current) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        tonalElevation = if (current) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AssetImage(
                imageKind = step.imageKind,
                emoji = step.emoji,
                photoFile = step.photoFile,
                assets = assets,
                modifier = Modifier.size(if (current) 64.dp else 44.dp),
                emojiSize = if (current) 48 else 34,
            )
            Text(
                text = step.label,
                modifier = Modifier.weight(1f),
                color = contentColor.copy(alpha = if (done) 0.55f else 1f),
                fontSize = if (current) 26.sp else 20.sp,
                fontWeight = if (current) FontWeight.ExtraBold else FontWeight.SemiBold,
                textDecoration = if (done) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            when {
                current -> Text(
                    text = "Agora",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
                done -> Text(
                    text = "✓",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                )
            }
        }
    }
}

@Composable
private fun FinishedRoutine(onReset: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "✓",
            fontSize = 72.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Fim",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tudo certo por hoje.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onReset, shape = RoundedCornerShape(16.dp)) {
            Text("Voltar ao começo", fontSize = 18.sp)
        }
    }
}
