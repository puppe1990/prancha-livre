package br.com.pranchalivre.app.ui.routine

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import br.com.pranchalivre.app.ui.SoundBars
import br.com.pranchalivre.app.ui.theme.PranchaColors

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
                color = PranchaColors.Cream.copy(alpha = 0.72f),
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
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(steps, key = { _, step -> step.id }) { index, step ->
                when {
                    index < state.stepIndex -> DoneRow(
                        step = step,
                        assets = assets,
                        onClick = { onStepTap(step) },
                    )
                    index == state.stepIndex -> CurrentStepCard(
                        step = step,
                        assets = assets,
                        onClick = { onStepTap(step) },
                    )
                    else -> FutureRow(
                        step = step,
                        assets = assets,
                        onClick = { onStepTap(step) },
                    )
                }
            }
        }
        Button(
            onClick = onAdvance,
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(bottom = 0.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PranchaColors.Marigold,
                contentColor = PranchaColors.Ink,
            ),
        ) {
            Text(
                text = "Feito ✓",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DoneRow(
    step: RoutineStep,
    assets: AssetFiles,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "✓",
            color = PranchaColors.Marigold,
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.width(10.dp))
        AssetImage(
            imageKind = step.imageKind,
            emoji = step.emoji,
            photoFile = step.photoFile,
            assets = assets,
            modifier = Modifier.size(28.dp),
            emojiSize = 20,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = step.label,
            color = PranchaColors.Cream.copy(alpha = 0.45f),
            style = MaterialTheme.typography.titleMedium,
            textDecoration = TextDecoration.LineThrough,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CurrentStepCard(
    step: RoutineStep,
    assets: AssetFiles,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(144.dp),
        shape = RoundedCornerShape(24.dp),
        color = PranchaColors.Cream,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AssetImage(
                imageKind = step.imageKind,
                emoji = step.emoji,
                photoFile = step.photoFile,
                assets = assets,
                modifier = Modifier.size(84.dp),
                emojiSize = 60,
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PranchaColors.Marigold,
                    ) {
                        Text(
                            text = "Agora",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = PranchaColors.Ink,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    SoundBars(color = PranchaColors.Ink)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = step.label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PranchaColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FutureRow(
    step: RoutineStep,
    assets: AssetFiles,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(16.dp),
        color = PranchaColors.InkRaised,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = PranchaColors.Cream,
                modifier = Modifier.size(40.dp),
            ) {
                AssetImage(
                    imageKind = step.imageKind,
                    emoji = step.emoji,
                    photoFile = step.photoFile,
                    assets = assets,
                    modifier = Modifier.padding(6.dp),
                    emojiSize = 22,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = step.label,
                style = MaterialTheme.typography.titleMedium,
                color = PranchaColors.Cream.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
            color = PranchaColors.Marigold,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Fim",
            style = MaterialTheme.typography.displaySmall,
            color = PranchaColors.Cream,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tudo certo por hoje.",
            style = MaterialTheme.typography.bodyLarge,
            color = PranchaColors.Cream.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onReset,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PranchaColors.Marigold,
                contentColor = PranchaColors.Ink,
            ),
        ) {
            Text(
                text = "Voltar ao começo",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
