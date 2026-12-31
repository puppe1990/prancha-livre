package br.com.pranchalivre.app.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PinHash(
    val hash: String,
    val salt: String,
)

object PinLock {
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private val pinPattern = Regex("^\\d{4}$")

    fun hashPin(pin: String, salt: String = newSalt()): PinHash {
        require(pinPattern.matches(pin)) { "PIN deve ter exatamente 4 dígitos, recebido='$pin'" }
        return PinHash(hash = derive(pin, salt), salt = salt)
    }

    fun verify(pin: String, stored: PinHash): Boolean {
        if (!pinPattern.matches(pin)) return false
        val candidate = derive(pin, stored.salt)
        return MessageDigest.isEqual(candidate.toByteArray(), stored.hash.toByteArray())
    }

    private fun derive(pin: String, salt: String): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(), ITERATIONS, KEY_BITS)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Base64.getEncoder().encodeToString(key)
    }

    private fun newSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }
}
