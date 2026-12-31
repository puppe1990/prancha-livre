package br.com.pranchalivre.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedContentTest {
    @Test
    fun `seed tem 29 cartoes unicos`() {
        assertEquals(29, SeedContent.cards.size)
        assertEquals(29, SeedContent.cards.map { it.label.lowercase() }.toSet().size)
        assertEquals(29, SeedContent.cards.map { it.id }.toSet().size)
    }

    @Test
    fun `seed tem rotina com 6 passos`() {
        assertEquals("Rotina do dia", SeedContent.ROUTINE_NAME)
        assertEquals(6, SeedContent.routineSteps.size)
        assertEquals("Chegar", SeedContent.routineSteps.first().label)
        assertEquals("Voltar para casa", SeedContent.routineSteps.last().label)
    }

    @Test
    fun `todo cartao seed tem emoji e pertence ao board Falar`() {
        assertTrue(
            SeedContent.cards.all {
                it.imageKind == ImageKind.EMOJI &&
                    !it.emoji.isNullOrBlank()
            }
        )
        assertTrue(SeedContent.cards.all { it.boardId == SeedContent.BOARD_ID })
    }

    @Test
    fun `todo passo seed referencia a rotina e tem imagem`() {
        assertTrue(SeedContent.routineSteps.all { it.routineId == SeedContent.ROUTINE_ID })
        assertTrue(
            SeedContent.routineSteps.all {
                it.imageKind == ImageKind.EMOJI &&
                    !it.emoji.isNullOrBlank()
            }
        )
    }
}
