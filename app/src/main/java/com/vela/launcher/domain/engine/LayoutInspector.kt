package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.HomeShortcut
import com.vela.launcher.domain.model.InstalledApp

data class LayoutAuditReport(
    val brokenShortcutIds: List<String>,
    val duplicateShortcutIds: List<String>,
    val hiddenPinnedShortcutIds: List<String>,
    val emptyFolderIds: List<String>
) {
    val totalIssues: Int
        get() = brokenShortcutIds.size + duplicateShortcutIds.size + hiddenPinnedShortcutIds.size + emptyFolderIds.size
}

/**
 * Inspects Home Screen layout health for broken shortcuts (uninstalled apps),
 * duplicate entries on the same page, hidden apps still pinned, and empty folders.
 */
object LayoutInspector {

    fun audit(
        shortcuts: List<HomeShortcut>,
        folders: List<HomeFolder>,
        installedApps: List<InstalledApp>,
        hiddenPackages: Set<String>
    ): LayoutAuditReport {
        val validAppIds = installedApps.map { it.id }.toSet()
        val broken = mutableListOf<String>()
        val duplicates = mutableListOf<String>()
        val hiddenPinned = mutableListOf<String>()
        val seenPerPage = mutableSetOf<Pair<Int, String>>()

        for (shortcut in shortcuts) {
            if (shortcut.appId !in validAppIds) {
                broken += shortcut.id
                continue
            }
            if (shortcut.packageName in hiddenPackages) {
                hiddenPinned += shortcut.id
            }
            if (!seenPerPage.add(shortcut.pageIndex to shortcut.appId)) {
                duplicates += shortcut.id
            }
        }

        val emptyFolders = folders
            .filter { folder -> folder.appIds.none { it in validAppIds } }
            .map { it.id }

        return LayoutAuditReport(
            brokenShortcutIds = broken,
            duplicateShortcutIds = duplicates,
            hiddenPinnedShortcutIds = hiddenPinned,
            emptyFolderIds = emptyFolders
        )
    }

    fun clean(
        shortcuts: List<HomeShortcut>,
        folders: List<HomeFolder>,
        installedApps: List<InstalledApp>,
        hiddenPackages: Set<String>
    ): Pair<List<HomeShortcut>, List<HomeFolder>> {
        val report = audit(shortcuts, folders, installedApps, hiddenPackages)
        val removeShortcutIds = (report.brokenShortcutIds + report.duplicateShortcutIds + report.hiddenPinnedShortcutIds).toSet()
        val validAppIds = installedApps.map { it.id }.toSet()
        val cleanedShortcuts = shortcuts.filterNot { it.id in removeShortcutIds }
        val cleanedFolders = folders
            .map { folder -> folder.copy(appIds = folder.appIds.filter { it in validAppIds }.distinct()) }
            .filter { it.appIds.isNotEmpty() }
        return cleanedShortcuts to cleanedFolders
    }
}
