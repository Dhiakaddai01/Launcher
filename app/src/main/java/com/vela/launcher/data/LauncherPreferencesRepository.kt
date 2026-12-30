package com.vela.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vela.launcher.domain.engine.AppCategorizer
import com.vela.launcher.domain.engine.GestureEngine
import com.vela.launcher.domain.model.BackupPayload
import com.vela.launcher.domain.model.BuiltInWidgetType
import com.vela.launcher.domain.model.CategoryConfig
import com.vela.launcher.domain.model.CustomSticker
import com.vela.launcher.domain.model.EventCountdown
import com.vela.launcher.domain.model.GestureBinding
import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.HomeLayoutMode
import com.vela.launcher.domain.model.HomeShortcut
import com.vela.launcher.domain.model.HomeTile
import com.vela.launcher.domain.model.HotkeyBinding
import com.vela.launcher.domain.model.LauncherProfile
import com.vela.launcher.domain.model.LauncherSettings
import com.vela.launcher.domain.model.PinConfig
import com.vela.launcher.domain.model.ProfilePresetType
import com.vela.launcher.domain.model.RssSource
import com.vela.launcher.domain.model.ThemePreset
import com.vela.launcher.domain.model.TodoTask
import com.vela.launcher.domain.model.WidgetStack
import com.vela.launcher.domain.model.WidgetStackItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.velaDataStore: DataStore<Preferences> by preferencesDataStore(name = "vela_launcher_prefs")

data class PersistedLauncherState(
    val settings: LauncherSettings = LauncherSettings(),
    val homeShortcuts: List<HomeShortcut> = emptyList(),
    val homeFolders: List<HomeFolder> = emptyList(),
    val homeTiles: List<HomeTile> = emptyList(),
    val customStickers: List<CustomSticker> = emptyList(),
    val widgetStacks: List<WidgetStack> = defaultWidgetStacks(),
    val categoryConfigs: List<CategoryConfig> = AppCategorizer.defaultCategoryConfigs(),
    val manualCategoryOverrides: Map<String, String> = emptyMap(),
    val excludedFromAutoCategorize: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
    val appCustomLabels: Map<String, String> = emptyMap(),
    val appUsageCounts: Map<String, Int> = emptyMap(),
    val appLastUsedMs: Map<String, Long> = emptyMap(),
    val excludedFromUsage: Set<String> = emptySet(),
    val todoTasks: List<TodoTask> = emptyList(),
    val countdowns: List<EventCountdown> = emptyList(),
    val profiles: List<LauncherProfile> = defaultProfiles(),
    val gestures: List<GestureBinding> = GestureEngine.defaultGestures(),
    val hotkeys: List<HotkeyBinding> = emptyList(),
    val rssSources: List<RssSource> = defaultRssSources(),
    val searchHistory: List<String> = emptyList(),
    val pinConfig: PinConfig = PinConfig()
)

private fun defaultWidgetStacks(): List<WidgetStack> = listOf(
    WidgetStack(
        id = "stack_primary",
        title = "Daily Essentials",
        pageIndex = 0,
        activeIndex = 0,
        items = listOf(
            WidgetStackItem("w_clock", builtInType = BuiltInWidgetType.CLOCK_DATE, providerLabel = "Clock & Date"),
            WidgetStackItem("w_weather", builtInType = BuiltInWidgetType.WEATHER, providerLabel = "Weather"),
            WidgetStackItem("w_battery", builtInType = BuiltInWidgetType.BATTERY, providerLabel = "Battery"),
            WidgetStackItem("w_notes", builtInType = BuiltInWidgetType.NOTES, providerLabel = "Quick Note")
        )
    )
)

private fun defaultProfiles(): List<LauncherProfile> = listOf(
    LauncherProfile(
        id = "profile_default",
        name = "Daily",
        presetType = ProfilePresetType.DEFAULT,
        layoutMode = HomeLayoutMode.STANDARD,
        themePreset = ThemePreset.AURORA_DARK
    ),
    LauncherProfile(
        id = "profile_work",
        name = "Work",
        presetType = ProfilePresetType.WORK,
        layoutMode = HomeLayoutMode.DASHBOARD,
        themePreset = ThemePreset.DAYLIGHT_PAPER
    ),
    LauncherProfile(
        id = "profile_focus",
        name = "Focus",
        presetType = ProfilePresetType.FOCUS,
        layoutMode = HomeLayoutMode.MINIMAL,
        themePreset = ThemePreset.MIDNIGHT_GLASS,
        hideNotifications = true
    ),
    LauncherProfile(
        id = "profile_tiles",
        name = "Tiles",
        presetType = ProfilePresetType.HOME,
        layoutMode = HomeLayoutMode.TILES,
        themePreset = ThemePreset.EMERALD_SAGE
    )
)

private fun defaultRssSources(): List<RssSource> = listOf(
    RssSource(
        id = "rss_nasa",
        title = "NASA Breaking News",
        url = "https://www.nasa.gov/rss/dyn/breaking_news.rss",
        enabled = true,
        order = 0
    ),
    RssSource(
        id = "rss_hn",
        title = "Hacker News",
        url = "https://hnrss.org/frontpage",
        enabled = false,
        order = 1
    )
)

class LauncherPreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val SETTINGS = stringPreferencesKey("settings")
        val SHORTCUTS = stringPreferencesKey("home_shortcuts")
        val FOLDERS = stringPreferencesKey("home_folders")
        val TILES = stringPreferencesKey("home_tiles")
        val STICKERS = stringPreferencesKey("custom_stickers")
        val WIDGET_STACKS = stringPreferencesKey("widget_stacks")
        val CATEGORIES = stringPreferencesKey("category_configs")
        val OVERRIDES = stringPreferencesKey("manual_category_overrides")
        val EXCLUDED_AUTO = stringPreferencesKey("excluded_from_auto")
        val HIDDEN_PKGS = stringPreferencesKey("hidden_packages")
        val CUSTOM_LABELS = stringPreferencesKey("app_custom_labels")
        val USAGE_COUNTS = stringPreferencesKey("app_usage_counts")
        val LAST_USED_MS = stringPreferencesKey("app_last_used_ms")
        val EXCLUDED_USAGE = stringPreferencesKey("excluded_from_usage")
        val TODO_TASKS = stringPreferencesKey("todo_tasks")
        val COUNTDOWNS = stringPreferencesKey("countdowns")
        val PROFILES = stringPreferencesKey("profiles")
        val GESTURES = stringPreferencesKey("gestures")
        val HOTKEYS = stringPreferencesKey("hotkeys")
        val RSS_SOURCES = stringPreferencesKey("rss_sources")
        val SEARCH_HISTORY = stringPreferencesKey("search_history")
        val PIN_CONFIG = stringPreferencesKey("pin_config")
    }

    val stateFlow: Flow<PersistedLauncherState> = context.velaDataStore.data.map { prefs ->
        PersistedLauncherState(
            settings = decodeOrDefault(prefs[Keys.SETTINGS]) { LauncherSettings() },
            homeShortcuts = decodeOrDefault(prefs[Keys.SHORTCUTS]) { emptyList() },
            homeFolders = decodeOrDefault(prefs[Keys.FOLDERS]) { emptyList() },
            homeTiles = decodeOrDefault(prefs[Keys.TILES]) { emptyList() },
            customStickers = decodeOrDefault(prefs[Keys.STICKERS]) { emptyList() },
            widgetStacks = decodeOrDefault(prefs[Keys.WIDGET_STACKS]) { defaultWidgetStacks() },
            categoryConfigs = decodeOrDefault(prefs[Keys.CATEGORIES]) { AppCategorizer.defaultCategoryConfigs() },
            manualCategoryOverrides = decodeOrDefault(prefs[Keys.OVERRIDES]) { emptyMap() },
            excludedFromAutoCategorize = decodeOrDefault(prefs[Keys.EXCLUDED_AUTO]) { emptySet() },
            hiddenPackages = decodeOrDefault(prefs[Keys.HIDDEN_PKGS]) { emptySet() },
            appCustomLabels = decodeOrDefault(prefs[Keys.CUSTOM_LABELS]) { emptyMap() },
            appUsageCounts = decodeOrDefault(prefs[Keys.USAGE_COUNTS]) { emptyMap() },
            appLastUsedMs = decodeOrDefault(prefs[Keys.LAST_USED_MS]) { emptyMap() },
            excludedFromUsage = decodeOrDefault(prefs[Keys.EXCLUDED_USAGE]) { emptySet() },
            todoTasks = decodeOrDefault(prefs[Keys.TODO_TASKS]) { emptyList() },
            countdowns = decodeOrDefault(prefs[Keys.COUNTDOWNS]) { emptyList() },
            profiles = decodeOrDefault(prefs[Keys.PROFILES]) { defaultProfiles() },
            gestures = decodeOrDefault(prefs[Keys.GESTURES]) { GestureEngine.defaultGestures() },
            hotkeys = decodeOrDefault(prefs[Keys.HOTKEYS]) { emptyList() },
            rssSources = decodeOrDefault(prefs[Keys.RSS_SOURCES]) { defaultRssSources() },
            searchHistory = decodeOrDefault(prefs[Keys.SEARCH_HISTORY]) { emptyList() },
            pinConfig = decodeOrDefault(prefs[Keys.PIN_CONFIG]) { PinConfig() }
        )
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.velaDataStore.edit { prefs ->
            val current = decodeOrDefault(prefs[Keys.SETTINGS]) { LauncherSettings() }
            prefs[Keys.SETTINGS] = json.encodeToString(transform(current))
        }
    }

    suspend fun saveHomeShortcuts(shortcuts: List<HomeShortcut>) {
        context.velaDataStore.edit { it[Keys.SHORTCUTS] = json.encodeToString(shortcuts) }
    }

    suspend fun saveHomeFolders(folders: List<HomeFolder>) {
        context.velaDataStore.edit { it[Keys.FOLDERS] = json.encodeToString(folders) }
    }

    suspend fun saveHomeTiles(tiles: List<HomeTile>) {
        context.velaDataStore.edit { it[Keys.TILES] = json.encodeToString(tiles) }
    }

    suspend fun saveCustomStickers(stickers: List<CustomSticker>) {
        context.velaDataStore.edit { it[Keys.STICKERS] = json.encodeToString(stickers) }
    }

    suspend fun saveWidgetStacks(stacks: List<WidgetStack>) {
        context.velaDataStore.edit { it[Keys.WIDGET_STACKS] = json.encodeToString(stacks) }
    }

    suspend fun saveCategoryConfigs(categories: List<CategoryConfig>) {
        context.velaDataStore.edit { it[Keys.CATEGORIES] = json.encodeToString(categories) }
    }

    suspend fun saveManualOverrides(overrides: Map<String, String>) {
        context.velaDataStore.edit { it[Keys.OVERRIDES] = json.encodeToString(overrides) }
    }

    suspend fun saveExcludedFromAuto(excluded: Set<String>) {
        context.velaDataStore.edit { it[Keys.EXCLUDED_AUTO] = json.encodeToString(excluded) }
    }

    suspend fun saveHiddenPackages(hidden: Set<String>) {
        context.velaDataStore.edit { it[Keys.HIDDEN_PKGS] = json.encodeToString(hidden) }
    }

    suspend fun saveCustomLabels(labels: Map<String, String>) {
        context.velaDataStore.edit { it[Keys.CUSTOM_LABELS] = json.encodeToString(labels) }
    }

    suspend fun recordAppUsage(packageName: String, timestampMs: Long) {
        context.velaDataStore.edit { prefs ->
            val counts = decodeOrDefault(prefs[Keys.USAGE_COUNTS]) { emptyMap<String, Int>() }.toMutableMap()
            val lastUsed = decodeOrDefault(prefs[Keys.LAST_USED_MS]) { emptyMap<String, Long>() }.toMutableMap()
            counts[packageName] = (counts[packageName] ?: 0) + 1
            lastUsed[packageName] = timestampMs
            prefs[Keys.USAGE_COUNTS] = json.encodeToString(counts)
            prefs[Keys.LAST_USED_MS] = json.encodeToString(lastUsed)
        }
    }

    suspend fun clearUsageHistory() {
        context.velaDataStore.edit { prefs ->
            prefs[Keys.USAGE_COUNTS] = json.encodeToString(emptyMap<String, Int>())
            prefs[Keys.LAST_USED_MS] = json.encodeToString(emptyMap<String, Long>())
        }
    }

    suspend fun saveExcludedFromUsage(excluded: Set<String>) {
        context.velaDataStore.edit { it[Keys.EXCLUDED_USAGE] = json.encodeToString(excluded) }
    }

    suspend fun saveTodoTasks(tasks: List<TodoTask>) {
        context.velaDataStore.edit { it[Keys.TODO_TASKS] = json.encodeToString(tasks) }
    }

    suspend fun saveCountdowns(countdowns: List<EventCountdown>) {
        context.velaDataStore.edit { it[Keys.COUNTDOWNS] = json.encodeToString(countdowns) }
    }

    suspend fun saveProfiles(profiles: List<LauncherProfile>) {
        context.velaDataStore.edit { it[Keys.PROFILES] = json.encodeToString(profiles) }
    }

    suspend fun saveGestures(gestures: List<GestureBinding>) {
        context.velaDataStore.edit { it[Keys.GESTURES] = json.encodeToString(gestures) }
    }

    suspend fun saveHotkeys(hotkeys: List<HotkeyBinding>) {
        context.velaDataStore.edit { it[Keys.HOTKEYS] = json.encodeToString(hotkeys) }
    }

    suspend fun saveRssSources(sources: List<RssSource>) {
        context.velaDataStore.edit { it[Keys.RSS_SOURCES] = json.encodeToString(sources) }
    }

    suspend fun saveSearchHistory(history: List<String>) {
        context.velaDataStore.edit { it[Keys.SEARCH_HISTORY] = json.encodeToString(history) }
    }

    suspend fun savePinConfig(pinConfig: PinConfig) {
        context.velaDataStore.edit { it[Keys.PIN_CONFIG] = json.encodeToString(pinConfig) }
    }

    suspend fun buildBackupPayload(appVersionName: String): BackupPayload {
        val current = stateFlow.first()
        return BackupPayload(
            schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = System.currentTimeMillis(),
            appVersionName = appVersionName,
            settings = current.settings,
            homeShortcuts = current.homeShortcuts,
            homeFolders = current.homeFolders,
            homeTiles = current.homeTiles,
            customStickers = current.customStickers,
            widgetStacks = current.widgetStacks,
            categoryConfigs = current.categoryConfigs,
            manualCategoryOverrides = current.manualCategoryOverrides,
            excludedFromAutoCategorize = current.excludedFromAutoCategorize,
            hiddenPackages = current.hiddenPackages,
            appCustomLabels = current.appCustomLabels,
            todoTasks = current.todoTasks,
            countdowns = current.countdowns,
            profiles = current.profiles,
            gestures = current.gestures,
            hotkeys = current.hotkeys,
            rssSources = current.rssSources
        )
    }

    suspend fun restoreFromBackup(payload: BackupPayload) {
        context.velaDataStore.edit { prefs ->
            prefs[Keys.SETTINGS] = json.encodeToString(payload.settings)
            prefs[Keys.SHORTCUTS] = json.encodeToString(payload.homeShortcuts)
            prefs[Keys.FOLDERS] = json.encodeToString(payload.homeFolders)
            prefs[Keys.TILES] = json.encodeToString(payload.homeTiles)
            prefs[Keys.STICKERS] = json.encodeToString(payload.customStickers)
            prefs[Keys.WIDGET_STACKS] = json.encodeToString(payload.widgetStacks)
            if (payload.categoryConfigs.isNotEmpty()) {
                prefs[Keys.CATEGORIES] = json.encodeToString(payload.categoryConfigs)
            }
            prefs[Keys.OVERRIDES] = json.encodeToString(payload.manualCategoryOverrides)
            prefs[Keys.EXCLUDED_AUTO] = json.encodeToString(payload.excludedFromAutoCategorize)
            prefs[Keys.HIDDEN_PKGS] = json.encodeToString(payload.hiddenPackages)
            prefs[Keys.CUSTOM_LABELS] = json.encodeToString(payload.appCustomLabels)
            prefs[Keys.TODO_TASKS] = json.encodeToString(payload.todoTasks)
            prefs[Keys.COUNTDOWNS] = json.encodeToString(payload.countdowns)
            if (payload.profiles.isNotEmpty()) {
                prefs[Keys.PROFILES] = json.encodeToString(payload.profiles)
            }
            if (payload.gestures.isNotEmpty()) {
                prefs[Keys.GESTURES] = json.encodeToString(payload.gestures)
            }
            prefs[Keys.HOTKEYS] = json.encodeToString(payload.hotkeys)
            if (payload.rssSources.isNotEmpty()) {
                prefs[Keys.RSS_SOURCES] = json.encodeToString(payload.rssSources)
            }
        }
    }

    suspend fun resetAll() {
        context.velaDataStore.edit { it.clear() }
    }

    private inline fun <reified T> decodeOrDefault(raw: String?, default: () -> T): T {
        if (raw.isNullOrBlank()) return default()
        return runCatching { json.decodeFromString<T>(raw) }.getOrElse { default() }
    }
}
