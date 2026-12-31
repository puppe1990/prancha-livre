package br.com.pranchalivre.app.ui.kid

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.RoutineProgressState
import br.com.pranchalivre.app.domain.RoutineStep
import br.com.pranchalivre.app.ui.AssetImage
import br.com.pranchalivre.app.ui.SoundBars
import br.com.pranchalivre.app.ui.theme.PranchaColors

/**
 * Layout de tela cheia para DeX, tablet em paisagem e monitor:
 * grade "Falar" à esquerda e painel "Rotina" sempre visível à direita.
 */
@Composable
fun DexKidLayout(
    cards: List<Card>,
    speakingCardId: String?,
    columnsOverride: Int,
    assets: AssetFiles,
    lastSpoken: String,
    showSoundWarning: Boolean,
    steps: List<RoutineStep>,
    routineState: RoutineProgressState,
    onCardTap: (Card) -> Unit,
    onStepTap: (RoutineStep) -> Unit,
    onAdvance: () -> Unit,
    onReset: () -> Unit,
    onHoldLock: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        DexHeader(
            lastSpoken = lastSpoken,
            showSoundWarning = showSoundWarning,
            onHoldLock = onHoldLock,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text(
                    text = "Falar",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PranchaColors.Cream,
                )
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    KidBoard(
                        cards = cards,
                        speakingCardId = speakingCardId,
                        columnsOverride = columnsOverride,
                        assets = assets,
                        onTap = onCardTap,
                        cardHeight = 132.dp,
                        imageHeight = 58.dp,
                        labelSize = 21,
                    )
                }
            }
            RoutineSidePanel(
                steps = steps,
                state = routineState,
                assets = assets,
                onStepTap = onStepTap,
                onAdvance = onAdvance,
                onReset = onReset,
                modifier = Modifier.width(372.dp).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun DexHeader(
    lastSpoken: String,
    showSoundWarning: Boolean,
    onHoldLock: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Prancha Livre",
            style = MaterialTheme.typography.headlineSmall,
            color = PranchaColors.Cream,
        )
        Spacer(Modifier.weight(1f))
        if (showSoundWarning) {
            Text(
                text = "Peça ajuda a um adulto: som desligado",
                style = MaterialTheme.typography.labelMedium,
                color = PranchaColors.Marigold,
            )
            Spacer(Modifier.width(16.dp))
        }
        if (lastSpoken.isNotBlank()) {
            Text(
                text = lastSpoken,
                style = MaterialTheme.typography.labelSmall,
                color = PranchaColors.Cream.copy(alpha = 0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(8.dp))
        }
        HoldLockTarget(onHoldLock = onHoldLock)
    }
}

@Composable
fun RoutineSidePanel(
    steps: List<RoutineStep>,
    state: RoutineProgressState,
    assets: AssetFiles,
    onStepTap: (RoutineStep) -> Unit,
    onAdvance: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = PranchaColors.InkRaised) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Rotina",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PranchaColors.Cream,
                )
                Spacer(Modifier.weight(1f))
                if (steps.isNotEmpty() && !state.finished) {
                    val current = (state.stepIndex + 1).coerceAtMost(steps.size)
                    Text(
                        text = "$current de ${steps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PranchaColors.Cream.copy(alpha = 0.55f),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            when {
                steps.isEmpty() -> {
                    Text(
                        text = "Sem rotina ainda.\nAbra o modo cuidador no cadeado para montar os passos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PranchaColors.Cream.copy(alpha = 0.7f),
                    )
                }
                state.finished -> FinishedPanel(onReset = onReset, modifier = Modifier.weight(1f))
                else -> {
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        steps.forEachIndexed { index, step ->
                            when {
                                index < state.stepIndex -> RailDoneRow(
                                    step = step,
                                    assets = assets,
                                    onClick = { onStepTap(step) },
                                )
                                index == state.stepIndex -> RailCurrentCard(
                                    step = step,
                                    assets = assets,
                                    onClick = { onStepTap(step) },
                                )
                                else -> RailFutureRow(
                                    step = step,
                                    assets = assets,
                                    onClick = { onStepTap(step) },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onAdvance,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PranchaColors.Marigold,
                            contentColor = PranchaColors.Ink,
                        ),
                    ) {
                        Text(
                            text = "Feito ✓",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 19.sp),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinishedPanel(onReset: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "✓",
            fontSize = 56.sp,
            color = PranchaColors.Marigold,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Fim",
            style = MaterialTheme.typography.headlineMedium,
            color = PranchaColors.Cream,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tudo certo por hoje.",
            style = MaterialTheme.typography.bodyMedium,
            color = PranchaColors.Cream.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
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

@Composable
private fun RailDoneRow(
    step: RoutineStep,
    assets: AssetFiles,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "✓",
            color = PranchaColors.Marigold,
            style = MaterialTheme.typography.labelMedium,
        )
        Spacer(Modifier.width(8.dp))
        AssetImage(
            imageKind = step.imageKind,
            emoji = step.emoji,
            photoFile = step.photoFile,
            assets = assets,
            modifier = Modifier.size(24.dp),
            emojiSize = 18,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = step.label,
            style = MaterialTheme.typography.titleSmall,
            color = PranchaColors.Cream.copy(alpha = 0.45f),
            textDecoration = TextDecoration.LineThrough,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RailCurrentCard(
    step: RoutineStep,
    assets: AssetFiles,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PranchaColors.Cream,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AssetImage(
                imageKind = step.imageKind,
                emoji = step.emoji,
                photoFile = step.photoFile,
                assets = assets,
                modifier = Modifier.size(60.dp),
                emojiSize = 44,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PranchaColors.Marigold,
                    ) {
                        Text(
                            text = "Agora",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = PranchaColors.Ink,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    SoundBars(color = PranchaColors.Ink)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = step.label,
                    style = MaterialTheme.typography.headlineSmall,
                    color = PranchaColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RailFutureRow(
    step: RoutineStep,
    assets: AssetFiles,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        color = PranchaColors.Ink,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = PranchaColors.Cream,
                modifier = Modifier.size(34.dp),
            ) {
                AssetImage(
                    imageKind = step.imageKind,
                    emoji = step.emoji,
                    photoFile = step.photoFile,
                    assets = assets,
                    modifier = Modifier.padding(5.dp),
                    emojiSize = 20,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = step.label,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                color = PranchaColors.Cream.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
