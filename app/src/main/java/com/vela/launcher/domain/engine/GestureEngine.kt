package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.GestureAction
import com.vela.launcher.domain.model.GestureBinding
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HotkeyBinding

/**
 * Manages Gesture & Hotkey assignments and prevents conflicting duplicate mappings.
 */
object GestureEngine {

    fun defaultGestures(): List<GestureBinding> = listOf(
        GestureBinding(GestureTrigger.DOUBLE_TAP_HOME, GestureAction.LOCK_SCREEN),
        GestureBinding(GestureTrigger.SWIPE_DOWN_HOME, GestureAction.EXPAND_NOTIFICATIONS),
        GestureBinding(GestureTrigger.SWIPE_UP_HOME, GestureAction.OPEN_APP_DRAWER),
        GestureBinding(GestureTrigger.SWIPE_LEFT_HOME, GestureAction.OPEN_WIDGETS),
        GestureBinding(GestureTrigger.SWIPE_RIGHT_HOME, GestureAction.OPEN_NEWS),
        GestureBinding(GestureTrigger.LONG_PRESS_HOME, GestureAction.NONE)
    )

    fun updateGesture(
        current: List<GestureBinding>,
        trigger: GestureTrigger,
        newAction: GestureAction
    ): List<GestureBinding> {
        val map = current.associateBy { it.trigger }.toMutableMap()
        map[trigger] = GestureBinding(trigger, newAction)
        return GestureTrigger.entries.map { t -> map[t] ?: GestureBinding(t, GestureAction.NONE) }
    }

    fun findHotkeyConflict(
        current: List<HotkeyBinding>,
        keyCode: Int
    ): HotkeyBinding? {
        return current.firstOrNull { it.keyCode == keyCode }
    }

    fun upsertHotkey(
        current: List<HotkeyBinding>,
        binding: HotkeyBinding,
        overwriteConflict: Boolean = false
    ): Result<List<HotkeyBinding>> {
        val conflict = findHotkeyConflict(current, binding.keyCode)
        if (conflict != null && !overwriteConflict) {
            return Result.failure(IllegalStateException("Hotkey already mapped to ${conflict.action.name}"))
        }
        val filtered = current.filterNot { it.keyCode == binding.keyCode }
        return Result.success(filtered + binding)
    }
}
