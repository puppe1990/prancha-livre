package br.com.pranchalivre.app.ui.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.RoutineProgressState
import br.com.pranchalivre.app.domain.SeedContent
import br.com.pranchalivre.app.ui.caregiver.CaregiverHomeScreen
import br.com.pranchalivre.app.ui.kid.DexKidLayout
import br.com.pranchalivre.app.ui.kid.KidBoard
import br.com.pranchalivre.app.ui.kid.KidTab
import br.com.pranchalivre.app.ui.kid.KidTopBar
import br.com.pranchalivre.app.ui.routine.RoutineScreen
import br.com.pranchalivre.app.ui.theme.PranchaColors
import br.com.pranchalivre.app.ui.theme.PranchaLivreTheme

@Preview(name = "01-falar", group = "readme", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun FalarPreview() {
    PranchaLivreTheme(darkTheme = false) {
        val assets = AssetFiles(LocalContext.current)
        PreviewKidFrame(tab = KidTab.FALAR, lastSpoken = "água") {
            KidBoard(
                cards = SeedContent.cards,
                speakingCardId = "seed-02",
                columnsOverride = 0,
                assets = assets,
                onTap = {}
            )
        }
    }
}

@Preview(name = "02-rotina", group = "readme", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun RotinaPreview() {
    PranchaLivreTheme(darkTheme = false) {
        val assets = AssetFiles(LocalContext.current)
        PreviewKidFrame(tab = KidTab.ROTINA, lastSpoken = "Folhas") {
            RoutineScreen(
                steps = SeedContent.routineSteps,
                state = RoutineProgressState(stepIndex = 2, finished = false),
                assets = assets,
                onStepTap = {},
                onAdvance = {},
                onReset = {}
            )
        }
    }
}

@Preview(
    name = "03-cuidador",
    group = "readme",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Composable
fun CuidadorPreview() {
    PranchaLivreTheme(darkTheme = false) {
        CaregiverHomeScreen(
            onCards = {},
            onRoutine = {},
            onVoice = {},
            onSettings = {},
            onBackToKid = {},
            handleBack = false
        )
    }
}

@Preview(name = "05-dex", group = "readme", widthDp = 1280, heightDp = 720, showBackground = true)
@Composable
fun DexPreview() {
    PranchaLivreTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = PranchaColors.Ink) {
            DexKidLayout(
                cards = SeedContent.cards,
                speakingCardId = "seed-02",
                columnsOverride = 0,
                assets = AssetFiles(LocalContext.current),
                lastSpoken = "água",
                showSoundWarning = false,
                steps = SeedContent.routineSteps,
                routineState = RoutineProgressState(stepIndex = 2, finished = false),
                onCardTap = {},
                onStepTap = {},
                onAdvance = {},
                onReset = {},
                onHoldLock = {}
            )
        }
    }
}

@Composable
private fun PreviewKidFrame(tab: KidTab, lastSpoken: String, content: @Composable () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = PranchaColors.Ink) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            KidTopBar(tab = tab, onSelect = {}, onHoldLock = {})
            if (lastSpoken.isNotBlank()) {
                Text(
                    text = lastSpoken,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = PranchaColors.Cream.copy(alpha = 0.55f),
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }
            Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
        }
    }
}
