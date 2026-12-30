package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.PinConfig
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Salted SHA-256 PIN hashing & brute-force lockout policy for Hidden Apps Vault.
 * Never stores or exposes plaintext PINs.
 */
object PinSecurity {

    const val MIN_PIN_LENGTH = 4
    const val MAX_PIN_LENGTH = 8
    const val MAX_ATTEMPTS_BEFORE_LOCKOUT = 5
    const val LOCKOUT_DURATION_MS = 30_000L

    sealed class VerifyResult {
        data object Success : VerifyResult()
        data class InvalidPin(val remainingAttempts: Int) : VerifyResult()
        data class LockedOut(val remainingSeconds: Long) : VerifyResult()
        data object NotConfigured : VerifyResult()
    }

    fun isValidPinFormat(pin: String): Boolean {
        return pin.length in MIN_PIN_LENGTH..MAX_PIN_LENGTH && pin.all { it.isDigit() }
    }

    fun createPinConfig(pin: String, random: SecureRandom = SecureRandom()): PinConfig {
        require(isValidPinFormat(pin)) { "PIN must be $MIN_PIN_LENGTH..$MAX_PIN_LENGTH digits" }
        val salt = ByteArray(16)
        random.nextBytes(salt)
        val saltHex = salt.toHex()
        val hashHex = hashPin(pin, saltHex)
        return PinConfig(saltHex = saltHex, hashHex = hashHex)
    }

    fun verify(
        pinAttempt: String,
        config: PinConfig,
        nowEpochMs: Long
    ): Pair<VerifyResult, PinConfig> {
        if (!config.isSet) return VerifyResult.NotConfigured to config

        if (config.lockedUntilEpochMs > nowEpochMs) {
            val remainingSec = ((config.lockedUntilEpochMs - nowEpochMs) / 1000L).coerceAtLeast(1L)
            return VerifyResult.LockedOut(remainingSec) to config
        }

        val attemptHash = hashPin(pinAttempt, config.saltHex)
        if (constantTimeEquals(attemptHash, config.hashHex)) {
            return VerifyResult.Success to config.copy(failedAttempts = 0, lockedUntilEpochMs = 0L)
        }

        val newAttempts = config.failedAttempts + 1
        return if (newAttempts >= MAX_ATTEMPTS_BEFORE_LOCKOUT) {
            val lockedUntil = nowEpochMs + LOCKOUT_DURATION_MS
            val updated = config.copy(failedAttempts = 0, lockedUntilEpochMs = lockedUntil)
            VerifyResult.LockedOut(LOCKOUT_DURATION_MS / 1000L) to updated
        } else {
            val remaining = MAX_ATTEMPTS_BEFORE_LOCKOUT - newAttempts
            VerifyResult.InvalidPin(remaining) to config.copy(failedAttempts = newAttempts)
        }
    }

    internal fun hashPin(pin: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltHex.toByteArray(Charsets.UTF_8))
        digest.update(":".toByteArray(Charsets.UTF_8))
        digest.update(pin.toByteArray(Charsets.UTF_8))
        return digest.digest().toHex()
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
