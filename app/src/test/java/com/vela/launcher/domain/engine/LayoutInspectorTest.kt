package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.HomeShortcut
import com.vela.launcher.domain.model.InstalledApp
import org.junit.Assert.assertEquals
import org.junit.Test

class LayoutInspectorTest {

    private val apps = listOf(
        InstalledApp("a1", "com.app.one", "Main", "One"),
        InstalledApp("a2", "com.app.two", "Main", "Two")
    )

    @Test
    fun auditsAndCleansBrokenDuplicateHiddenAndEmptyItems() {
        val shortcuts = listOf(
            HomeShortcut("s1", "a1", "com.app.one", "One", pageIndex = 0),
            HomeShortcut("s2", "a1", "com.app.one", "One Dup", pageIndex = 0),
            HomeShortcut("s3", "a99", "com.missing", "Missing", pageIndex = 0),
            HomeShortcut("s4", "a2", "com.app.two", "HiddenPinned", pageIndex = 0)
        )
        val folders = listOf(
            HomeFolder("f1", "Empty", appIds = listOf("a99")),
            HomeFolder("f2", "Valid", appIds = listOf("a1", "a99"))
        )

        val report = LayoutInspector.audit(shortcuts, folders, apps, hiddenPackages = setOf("com.app.two"))
        assertEquals(listOf("s3"), report.brokenShortcutIds)
        assertEquals(listOf("s2"), report.duplicateShortcutIds)
        assertEquals(listOf("s4"), report.hiddenPinnedShortcutIds)
        assertEquals(listOf("f1"), report.emptyFolderIds)
        assertEquals(4, report.totalIssues)

        val (cleanedShortcuts, cleanedFolders) = LayoutInspector.clean(shortcuts, folders, apps, hiddenPackages = setOf("com.app.two"))
        assertEquals(listOf("s1"), cleanedShortcuts.map { it.id })
        assertEquals(1, cleanedFolders.size)
        assertEquals(listOf("a1"), cleanedFolders.first().appIds)
    }
}
