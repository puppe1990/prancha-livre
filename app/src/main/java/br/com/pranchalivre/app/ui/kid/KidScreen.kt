package br.com.pranchalivre.app.ui.kid

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.ui.AssetImage
import br.com.pranchalivre.app.ui.SoundBars
import br.com.pranchalivre.app.ui.theme.PranchaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun KidBoard(
    cards: List<Card>,
    speakingCardId: String?,
    columnsOverride: Int,
    assets: AssetFiles,
    onTap: (Card) -> Unit,
) {
    if (cards.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "Sem cartões ainda.\nPeça a um adulto para abrir o cadeado e adicionar.",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = PranchaColors.Cream.copy(alpha = 0.72f),
            )
        }
        return
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (columnsOverride > 0) {
            columnsOverride
        } else {
            when {
                maxWidth < 340.dp -> 2
                maxWidth < 600.dp -> 3
                maxWidth < 840.dp -> 4
                else -> 5
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(cards, key = { it.id }) { card ->
                CardTile(
                    card = card,
                    active = speakingCardId == card.id,
                    assets = assets,
                    onClick = { onTap(card) },
                )
            }
        }
    }
}

@Composable
private fun CardTile(
    card: Card,
    active: Boolean,
    assets: AssetFiles,
    onClick: () -> Unit,
) {
    var flash by remember(card.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(active) {
        if (active) {
            flash = true
            delay(600)
            flash = false
        }
    }
    val highlighted = active || flash

    Surface(
        onClick = {
            flash = true
            scope.launch {
                delay(600)
                flash = false
            }
            onClick()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .testTag("card-${card.id}"),
        shape = RoundedCornerShape(20.dp),
        color = if (highlighted) PranchaColors.Marigold else PranchaColors.Cream,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                AssetImage(
                    imageKind = card.imageKind,
                    emoji = card.emoji,
                    photoFile = card.photoFile,
                    assets = assets,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    emojiSize = 36,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = card.label,
                    color = PranchaColors.Ink,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    lineHeight = 21.sp,
                )
            }
            if (highlighted) {
                SoundBars(
                    color = PranchaColors.Ink,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                )
            }
        }
    }
}
