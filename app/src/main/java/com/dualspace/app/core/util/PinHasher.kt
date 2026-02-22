package com.dualspace.app.core.util

import java.security.MessageDigest

object PinHasher {
    fun hash(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(pin: String, storedHash: String): Boolean =
        storedHash.isNotBlank() && hash(pin) == storedHash
}
