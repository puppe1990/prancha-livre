package br.com.pranchalivre.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.ui.kid.KidBoard
import br.com.pranchalivre.app.ui.theme.PranchaLivreTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KidBoardTest {
    @get:Rule
    val compose = createComposeRule()

    private fun card(id: String, label: String, emoji: String): Card = Card(
        id = id,
        boardId = "board",
        label = label,
        spokenText = null,
        imageKind = ImageKind.EMOJI,
        emoji = emoji,
        photoFile = null,
        audioFile = null,
        position = 0,
    )

    private fun assets(): AssetFiles =
        AssetFiles(InstrumentationRegistry.getInstrumentation().targetContext)

    @Test
    fun tappingCardCallsOnTapWithTheCard() {
        val tapped = mutableListOf<Card>()
        val cards = listOf(card("1", "xixi", "🚽"), card("2", "água", "💧"))
        compose.setContent {
            PranchaLivreTheme {
                KidBoard(
                    cards = cards,
                    speakingCardId = null,
                    columnsOverride = 3,
                    assets = assets(),
                    onTap = { tapped += it },
                )
            }
        }

        compose.onNodeWithText("xixi").performClick()
        compose.waitForIdle()

        assertEquals(listOf("1"), tapped.map { it.id })
    }

    @Test
    fun emptyBoardShowsAdultHint() {
        compose.setContent {
            PranchaLivreTheme {
                KidBoard(
                    cards = emptyList(),
                    speakingCardId = null,
                    columnsOverride = 3,
                    assets = assets(),
                    onTap = {},
                )
            }
        }

        compose.onNodeWithText("Sem cartões ainda.", substring = true).assertExists()
    }
}
