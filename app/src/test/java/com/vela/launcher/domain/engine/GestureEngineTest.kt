package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.GestureAction
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HotkeyBinding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureEngineTest {

    @Test
    fun updatesGestureBindingWithoutDuplicatingTrigger() {
        val initial = GestureEngine.defaultGestures()
        val updated = GestureEngine.updateGesture(
            initial,
            GestureTrigger.DOUBLE_TAP_HOME,
            GestureAction.OPEN_SEARCH
        )
        assertEquals(GestureTrigger.entries.size, updated.size)
        val target = updated.first { it.trigger == GestureTrigger.DOUBLE_TAP_HOME }
        assertEquals(GestureAction.OPEN_SEARCH, target.action)
    }

    @Test
    fun detectsHotkeyConflictUnlessOverwriteRequested() {
        val current = listOf(HotkeyBinding("F1", 131, GestureAction.OPEN_SEARCH))
        val conflict = GestureEngine.upsertHotkey(
            current,
            HotkeyBinding("F1", 131, GestureAction.OPEN_APP_DRAWER),
            overwriteConflict = false
        )
        assertTrue(conflict.isFailure)

        val overwritten = GestureEngine.upsertHotkey(
            current,
            HotkeyBinding("F1", 131, GestureAction.OPEN_APP_DRAWER),
            overwriteConflict = true
        )
        assertTrue(overwritten.isSuccess)
        assertEquals(GestureAction.OPEN_APP_DRAWER, overwritten.getOrThrow().single().action)
    }
}
