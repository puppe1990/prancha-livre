package br.com.pranchalivre.app.data.backup

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PranchaArchiveSafetyTest {
    @Test
    fun `rejeita zip slip e caminho absoluto`() {
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("../evil.txt")
        }
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("/abs/path")
        }
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("images/../x.webp")
        }
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("images\\x.webp")
        }
    }

    @Test
    fun `aceita manifest e assets da lista branca`() {
        ArchiveSafety.validateEntryName("manifest.json")
        ArchiveSafety.validateEntryName("images/2f1c3b9e-0a4d-4a53-9f9e-1f2a3b4c5d6e.webp")
        ArchiveSafety.validateEntryName("audio/2f1c3b9e-0a4d-4a53-9f9e-1f2a3b4c5d6e.m4a")
    }

    @Test
    fun `rejeita entrada fora da lista branca`() {
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("other/x.webp")
        }
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("images/a.svg")
        }
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("audio/a.mp3")
        }
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntryName("images/x.webp.exe")
        }
    }

    @Test
    fun `rejeita entrada acima do limite`() {
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateEntry("images/x.webp", ArchiveSafety.MAX_ENTRY_BYTES + 1)
        }
    }

    @Test
    fun `rejeita total acima do limite`() {
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateTotal(ArchiveSafety.MAX_TOTAL_BYTES + 1, entries = 10)
        }
    }

    @Test
    fun `rejeita entradas demais`() {
        assertThrows(ArchiveValidationException::class.java) {
            ArchiveSafety.validateTotal(totalBytes = 100, entries = ArchiveSafety.MAX_ENTRIES + 1)
        }
    }

    @Test
    fun `classifica entradas`() {
        assertTrue(ArchiveSafety.isManifestEntry("manifest.json"))
        assertTrue(ArchiveSafety.isImageEntry("images/a.webp"))
        assertTrue(ArchiveSafety.isAudioEntry("audio/a.m4a"))
        assertFalse(ArchiveSafety.isImageEntry("audio/a.m4a"))
    }
}
