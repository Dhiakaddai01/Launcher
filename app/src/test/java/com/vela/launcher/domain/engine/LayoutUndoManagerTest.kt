package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.HomeShortcut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutUndoManagerTest {

    @Test
    fun enforcesBoundedStackAndLifoOrder() {
        val manager = LayoutUndoManager(maxHistory = 2)
        assertFalse(manager.canUndo)
        assertNull(manager.pop())

        manager.push(LayoutSnapshot(listOf(HomeShortcut("1", "a1", "p1", "A")), emptyList(), "First"))
        manager.push(LayoutSnapshot(listOf(HomeShortcut("2", "a2", "p2", "B")), emptyList(), "Second"))
        manager.push(LayoutSnapshot(listOf(HomeShortcut("3", "a3", "p3", "C")), emptyList(), "Third"))

        assertTrue(manager.canUndo)
        assertEquals("Third", manager.pop()?.description)
        assertEquals("Second", manager.pop()?.description)
        assertNull(manager.pop())
        assertFalse(manager.canUndo)
    }
}
