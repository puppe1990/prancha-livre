package br.com.pranchalivre.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechTargetTest {
    private fun card(label: String, spoken: String? = null) = Card(
        id = "1",
        boardId = "b",
        label = label,
        spokenText = spoken,
        imageKind = ImageKind.EMOJI,
        emoji = "💧",
        photoFile = null,
        audioFile = null,
        position = 0,
    )

    @Test
    fun `usa spokenText quando existe e nao e vazio`() {
        assertEquals("agua", spokenTextFor(card("água", "agua")))
    }

    @Test
    fun `cai para o rotulo quando spokenText e nulo ou so espacos`() {
        assertEquals("xixi", spokenTextFor(card("xixi")))
        assertEquals("xixi", spokenTextFor(card("xixi", "   ")))
    }

    @Test
    fun `speech target carrega o audio quando existir`() {
        val withAudio = card("água").copy(audioFile = "voz-agua.m4a")
        assertEquals(SpeechTarget("água", "voz-agua.m4a"), speechTargetFor(withAudio))
    }
}
