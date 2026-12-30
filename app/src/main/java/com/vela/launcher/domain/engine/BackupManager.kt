package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.BackupPayload
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class BackupPreview(
    val payload: BackupPayload,
    val missingPackages: List<String>,
    val validShortcutCount: Int,
    val stickerCount: Int,
    val rssCount: Int
)

/**
 * Versioned JSON backup serialization, integrity validation, and safe restore reconciliation.
 * Never exports PIN hashes or sensitive credentials.
 */
object BackupManager {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportToJson(payload: BackupPayload): String {
        return json.encodeToString(payload.copy(schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION))
    }

    fun parseAndValidate(
        rawJson: String,
        installedPackages: Set<String>
    ): Result<BackupPreview> {
        if (rawJson.isBlank()) {
            return Result.failure(IllegalArgumentException("Backup file is empty"))
        }
        return runCatching {
            val payload = json.decodeFromString<BackupPayload>(rawJson)
            if (payload.schemaVersion > BackupPayload.CURRENT_SCHEMA_VERSION || payload.schemaVersion < 1) {
                throw IllegalArgumentException("Unsupported backup schema version: ${payload.schemaVersion}")
            }

            val missingPackages = payload.homeShortcuts
                .map { it.packageName }
                .distinct()
                .filter { it !in installedPackages }

            val cleanedShortcuts = payload.homeShortcuts.filter { it.packageName in installedPackages }
            val cleanedOverrides = payload.manualCategoryOverrides.filterKeys { it in installedPackages }
            val cleanedHidden = payload.hiddenPackages.filter { it in installedPackages }.toSet()

            val reconciledPayload = payload.copy(
                homeShortcuts = cleanedShortcuts,
                manualCategoryOverrides = cleanedOverrides,
                hiddenPackages = cleanedHidden
            )

            BackupPreview(
                payload = reconciledPayload,
                missingPackages = missingPackages,
                validShortcutCount = cleanedShortcuts.size,
                stickerCount = reconciledPayload.customStickers.size,
                rssCount = reconciledPayload.rssSources.size
            )
        }
    }
}
