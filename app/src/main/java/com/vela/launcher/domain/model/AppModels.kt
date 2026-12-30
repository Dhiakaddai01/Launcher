package com.vela.launcher.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppCategory(val defaultOrder: Int) {
    COMMUNICATION(0),
    INTERNET(1),
    GAMES(2),
    MEDIA(3),
    PHOTOS(4),
    PRODUCTIVITY(5),
    SETTINGS(6),
    UTILITIES(7),
    SHOPPING(8),
    FINANCE(9),
    NAVIGATION(10),
    LIFESTYLE(11),
    EDUCATION(12),
    OTHER(13)
}

@Serializable
data class CategoryConfig(
    val id: String,
    val builtInCategory: AppCategory? = null,
    val customName: String? = null,
    val order: Int = 0,
    val isVisible: Boolean = true
)

data class InstalledApp(
    val id: String, // packageName + "/" + activityName + "#" + profileId
    val packageName: String,
    val activityName: String,
    val label: String,
    val systemCategory: Int = -1,
    val isWorkProfile: Boolean = false,
    val profileId: Int = 0,
    val isSystemApp: Boolean = false,
    val assignedCategoryId: String = AppCategory.OTHER.name,
    val installedTimeMs: Long = 0L
)

@Serializable
enum class HomeLayoutMode {
    STANDARD,
    MINIMAL,
    TILES,
    DASHBOARD
}

@Serializable
enum class DrawerLayoutMode {
    GRID,
    VERTICAL_LIST,
    TEXT_ONLY
}

@Serializable
enum class AppSortMode {
    ALPHABETICAL_ASC,
    ALPHABETICAL_DESC,
    MOST_USED,
    RECENTLY_USED,
    INSTALL_DATE,
    PACKAGE_NAME
}

@Serializable
enum class TileSize {
    SMALL,
    MEDIUM,
    WIDE,
    LARGE
}

@Serializable
data class HomeTile(
    val id: String,
    val title: String,
    val appId: String? = null,
    val packageName: String? = null,
    val folderId: String? = null,
    val size: TileSize = TileSize.MEDIUM,
    val colorHex: Long = 0xFF1E3A5F,
    val groupName: String = "Pinned",
    val order: Int = 0
)

@Serializable
enum class FolderSortMode {
    MANUAL,
    ALPHABETICAL
}

@Serializable
enum class FolderViewStyle {
    POPUP,
    FULLSCREEN
}

@Serializable
data class HomeFolder(
    val id: String,
    val name: String,
    val iconEmoji: String = "📁",
    val colorHex: Long = 0xFF1E293B,
    val pageIndex: Int = 0,
    val slotOrder: Int = 0,
    val isDockFolder: Boolean = false,
    val appIds: List<String> = emptyList(),
    val sortMode: FolderSortMode = FolderSortMode.MANUAL,
    val viewStyle: FolderViewStyle = FolderViewStyle.POPUP
)

@Serializable
data class TodoTask(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val createdAtMs: Long = 0L
)

@Serializable
data class EventCountdown(
    val id: String,
    val title: String,
    val targetEpochMs: Long
)

@Serializable
enum class ProfilePresetType {
    DEFAULT,
    WORK,
    HOME,
    STUDY,
    GAMING,
    TRAVEL,
    FOCUS
}

@Serializable
data class LauncherProfile(
    val id: String,
    val name: String,
    val presetType: ProfilePresetType = ProfilePresetType.DEFAULT,
    val layoutMode: HomeLayoutMode = HomeLayoutMode.STANDARD,
    val themePreset: ThemePreset = ThemePreset.AURORA_DARK,
    val hiddenPackagesOverlay: Set<String> = emptySet(),
    val hideNotifications: Boolean = false
)

@Serializable
enum class IconShape {
    CIRCLE,
    SQUIRCLE,
    ROUNDED_SQUARE,
    TEARDROP,
    HEXAGON
}

@Serializable
enum class ThemePreset {
    AURORA_DARK,
    DAYLIGHT_PAPER,
    EMERALD_SAGE,
    AMBER_DUSK,
    MIDNIGHT_GLASS
}

@Serializable
enum class FontChoice {
    SYSTEM_DEFAULT,
    SANS_CLEAN,
    SERIF_EDITORIAL,
    MONOSPACE_TECH
}

@Serializable
enum class HandednessBias {
    CENTER,
    RIGHT_HANDED,
    LEFT_HANDED
}

@Serializable
enum class PageTransitionStyle {
    SLIDE,
    FADE,
    ZOOM,
    DEPTH
}

@Serializable
enum class WebSearchEngine(val label: String, val queryUrlTemplate: String) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    BING("Bing", "https://www.bing.com/search?q=%s"),
    STARTPAGE("Startpage", "https://www.startpage.com/do/search?q=%s")
}

@Serializable
enum class BuiltInWidgetType {
    CLOCK_DATE,
    WEATHER,
    BATTERY,
    CALENDAR,
    NOTES,
    MEDIA,
    PHOTOS
}

@Serializable
data class HomeShortcut(
    val id: String,
    val appId: String,
    val packageName: String,
    val label: String,
    val pageIndex: Int = 0,
    val slotOrder: Int = 0,
    val isDockItem: Boolean = false,
    val pinnedAcrossPages: Boolean = false,
    val locked: Boolean = false
)

@Serializable
data class CustomSticker(
    val id: String,
    val text: String,
    val emoji: String = "✦",
    val backgroundColorHex: Long = 0xFF1E293B,
    val textColorHex: Long = 0xFFF8FAFC,
    val pageIndex: Int = 0,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.35f,
    val scale: Float = 1.0f,
    val imageUriString: String? = null
)

@Serializable
data class WidgetStackItem(
    val id: String,
    val builtInType: BuiltInWidgetType? = null,
    val appWidgetId: Int? = null,
    val providerLabel: String = ""
)

@Serializable
data class WidgetStack(
    val id: String,
    val title: String,
    val pageIndex: Int = 0,
    val activeIndex: Int = 0,
    val items: List<WidgetStackItem> = emptyList()
)

@Serializable
enum class GestureTrigger {
    DOUBLE_TAP_HOME,
    SWIPE_UP_HOME,
    SWIPE_DOWN_HOME,
    SWIPE_LEFT_HOME,
    SWIPE_RIGHT_HOME,
    LONG_PRESS_HOME
}

@Serializable
enum class GestureAction {
    NONE,
    OPEN_APP_DRAWER,
    OPEN_SEARCH,
    OPEN_NEWS,
    OPEN_WIDGETS,
    OPEN_SETTINGS,
    EXPAND_NOTIFICATIONS,
    LOCK_SCREEN,
    TOGGLE_DOCK,
    CYCLE_PROFILE
}

@Serializable
data class GestureBinding(
    val trigger: GestureTrigger,
    val action: GestureAction
)

@Serializable
data class HotkeyBinding(
    val keyCodeLabel: String,
    val keyCode: Int,
    val action: GestureAction
)

@Serializable
data class RssSource(
    val id: String,
    val title: String,
    val url: String,
    val enabled: Boolean = true,
    val order: Int = 0
)

data class RssArticle(
    val id: String,
    val title: String,
    val link: String,
    val summary: String,
    val sourceTitle: String,
    val publishedLabel: String = "",
    val imageUrl: String? = null
)

data class ContactResult(
    val id: String,
    val displayName: String,
    val phoneNumber: String? = null,
    val email: String? = null
)

@Serializable
data class PinConfig(
    val saltHex: String = "",
    val hashHex: String = "",
    val failedAttempts: Int = 0,
    val lockedUntilEpochMs: Long = 0L
) {
    val isSet: Boolean get() = saltHex.isNotEmpty() && hashHex.isNotEmpty()
}

@Serializable
data class DockSettings(
    val enabled: Boolean = true,
    val showLabels: Boolean = false,
    val cornerRadiusDp: Int = 24,
    val opacity: Float = 0.85f,
    val fixedAcrossPages: Boolean = true
)

@Serializable
data class DashboardConfig(
    val showClock: Boolean = true,
    val showAnalogClock: Boolean = false,
    val showHijriDate: Boolean = true,
    val showDeviceStats: Boolean = true,
    val showTasks: Boolean = true,
    val showCountdowns: Boolean = true,
    val showQuickNote: Boolean = true,
    val hidePersonalInfo: Boolean = false
)

@Serializable
data class ThemeSettings(
    val preset: ThemePreset = ThemePreset.AURORA_DARK,
    val adaptToWallpaper: Boolean = true,
    val extractedPrimaryArgb: Long? = null,
    val extractedAccentArgb: Long? = null,
    val cardOpacity: Float = 0.78f,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconPackPackage: String? = null,
    val iconSizeDp: Int = 54,
    val fontChoice: FontChoice = FontChoice.SYSTEM_DEFAULT,
    val liquidGlassEdgeGlow: Boolean = true,
    val ambientRainEffect: Boolean = false,
    val reduceMotion: Boolean = false,
    val monochromeIcons: Boolean = false,
    val showHomeLabels: Boolean = true,
    val showDrawerLabels: Boolean = true,
    val labelSizeSp: Int = 11,
    val pageTransitionStyle: PageTransitionStyle = PageTransitionStyle.SLIDE
)

@Serializable
data class LauncherSettings(
    val onboardingCompleted: Boolean = false,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.STANDARD,
    val drawerLayoutMode: DrawerLayoutMode = DrawerLayoutMode.GRID,
    val appSortMode: AppSortMode = AppSortMode.ALPHABETICAL_ASC,
    val homePageCount: Int = 2,
    val defaultHomePage: Int = 0,
    val circularScrolling: Boolean = false,
    val lockHomeLayout: Boolean = false,
    val lockedPages: Set<Int> = emptySet(),
    val showPageIndicators: Boolean = true,
    val gridColumns: Int = 4,
    val handednessBias: HandednessBias = HandednessBias.CENTER,
    val immersiveMode: Boolean = false,
    val showNotificationDots: Boolean = true,
    val showNotificationCounts: Boolean = true,
    val autoCategorizeEnabled: Boolean = true,
    val showAlphabeticalIndex: Boolean = true,
    val searchContactsEnabled: Boolean = true,
    val searchHistoryEnabled: Boolean = true,
    val searchUnitConversionEnabled: Boolean = true,
    val trackAppUsageLocally: Boolean = true,
    val lockSettingsWithPin: Boolean = false,
    val offlineOnlyMode: Boolean = false,
    val webSearchEngine: WebSearchEngine = WebSearchEngine.DUCKDUCKGO,
    val newsShowImages: Boolean = true,
    val preferredLanguageTag: String = "system",
    val quickNoteText: String = "",
    val activeProfileId: String = "profile_default",
    val dock: DockSettings = DockSettings(),
    val dashboard: DashboardConfig = DashboardConfig(),
    val theme: ThemeSettings = ThemeSettings()
)

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long,
    val appVersionName: String,
    val settings: LauncherSettings,
    val homeShortcuts: List<HomeShortcut> = emptyList(),
    val homeFolders: List<HomeFolder> = emptyList(),
    val homeTiles: List<HomeTile> = emptyList(),
    val customStickers: List<CustomSticker> = emptyList(),
    val widgetStacks: List<WidgetStack> = emptyList(),
    val categoryConfigs: List<CategoryConfig> = emptyList(),
    val manualCategoryOverrides: Map<String, String> = emptyMap(),
    val excludedFromAutoCategorize: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
    val appCustomLabels: Map<String, String> = emptyMap(),
    val todoTasks: List<TodoTask> = emptyList(),
    val countdowns: List<EventCountdown> = emptyList(),
    val profiles: List<LauncherProfile> = emptyList(),
    val gestures: List<GestureBinding> = emptyList(),
    val hotkeys: List<HotkeyBinding> = emptyList(),
    val rssSources: List<RssSource> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}
