package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.HomeShortcut

data class LayoutSnapshot(
    val shortcuts: List<HomeShortcut>,
    val folders: List<HomeFolder>,
    val description: String
)

/**
 * Bounded undo history for Home Screen layout moves, folder edits, and deletions.
 */
class LayoutUndoManager(private val maxHistory: Int = 20) {

    private val stack = ArrayDeque<LayoutSnapshot>()

    val canUndo: Boolean get() = stack.isNotEmpty()
    val lastDescription: String? get() = stack.lastOrNull()?.description

    fun push(snapshot: LayoutSnapshot) {
        if (stack.size >= maxHistory) {
            stack.removeFirst()
        }
        stack.addLast(snapshot)
    }

    fun pop(): LayoutSnapshot? {
        return if (stack.isEmpty()) null else stack.removeLast()
    }

    fun clear() {
        stack.clear()
    }
}
