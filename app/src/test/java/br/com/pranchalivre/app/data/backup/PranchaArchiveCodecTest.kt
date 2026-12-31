package br.com.pranchalivre.app.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PranchaArchiveCodecTest {
    private val manifest = PranchaManifest(
        schemaVersion = 1,
        appVersion = "0.1.0",
        exportedAt = "2026-12-31T12:00:00-03:00",
        boards = listOf(BoardDto("b1", "Falar", 0)),
        cards = listOf(
            CardDto(
                id = "c1",
                boardId = "b1",
                label = "água",
                spokenText = null,
                imageKind = "EMOJI",
                emoji = "💧",
                photoFile = null,
                audioFile = null,
                position = 0
            )
        ),
        routines = listOf(RoutineDto("r1", "Rotina do dia")),
        routineSteps = listOf(RoutineStepDto("s1", "r1", "Comer", "EMOJI", "🍽️", null, 0))
    )

    @Test
    fun `round trip preserva o manifest`() {
        val decoded = PranchaArchiveCodec.decode(PranchaArchiveCodec.encode(manifest))

        assertEquals(manifest, decoded)
    }

    @Test
    fun `rejeita versao desconhecida`() {
        val error = assertThrows(ArchiveValidationException::class.java) {
            PranchaArchiveCodec.decode("""{"schemaVersion":2}""")
        }

        assertTrue(error.message!!.contains("schemaVersion"))
        assertTrue(error.message!!.contains("2"))
    }

    @Test
    fun `rejeita manifest sem schemaVersion`() {
        val error = assertThrows(ArchiveValidationException::class.java) {
            PranchaArchiveCodec.decode("""{"appVersion":"0.1.0"}""")
        }

        assertTrue(error.message!!.contains("schemaVersion"))
    }

    @Test
    fun `rejeita json que nao e objeto`() {
        assertThrows(ArchiveValidationException::class.java) {
            PranchaArchiveCodec.decode("[]")
        }
    }

    @Test
    fun `rejeita referencia quebrada de cartao`() {
        val bad = manifest.copy(cards = listOf(manifest.cards.first().copy(boardId = "nao-existe")))

        val error = assertThrows(ArchiveValidationException::class.java) {
            PranchaArchiveCodec.validate(bad)
        }

        assertTrue(error.message!!.contains("nao-existe"))
    }

    @Test
    fun `rejeita passo de rotina com rotina inexistente`() {
        val bad = manifest.copy(
            routineSteps = listOf(manifest.routineSteps.first().copy(routineId = "r-x"))
        )

        assertThrows(ArchiveValidationException::class.java) { PranchaArchiveCodec.validate(bad) }
    }

    @Test
    fun `rejeita imageKind invalido`() {
        val bad = manifest.copy(cards = listOf(manifest.cards.first().copy(imageKind = "VIDEO")))

        assertThrows(ArchiveValidationException::class.java) { PranchaArchiveCodec.validate(bad) }
    }

    @Test
    fun `rejeita cartao de foto sem arquivo`() {
        val bad = manifest.copy(
            cards = listOf(
                manifest.cards.first().copy(imageKind = "PHOTO", emoji = null, photoFile = null)
            )
        )

        assertThrows(ArchiveValidationException::class.java) { PranchaArchiveCodec.validate(bad) }
    }

    @Test
    fun `rejeita audio fora da pasta audio`() {
        val bad = manifest.copy(
            cards = listOf(manifest.cards.first().copy(audioFile = "../audio/x.m4a"))
        )

        assertThrows(ArchiveValidationException::class.java) { PranchaArchiveCodec.validate(bad) }
    }

    @Test
    fun `rejeita ids duplicados`() {
        val bad = manifest.copy(cards = listOf(manifest.cards.first(), manifest.cards.first()))

        assertThrows(ArchiveValidationException::class.java) { PranchaArchiveCodec.validate(bad) }
    }

    @Test
    fun `aceita foto e audio com caminhos relativos e converte para o dominio`() {
        val withAssets = manifest.copy(
            cards = listOf(
                manifest.cards.first().copy(
                    imageKind = "PHOTO",
                    emoji = null,
                    photoFile = "images/foto-1.webp",
                    audioFile = "audio/voz-1.m4a"
                )
            )
        )
        PranchaArchiveCodec.validate(withAssets)

        val snapshot = with(PranchaArchiveCodec) { withAssets.toSnapshot() }
        val card = snapshot.cards.single()
        assertEquals("foto-1.webp", card.photoFile)
        assertEquals("voz-1.m4a", card.audioFile)

        val roundTrip = with(PranchaArchiveCodec) {
            snapshot.toManifest(exportedAt = manifest.exportedAt)
        }
        assertEquals("images/foto-1.webp", roundTrip.cards.single().photoFile)
        assertEquals("audio/voz-1.m4a", roundTrip.cards.single().audioFile)
    }
}
