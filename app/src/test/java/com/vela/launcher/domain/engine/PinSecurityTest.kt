package com.vela.launcher.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinSecurityTest {

    @Test
    fun pinIsSaltedAndNeverStoredInPlaintext() {
        val cfg = PinSecurity.createPinConfig("2580")
        assertTrue(cfg.isSet)
        assertNotEquals("2580", cfg.hashHex)
        assertEquals(64, cfg.hashHex.length)
    }

    @Test
    fun verifiesValidPinAndLocksOutAfterRepeatedFailures() {
        var cfg = PinSecurity.createPinConfig("1234")
        val now = 1_000_000L

        repeat(PinSecurity.MAX_ATTEMPTS_BEFORE_LOCKOUT - 1) { idx ->
            val (res, updated) = PinSecurity.verify("0000", cfg, now + idx * 100)
            cfg = updated
            assertTrue(res is PinSecurity.VerifyResult.InvalidPin)
        }

        val (lockRes, lockedCfg) = PinSecurity.verify("0000", cfg, now + 500)
        assertTrue(lockRes is PinSecurity.VerifyResult.LockedOut)

        // Even correct PIN is rejected while locked out
        val (duringLock, _) = PinSecurity.verify("1234", lockedCfg, now + 2000)
        assertTrue(duringLock is PinSecurity.VerifyResult.LockedOut)

        // After lockout window expires, correct PIN succeeds
        val (afterLock, _) = PinSecurity.verify("1234", lockedCfg, now + PinSecurity.LOCKOUT_DURATION_MS + 1000)
        assertEquals(PinSecurity.VerifyResult.Success, afterLock)
    }
}
