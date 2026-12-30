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
import com.vela.launcher.domain.model.GestureBinding
import com.vela.launcher.domain.model.HomeShortcut
import com.vela.launcher.domain.model.HotkeyBinding
import com.vela.launcher.domain.model.LauncherSettings
import com.vela.launcher.domain.model.PinConfig
import com.vela.launcher.domain.model.RssSource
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
    val customStickers: List<CustomSticker> = emptyList(),
    val widgetStacks: List<WidgetStack> = defaultWidgetStacks(),
    val categoryConfigs: List<CategoryConfig> = AppCategorizer.defaultCategoryConfigs(),
    val manualCategoryOverrides: Map<String, String> = emptyMap(),
    val excludedFromAutoCategorize: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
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
        val STICKERS = stringPreferencesKey("custom_stickers")
        val WIDGET_STACKS = stringPreferencesKey("widget_stacks")
        val CATEGORIES = stringPreferencesKey("category_configs")
        val OVERRIDES = stringPreferencesKey("manual_category_overrides")
        val EXCLUDED_AUTO = stringPreferencesKey("excluded_from_auto")
        val HIDDEN_PKGS = stringPreferencesKey("hidden_packages")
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
            customStickers = decodeOrDefault(prefs[Keys.STICKERS]) { emptyList() },
            widgetStacks = decodeOrDefault(prefs[Keys.WIDGET_STACKS]) { defaultWidgetStacks() },
            categoryConfigs = decodeOrDefault(prefs[Keys.CATEGORIES]) { AppCategorizer.defaultCategoryConfigs() },
            manualCategoryOverrides = decodeOrDefault(prefs[Keys.OVERRIDES]) { emptyMap() },
            excludedFromAutoCategorize = decodeOrDefault(prefs[Keys.EXCLUDED_AUTO]) { emptySet() },
            hiddenPackages = decodeOrDefault(prefs[Keys.HIDDEN_PKGS]) { emptySet() },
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
            customStickers = current.customStickers,
            widgetStacks = current.widgetStacks,
            categoryConfigs = current.categoryConfigs,
            manualCategoryOverrides = current.manualCategoryOverrides,
            excludedFromAutoCategorize = current.excludedFromAutoCategorize,
            hiddenPackages = current.hiddenPackages,
            gestures = current.gestures,
            hotkeys = current.hotkeys,
            rssSources = current.rssSources
        )
    }

    suspend fun restoreFromBackup(payload: BackupPayload) {
        context.velaDataStore.edit { prefs ->
            prefs[Keys.SETTINGS] = json.encodeToString(payload.settings)
            prefs[Keys.SHORTCUTS] = json.encodeToString(payload.homeShortcuts)
            prefs[Keys.STICKERS] = json.encodeToString(payload.customStickers)
            prefs[Keys.WIDGET_STACKS] = json.encodeToString(payload.widgetStacks)
            if (payload.categoryConfigs.isNotEmpty()) {
                prefs[Keys.CATEGORIES] = json.encodeToString(payload.categoryConfigs)
            }
            prefs[Keys.OVERRIDES] = json.encodeToString(payload.manualCategoryOverrides)
            prefs[Keys.EXCLUDED_AUTO] = json.encodeToString(payload.excludedFromAutoCategorize)
            prefs[Keys.HIDDEN_PKGS] = json.encodeToString(payload.hiddenPackages)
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
