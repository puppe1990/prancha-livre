package br.com.pranchalivre.app.ui.kid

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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.RoutineProgressState
import br.com.pranchalivre.app.domain.RoutineStep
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
    onHoldLock: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        DexHeader(
            lastSpoken = lastSpoken,
            showSoundWarning = showSoundWarning,
            onHoldLock = onHoldLock
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text(
                    text = "Falar",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PranchaColors.Cream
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
                        labelSize = 21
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
                modifier = Modifier.width(372.dp).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun DexHeader(lastSpoken: String, showSoundWarning: Boolean, onHoldLock: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Prancha Livre",
            style = MaterialTheme.typography.headlineSmall,
            color = PranchaColors.Cream
        )
        Spacer(Modifier.weight(1f))
        if (showSoundWarning) {
            Text(
                text = "Peça ajuda a um adulto: som desligado",
                style = MaterialTheme.typography.labelMedium,
                color = PranchaColors.Marigold
            )
            Spacer(Modifier.width(16.dp))
        }
        if (lastSpoken.isNotBlank()) {
            Text(
                text = lastSpoken,
                style = MaterialTheme.typography.labelSmall,
                color = PranchaColors.Cream.copy(alpha = 0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(8.dp))
        }
        HoldLockTarget(onHoldLock = onHoldLock)
    }
}
