package com.rokib3101.msfinance.core.security

import java.security.MessageDigest
import java.security.SecureRandom

/** Salted SHA-256 hashing for the 4-digit app PIN. The PIN itself is never stored. */
object PinHasher {
    private val random = SecureRandom()

    fun newSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(pin: String, salt: String): String {
        // A few thousand rounds slow down offline guessing of a 4-digit space a little.
        val md = MessageDigest.getInstance("SHA-256")
        var data = (salt + ":" + pin).toByteArray(Charsets.UTF_8)
        repeat(ROUNDS) { data = md.digest(data) }
        return data.toHex()
    }

    fun matches(pin: String, salt: String, expectedHash: String): Boolean =
        MessageDigest.isEqual(
            hash(pin, salt).toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )

    fun isValidPin(pin: String): Boolean = pin.length == PIN_LENGTH && pin.all { it in '0'..'9' }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    const val PIN_LENGTH = 4
    private const val ROUNDS = 5000
}
