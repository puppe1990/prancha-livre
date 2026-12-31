package br.com.pranchalivre.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineProgressTest {
    @Test
    fun `comeca no passo zero no dia atual`() {
        val state = RoutineProgress.normalize(
            stored = StoredRoutine(stepIndex = 0, epochDay = 10),
            today = 10,
            stepCount = 2,
        )
        assertEquals(0, state.stepIndex)
        assertFalse(state.finished)
    }

    @Test
    fun `avanca e termina`() {
        val at0 = RoutineProgress.normalize(StoredRoutine(0, 10), today = 10, stepCount = 2)
        val at1 = RoutineProgress.advance(at0, 2)
        val at2 = RoutineProgress.advance(at1, 2)

        assertEquals(1, at1.stepIndex)
        assertFalse(at1.finished)
        assertEquals(2, at2.stepIndex)
        assertTrue(at2.finished)
    }

    @Test
    fun `volta ao passo zero em dia novo`() {
        val state = RoutineProgress.normalize(
            stored = StoredRoutine(stepIndex = 2, epochDay = 10),
            today = 11,
            stepCount = 2,
        )
        assertEquals(RoutineProgressState(0, false), state)
    }

    @Test
    fun `indice invalido volta ao passo zero`() {
        val negative = RoutineProgress.normalize(StoredRoutine(-1, 10), today = 10, stepCount = 2)
        val beyond = RoutineProgress.normalize(StoredRoutine(99, 10), today = 10, stepCount = 2)

        assertEquals(RoutineProgressState(0, false), negative)
        assertEquals(RoutineProgressState(0, false), beyond)
    }

    @Test
    fun `rotina vazia termina sem crash`() {
        val state = RoutineProgress.normalize(StoredRoutine(0, 10), today = 10, stepCount = 0)
        assertTrue(state.finished)
    }
}
