package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.BackupPayload
import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.HomeShortcut
import com.vela.launcher.domain.model.LauncherSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {

    @Test
    fun exportAndRestoreRoundTripPrunesUninstalledApps() {
        val payload = BackupPayload(
            exportedAtEpochMs = 1700000000000L,
            appVersionName = "1.0.0",
            settings = LauncherSettings(gridColumns = 5, immersiveMode = true),
            homeShortcuts = listOf(
                HomeShortcut("s1", "a1", "com.installed.app", "Installed"),
                HomeShortcut("s2", "a2", "com.removed.app", "Removed")
            ),
            homeFolders = listOf(HomeFolder("f1", "Work", appIds = listOf("a1"))),
            hiddenPackages = setOf("com.installed.app", "com.removed.app")
        )

        val json = BackupManager.exportToJson(payload)
        val parsed = BackupManager.parseAndValidate(json, setOf("com.installed.app"))

        assertTrue(parsed.isSuccess)
        val preview = parsed.getOrThrow()
        assertEquals(1, preview.validShortcutCount)
        assertEquals(1, preview.folderCount)
        assertEquals(listOf("com.removed.app"), preview.missingPackages)
        assertEquals(setOf("com.installed.app"), preview.payload.hiddenPackages)
        assertEquals(5, preview.payload.settings.gridColumns)
    }

    @Test
    fun acceptsV1BackupBackwardsCompatiblyAndRejectsFutureSchema() {
        val v1Json = """{"schemaVersion": 1, "exportedAtEpochMs": 1, "appVersionName": "1.0.0", "settings": {}}"""
        assertTrue(BackupManager.parseAndValidate(v1Json, emptySet()).isSuccess)

        assertTrue(BackupManager.parseAndValidate("{not valid json", emptySet()).isFailure)
        val futureSchema = """{"schemaVersion": 999, "exportedAtEpochMs": 1, "appVersionName": "9.0", "settings": {}}"""
        assertTrue(BackupManager.parseAndValidate(futureSchema, emptySet()).isFailure)
    }
}
