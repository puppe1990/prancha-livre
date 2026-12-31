package br.com.pranchalivre.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.pranchalivre.app.data.settings.AppSettings
import br.com.pranchalivre.app.domain.PinLock
import br.com.pranchalivre.app.ui.kid.PinGateDialog
import br.com.pranchalivre.app.ui.theme.PranchaLivreTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PinGateTest {
    @get:Rule
    val compose = createComposeRule()

    private val settings = AppSettings(pin = PinLock.hashPin("1234"))

    @Test
    fun correctPinUnlocks() {
        var unlocked = false
        compose.setContent {
            PranchaLivreTheme {
                PinGateDialog(settings = settings, onCancel = {}, onUnlocked = { unlocked = true })
            }
        }

        listOf("1", "2", "3", "4").forEach { digit ->
            compose.onNodeWithText(digit).performClick()
        }
        compose.waitUntil(timeoutMillis = 5_000) { unlocked }

        assertTrue(unlocked)
    }

    @Test
    fun wrongPinShowsErrorAndDoesNotUnlock() {
        var unlocked = false
        compose.setContent {
            PranchaLivreTheme {
                PinGateDialog(settings = settings, onCancel = {}, onUnlocked = { unlocked = true })
            }
        }

        listOf("4", "3", "2", "1").forEach { digit ->
            compose.onNodeWithText(digit).performClick()
        }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText(
                "PIN incorreto",
                substring = true
            ).fetchSemanticsNodes().isNotEmpty()
        }

        assertFalse(unlocked)
    }
}
