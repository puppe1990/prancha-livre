package br.com.pranchalivre.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.RoutineProgress
import br.com.pranchalivre.app.domain.RoutineProgressState
import br.com.pranchalivre.app.domain.SeedContent
import br.com.pranchalivre.app.ui.routine.RoutineScreen
import br.com.pranchalivre.app.ui.theme.PranchaLivreTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoutineScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val steps = SeedContent.routineSteps.take(2)
    private val assets by lazy {
        AssetFiles(InstrumentationRegistry.getInstrumentation().targetContext)
    }

    @Test
    fun advanceWalksThroughStepsUntilFimAndReset() {
        var resetCount = 0
        compose.setContent {
            var state by remember {
                mutableStateOf(RoutineProgressState(stepIndex = 0, finished = false))
            }
            PranchaLivreTheme {
                RoutineScreen(
                    steps = steps,
                    state = state,
                    assets = assets,
                    onStepTap = {},
                    onAdvance = { state = RoutineProgress.advance(state, steps.size) },
                    onReset = {
                        resetCount += 1
                        state = RoutineProgressState(stepIndex = 0, finished = false)
                    }
                )
            }
        }

        compose.onNodeWithText("Feito ✓").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Feito ✓").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Fim").assertExists()
        compose.onNodeWithText("Voltar ao começo").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Feito ✓").assertExists()
        assertEquals(1, resetCount)
    }

    @Test
    fun tappingStepCallsOnStepTap() {
        val tapped = mutableListOf<String>()
        compose.setContent {
            PranchaLivreTheme {
                RoutineScreen(
                    steps = steps,
                    state = RoutineProgressState(stepIndex = 0, finished = false),
                    assets = assets,
                    onStepTap = { tapped += it.label },
                    onAdvance = {},
                    onReset = {}
                )
            }
        }

        compose.onNodeWithText(steps.first().label).performClick()
        compose.waitForIdle()

        assertEquals(listOf(steps.first().label), tapped)
    }
}
