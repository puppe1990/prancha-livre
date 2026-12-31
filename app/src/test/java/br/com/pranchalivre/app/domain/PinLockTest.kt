package br.com.pranchalivre.app.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PinLockTest {
    @Test
    fun `hash e verify aceitam o pin correto e rejeitam o errado`() {
        val stored = PinLock.hashPin("1234")

        assertTrue(PinLock.verify("1234", stored))
        assertFalse(PinLock.verify("4321", stored))
    }

    @Test
    fun `verify rejeita hash adulterado`() {
        val stored = PinLock.hashPin("1234")
        val tampered = stored.copy(hash = "AAAA" + stored.hash.drop(4))

        assertFalse(PinLock.verify("1234", tampered))
    }

    @Test
    fun `verify rejeita formato de pin invalido`() {
        val stored = PinLock.hashPin("1234")

        assertFalse(PinLock.verify("12a4", stored))
        assertFalse(PinLock.verify("123", stored))
    }

    @Test
    fun `hash rejeita pin com formato invalido`() {
        val error = assertThrows(IllegalArgumentException::class.java) { PinLock.hashPin("12a4") }

        assertTrue(error.message!!.contains("12a4"))
    }

    @Test
    fun `dois hashes do mesmo pin usam salts diferentes`() {
        val first = PinLock.hashPin("1234")
        val second = PinLock.hashPin("1234")

        assertTrue(first.salt != second.salt)
        assertTrue(first.hash != second.hash)
        assertTrue(PinLock.verify("1234", first))
        assertTrue(PinLock.verify("1234", second))
    }
}
