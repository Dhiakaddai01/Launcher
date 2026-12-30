package com.vela.launcher.ui

import android.app.ActivityManager
import android.app.Application
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vela.launcher.BuildConfig
import com.vela.launcher.VelaApplication
import com.vela.launcher.data.BuiltInWallpaperStyle
import com.vela.launcher.data.DeepShortcutItem
import com.vela.launcher.data.IconPackInfo
import com.vela.launcher.data.PersistedLauncherState
import com.vela.launcher.data.ShareLayoutHelper
import com.vela.launcher.data.SystemWidgetProviderItem
import com.vela.launcher.domain.engine.AppCategorizer
import com.vela.launcher.domain.engine.BackupManager
import com.vela.launcher.domain.engine.BackupPreview
import com.vela.launcher.domain.engine.GestureEngine
import com.vela.launcher.domain.engine.LayoutAuditReport
import com.vela.launcher.domain.engine.LayoutInspector
import com.vela.launcher.domain.engine.LayoutSnapshot
import com.vela.launcher.domain.engine.LayoutUndoManager
import com.vela.launcher.domain.engine.PinSecurity
import com.vela.launcher.domain.engine.QuickActionType
import com.vela.launcher.domain.engine.RssParser
import com.vela.launcher.domain.engine.SearchEngine
import com.vela.launcher.domain.engine.SmartSearchOutput
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.AppSortMode
import com.vela.launcher.domain.model.BuiltInWidgetType
import com.vela.launcher.domain.model.CategoryConfig
import com.vela.launcher.domain.model.CustomSticker
import com.vela.launcher.domain.model.DrawerLayoutMode
import com.vela.launcher.domain.model.EventCountdown
import com.vela.launcher.domain.model.GestureAction
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.HomeLayoutMode
import com.vela.launcher.domain.model.HomeShortcut
import com.vela.launcher.domain.model.HomeTile
import com.vela.launcher.domain.model.HotkeyBinding
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.domain.model.LauncherProfile
import com.vela.launcher.domain.model.LauncherSettings
import com.vela.launcher.domain.model.PinConfig
import com.vela.launcher.domain.model.ProfilePresetType
import com.vela.launcher.domain.model.RssArticle
import com.vela.launcher.domain.model.RssSource
import com.vela.launcher.domain.model.ThemePreset
import com.vela.launcher.domain.model.ThemeSettings
import com.vela.launcher.domain.model.TileSize
import com.vela.launcher.domain.model.TodoTask
import com.vela.launcher.domain.model.WebSearchEngine
import com.vela.launcher.domain.model.WidgetStack
import com.vela.launcher.domain.model.WidgetStackItem
import com.vela.launcher.system.DefaultLauncherHelper
import com.vela.launcher.system.PackageChangeReceiver
import com.vela.launcher.system.VelaAccessibilityService
import com.vela.launcher.system.VelaNotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class LauncherDestination {
    HOME,
    APP_DRAWER,
    SEARCH,
    NEWS,
    WIDGETS,
    PREFERENCES
}

data class NewsUiState(
    val isLoading: Boolean = false,
    val articles: List<RssArticle> = emptyList(),
    val errors: List<String> = emptyList(),
    val isOffline: Boolean = false
)

data class DeviceDiagnostics(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val storageFreeGb: Int = 0,
    val storageTotalGb: Int = 0,
    val ramAvailableMb: Long = 0L,
    val ramTotalMb: Long = 0L
)

data class LauncherUiState(
    val persisted: PersistedLauncherState = PersistedLauncherState(),
    val installedApps: List<InstalledApp> = emptyList(),
    val availableIconPacks: List<IconPackInfo> = emptyList(),
    val systemWidgetProviders: List<SystemWidgetProviderItem> = emptyList(),
    val notificationBadges: Map<String, Int> = emptyMap(),
    val destination: LauncherDestination = LauncherDestination.HOME,
    val currentHomePage: Int = 0,
    val isEditingHome: Boolean = false,
    val canUndoLayout: Boolean = false,
    val activeFolder: HomeFolder? = null,
    val searchQuery: String = "",
    val searchOutput: SmartSearchOutput = SearchEngine.search("", emptyList(), emptySet(), emptyList(), WebSearchEngine.DUCKDUCKGO),
    val hasContactsPermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val hasAccessibilityEnabled: Boolean = false,
    val isDefaultLauncher: Boolean = false,
    val hasWallpaperBackup: Boolean = false,
    val diagnostics: DeviceDiagnostics = DeviceDiagnostics(),
    val batteryPercent: Int = 100,
    val newsState: NewsUiState = NewsUiState(),
    val hiddenVaultUnlocked: Boolean = false,
    val settingsUnlocked: Boolean = false,
    val pinError: String? = null,
    val statusMessage: String? = null,
    val pendingBackupPreview: BackupPreview? = null,
    val layoutAuditReport: LayoutAuditReport? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as VelaApplication
    private val prefsRepo = app.preferencesRepository
    private val appsRepo = app.installedAppsRepository
    private val iconPackRepo = app.iconPackRepository
    private val contactsRepo = app.contactsRepository
    private val wallpaperRepo = app.wallpaperRepository
    private val widgetsRepo = app.widgetsRepository
    private val newsRepo = app.newsRepository

    private val undoManager = LayoutUndoManager()

    private val rawInstalledApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val availableIconPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())
    private val systemWidgets = MutableStateFlow<List<SystemWidgetProviderItem>>(emptyList())
    private val destination = MutableStateFlow(LauncherDestination.HOME)
    private val currentHomePage = MutableStateFlow(0)
    private val isEditingHome = MutableStateFlow(false)
    private val canUndoLayout = MutableStateFlow(false)
    private val activeFolderId = MutableStateFlow<String?>(null)
    private val searchQuery = MutableStateFlow("")
    private val searchOutput = MutableStateFlow(
        SearchEngine.search("", emptyList(), emptySet(), emptyList(), WebSearchEngine.DUCKDUCKGO)
    )
    private val newsState = MutableStateFlow(NewsUiState())
    private val hiddenVaultUnlocked = MutableStateFlow(false)
    private val settingsUnlocked = MutableStateFlow(false)
    private val pinError = MutableStateFlow<String?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val pendingBackupPreview = MutableStateFlow<BackupPreview?>(null)
    private val layoutAuditReport = MutableStateFlow<LayoutAuditReport?>(null)
    private val permissionSnapshot = MutableStateFlow(readPermissionSnapshot())

    private val packageReceiver = PackageChangeReceiver { _, _ ->
        refreshInstalledApps()
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        prefsRepo.stateFlow,
        rawInstalledApps,
        availableIconPacks,
        systemWidgets,
        VelaNotificationListenerService.badgeCounts,
        destination,
        currentHomePage,
        isEditingHome,
        canUndoLayout,
        activeFolderId,
        searchQuery,
        searchOutput,
        newsState,
        hiddenVaultUnlocked,
        settingsUnlocked,
        pinError,
        statusMessage,
        pendingBackupPreview,
        layoutAuditReport,
        permissionSnapshot
    ) { values ->
        val persisted = values[0] as PersistedLauncherState
        val rawApps = values[1] as List<InstalledApp>
        @Suppress("UNCHECKED_CAST")
        val packs = values[2] as List<IconPackInfo>
        @Suppress("UNCHECKED_CAST")
        val widgets = values[3] as List<SystemWidgetProviderItem>
        @Suppress("UNCHECKED_CAST")
        val badges = values[4] as Map<String, Int>
        val dest = values[5] as LauncherDestination
        val page = values[6] as Int
        val editing = values[7] as Boolean
        val canUndo = values[8] as Boolean
        val folderId = values[9] as String?
        val query = values[10] as String
        val searchOut = values[11] as SmartSearchOutput
        val news = values[12] as NewsUiState
        val vaultUnlocked = values[13] as Boolean
        val prefsUnlocked = values[14] as Boolean
        val pError = values[15] as String?
        val status = values[16] as String?
        val preview = values[17] as BackupPreview?
        val audit = values[18] as LayoutAuditReport?
        val perms = values[19] as PermissionSnapshot

        val activeProfile = persisted.profiles.firstOrNull { it.id == persisted.settings.activeProfileId }
        val effectiveHidden = persisted.hiddenPackages + (activeProfile?.hiddenPackagesOverlay ?: emptySet())
        val hideBadgesByProfile = activeProfile?.hideNotifications == true

        val categorized = AppCategorizer.categorizeAll(
            apps = rawApps,
            autoCategorizeEnabled = persisted.settings.autoCategorizeEnabled,
            manualOverrides = persisted.manualCategoryOverrides,
            excludedFromAuto = persisted.excludedFromAutoCategorize,
            categories = persisted.categoryConfigs
        ).map { installed ->
            val customLabel = persisted.appCustomLabels[installed.packageName]
            if (!customLabel.isNullOrBlank()) installed.copy(label = customLabel) else installed
        }

        val showDots = persisted.settings.showNotificationDots && !hideBadgesByProfile

        LauncherUiState(
            persisted = persisted.copy(hiddenPackages = effectiveHidden),
            installedApps = categorized,
            availableIconPacks = packs,
            systemWidgetProviders = widgets,
            notificationBadges = if (showDots) badges else emptyMap(),
            destination = dest,
            currentHomePage = page.coerceIn(0, (persisted.settings.homePageCount - 1).coerceAtLeast(0)),
            isEditingHome = editing,
            canUndoLayout = canUndo,
            activeFolder = persisted.homeFolders.firstOrNull { it.id == folderId },
            searchQuery = query,
            searchOutput = searchOut,
            hasContactsPermission = perms.contacts,
            hasNotificationPermission = perms.notifications,
            hasAccessibilityEnabled = perms.accessibility,
            isDefaultLauncher = perms.defaultLauncher,
            hasWallpaperBackup = perms.wallpaperBackup,
            diagnostics = perms.diagnostics,
            batteryPercent = perms.diagnostics.batteryPercent,
            newsState = news,
            hiddenVaultUnlocked = vaultUnlocked,
            settingsUnlocked = prefsUnlocked,
            pinError = pError,
            statusMessage = status,
            pendingBackupPreview = preview,
            layoutAuditReport = audit
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState()
    )

    init {
        packageReceiver.register(app)
        widgetsRepo.startListening()
        refreshInstalledApps()
        refreshWallpaperColors()
        refreshNews()
    }

    override fun onCleared() {
        super.onCleared()
        packageReceiver.unregister(app)
        widgetsRepo.stopListening()
    }

    fun refreshSystemStatus() {
        permissionSnapshot.value = readPermissionSnapshot()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appsRepo.loadInstalledApps()
            rawInstalledApps.value = apps
            availableIconPacks.value = iconPackRepo.discoverIconPacks()
            systemWidgets.value = widgetsRepo.listInstalledProviders()
            val persisted = uiState.value.persisted
            if (persisted.homeShortcuts.isEmpty() && apps.isNotEmpty()) {
                val starter = apps.take(8).mapIndexed { index, installedApp ->
                    HomeShortcut(
                        id = UUID.randomUUID().toString(),
                        appId = installedApp.id,
                        packageName = installedApp.packageName,
                        label = installedApp.label,
                        pageIndex = 0,
                        slotOrder = index,
                        isDockItem = index < 4
                    )
                }
                prefsRepo.saveHomeShortcuts(starter)
            }
            if (persisted.homeTiles.isEmpty() && apps.isNotEmpty()) {
                val starterTiles = apps.take(6).mapIndexed { idx, installedApp ->
                    val size = when (idx) {
                        0 -> TileSize.WIDE
                        1, 2 -> TileSize.MEDIUM
                        else -> TileSize.SMALL
                    }
                    val colors = listOf(0xFF1D4ED8, 0xFF0F766E, 0xFF7C3AED, 0xFF0369A1, 0xFFB45309, 0xFF334155)
                    HomeTile(
                        id = UUID.randomUUID().toString(),
                        title = installedApp.label,
                        appId = installedApp.id,
                        packageName = installedApp.packageName,
                        size = size,
                        colorHex = colors[idx % colors.size],
                        order = idx
                    )
                }
                prefsRepo.saveHomeTiles(starterTiles)
            }
            recomputeSearch(searchQuery.value)
        }
    }

    suspend fun loadAppIcon(installedApp: InstalledApp, iconPackPackage: String?): Drawable? {
        return appsRepo.loadAppIcon(installedApp, iconPackPackage)
    }

    fun loadDeepShortcuts(installedApp: InstalledApp): List<DeepShortcutItem> {
        return appsRepo.loadDeepAppShortcuts(installedApp)
    }

    fun launchDeepShortcut(item: DeepShortcutItem) {
        if (!appsRepo.launchDeepShortcut(item)) {
            statusMessage.value = "Shortcut unavailable"
        }
    }

    fun navigateTo(dest: LauncherDestination) {
        destination.value = dest
        if (dest != LauncherDestination.HOME) {
            isEditingHome.value = false
        }
        if (dest == LauncherDestination.NEWS && newsState.value.articles.isEmpty()) {
            refreshNews()
        }
    }

    fun setCurrentHomePage(page: Int) {
        val count = uiState.value.persisted.settings.homePageCount.coerceAtLeast(1)
        val circular = uiState.value.persisted.settings.circularScrolling
        currentHomePage.value = if (circular) {
            ((page % count) + count) % count
        } else {
            page.coerceIn(0, count - 1)
        }
    }

    fun toggleEditHome(editing: Boolean = !isEditingHome.value) {
        val settings = uiState.value.persisted.settings
        if (editing && (settings.lockHomeLayout || currentHomePage.value in settings.lockedPages)) {
            statusMessage.value = "Layout is locked — unlock in Preferences to edit"
            return
        }
        isEditingHome.value = editing
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(onboardingCompleted = true) }
        }
    }

    fun launchApp(installedApp: InstalledApp) {
        if (appsRepo.launchApp(installedApp)) {
            val s = uiState.value.persisted.settings
            if (s.trackAppUsageLocally && installedApp.packageName !in uiState.value.persisted.excludedFromUsage) {
                viewModelScope.launch {
                    prefsRepo.recordAppUsage(installedApp.packageName, System.currentTimeMillis())
                }
            }
        } else {
            statusMessage.value = "App could not be launched (may have been removed)"
            refreshInstalledApps()
        }
    }

    fun openAppInfo(installedApp: InstalledApp) = appsRepo.openAppInfo(installedApp)
    fun openInPlayStore(packageName: String) = appsRepo.openInPlayStore(packageName)
    fun requestUninstall(installedApp: InstalledApp) = appsRepo.requestUninstall(installedApp)

    private fun pushUndoSnapshot(description: String) {
        val persisted = uiState.value.persisted
        undoManager.push(
            LayoutSnapshot(
                shortcuts = persisted.homeShortcuts,
                folders = persisted.homeFolders,
                description = description
            )
        )
        canUndoLayout.value = undoManager.canUndo
    }

    fun undoLastLayoutChange() {
        val snapshot = undoManager.pop() ?: return
        canUndoLayout.value = undoManager.canUndo
        viewModelScope.launch {
            prefsRepo.saveHomeShortcuts(snapshot.shortcuts)
            prefsRepo.saveHomeFolders(snapshot.folders)
            statusMessage.value = "Undid: ${snapshot.description}"
        }
    }

    fun pinAppToHome(installedApp: InstalledApp, isDock: Boolean = false) {
        viewModelScope.launch {
            val current = uiState.value.persisted.homeShortcuts
            if (current.any { it.appId == installedApp.id && it.pageIndex == currentHomePage.value && it.isDockItem == isDock }) {
                statusMessage.value = "${installedApp.label} is already placed here"
                return@launch
            }
            pushUndoSnapshot("Add ${installedApp.label}")
            val next = current + HomeShortcut(
                id = UUID.randomUUID().toString(),
                appId = installedApp.id,
                packageName = installedApp.packageName,
                label = installedApp.label,
                pageIndex = currentHomePage.value,
                slotOrder = current.size,
                isDockItem = isDock
            )
            prefsRepo.saveHomeShortcuts(next)
            statusMessage.value = "${installedApp.label} added to Home"
        }
    }

    fun batchPinToHome(apps: List<InstalledApp>) {
        if (apps.isEmpty()) return
        viewModelScope.launch {
            pushUndoSnapshot("Batch add ${apps.size} apps")
            val current = uiState.value.persisted.homeShortcuts.toMutableList()
            val page = currentHomePage.value
            for (app in apps) {
                if (current.none { it.appId == app.id && it.pageIndex == page }) {
                    current += HomeShortcut(
                        id = UUID.randomUUID().toString(),
                        appId = app.id,
                        packageName = app.packageName,
                        label = app.label,
                        pageIndex = page,
                        slotOrder = current.size
                    )
                }
            }
            prefsRepo.saveHomeShortcuts(current)
            statusMessage.value = "Added ${apps.size} apps to Home"
        }
    }

    fun removeHomeShortcut(shortcutId: String) {
        viewModelScope.launch {
            val existing = uiState.value.persisted.homeShortcuts.firstOrNull { it.id == shortcutId } ?: return@launch
            if (existing.locked) {
                statusMessage.value = "Shortcut is locked"
                return@launch
            }
            pushUndoSnapshot("Remove ${existing.label}")
            val next = uiState.value.persisted.homeShortcuts.filterNot { it.id == shortcutId }
            prefsRepo.saveHomeShortcuts(next)
        }
    }

    fun moveHomeShortcut(shortcutId: String, delta: Int) {
        viewModelScope.launch {
            val page = currentHomePage.value
            val all = uiState.value.persisted.homeShortcuts
            val targetItem = all.firstOrNull { it.id == shortcutId } ?: return@launch
            val groupItems = all
                .filter { it.pageIndex == page && it.isDockItem == targetItem.isDockItem }
                .sortedBy { it.slotOrder }
                .toMutableList()
            val idx = groupItems.indexOfFirst { it.id == shortcutId }
            val target = (idx + delta).coerceIn(0, (groupItems.size - 1).coerceAtLeast(0))
            if (idx >= 0 && idx != target) {
                pushUndoSnapshot("Move ${targetItem.label}")
                val moved = groupItems.removeAt(idx)
                groupItems.add(target, moved)
                val reindexed = groupItems.mapIndexed { i, item -> item.copy(slotOrder = i) }
                val others = all.filterNot { it.pageIndex == page && it.isDockItem == targetItem.isDockItem }
                prefsRepo.saveHomeShortcuts(others + reindexed)
            }
        }
    }

    // --- Folders ---

    fun createFolder(
        name: String,
        appIds: List<String>,
        emoji: String = "📁",
        colorHex: Long = 0xFF1E293B,
        isDockFolder: Boolean = false
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            pushUndoSnapshot("Create folder $name")
            val current = uiState.value.persisted.homeFolders
            val folder = HomeFolder(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                iconEmoji = emoji.ifBlank { "📁" },
                colorHex = colorHex,
                pageIndex = currentHomePage.value,
                slotOrder = current.size,
                isDockFolder = isDockFolder,
                appIds = appIds.distinct()
            )
            prefsRepo.saveHomeFolders(current + folder)
            statusMessage.value = "Folder '${folder.name}' created"
        }
    }

    fun openFolder(folderId: String?) {
        activeFolderId.value = folderId
    }

    fun addAppToFolder(folderId: String, appId: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.homeFolders.map { folder ->
                if (folder.id == folderId) {
                    folder.copy(appIds = (folder.appIds + appId).distinct())
                } else folder
            }
            prefsRepo.saveHomeFolders(next)
        }
    }

    fun removeAppFromFolder(folderId: String, appId: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.homeFolders.map { folder ->
                if (folder.id == folderId) {
                    folder.copy(appIds = folder.appIds.filterNot { it == appId })
                } else folder
            }
            prefsRepo.saveHomeFolders(next)
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            val next = uiState.value.persisted.homeFolders.map { folder ->
                if (folder.id == folderId) folder.copy(name = newName.trim()) else folder
            }
            prefsRepo.saveHomeFolders(next)
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            pushUndoSnapshot("Delete folder")
            if (activeFolderId.value == folderId) activeFolderId.value = null
            val next = uiState.value.persisted.homeFolders.filterNot { it.id == folderId }
            prefsRepo.saveHomeFolders(next)
        }
    }

    // --- Tiles ---

    fun addTileForApp(app: InstalledApp, size: TileSize = TileSize.MEDIUM, colorHex: Long = 0xFF1D4ED8) {
        viewModelScope.launch {
            val current = uiState.value.persisted.homeTiles
            val tile = HomeTile(
                id = UUID.randomUUID().toString(),
                title = app.label,
                appId = app.id,
                packageName = app.packageName,
                size = size,
                colorHex = colorHex,
                order = current.size
            )
            prefsRepo.saveHomeTiles(current + tile)
        }
    }

    fun cycleTileSize(tileId: String) {
        viewModelScope.launch {
            val sizes = TileSize.entries
            val next = uiState.value.persisted.homeTiles.map { tile ->
                if (tile.id == tileId) {
                    val nextSize = sizes[(sizes.indexOf(tile.size) + 1) % sizes.size]
                    tile.copy(size = nextSize)
                } else tile
            }
            prefsRepo.saveHomeTiles(next)
        }
    }

    fun removeTile(tileId: String) {
        viewModelScope.launch {
            prefsRepo.saveHomeTiles(uiState.value.persisted.homeTiles.filterNot { it.id == tileId })
        }
    }

    // --- Tasks & Countdowns ---

    fun addTodoTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val current = uiState.value.persisted.todoTasks
            prefsRepo.saveTodoTasks(
                current + TodoTask(
                    id = UUID.randomUUID().toString(),
                    title = title.trim(),
                    createdAtMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleTodoTask(taskId: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.todoTasks.map {
                if (it.id == taskId) it.copy(completed = !it.completed) else it
            }
            prefsRepo.saveTodoTasks(next)
        }
    }

    fun removeTodoTask(taskId: String) {
        viewModelScope.launch {
            prefsRepo.saveTodoTasks(uiState.value.persisted.todoTasks.filterNot { it.id == taskId })
        }
    }

    fun addCountdown(title: String, daysFromNow: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val target = System.currentTimeMillis() + daysFromNow.coerceAtLeast(0) * 86_400_000L
            val next = uiState.value.persisted.countdowns + EventCountdown(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                targetEpochMs = target
            )
            prefsRepo.saveCountdowns(next)
        }
    }

    fun removeCountdown(id: String) {
        viewModelScope.launch {
            prefsRepo.saveCountdowns(uiState.value.persisted.countdowns.filterNot { it.id == id })
        }
    }

    // --- Profiles ---

    fun switchProfile(profileId: String) {
        val profile = uiState.value.persisted.profiles.firstOrNull { it.id == profileId } ?: return
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                s.copy(
                    activeProfileId = profile.id,
                    homeLayoutMode = profile.layoutMode,
                    theme = s.theme.copy(preset = profile.themePreset)
                )
            }
            statusMessage.value = "Switched profile: ${profile.name}"
        }
    }

    fun createProfile(name: String, presetType: ProfilePresetType, mode: HomeLayoutMode, theme: ThemePreset) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val profile = LauncherProfile(
                id = "profile_${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                presetType = presetType,
                layoutMode = mode,
                themePreset = theme
            )
            prefsRepo.saveProfiles(uiState.value.persisted.profiles + profile)
            switchProfile(profile.id)
        }
    }

    // --- Stickers & Pages ---

    fun addSticker(text: String, emoji: String, bgColor: Long, textColor: Long) {
        viewModelScope.launch {
            val current = uiState.value.persisted.customStickers
            val next = current + CustomSticker(
                id = UUID.randomUUID().toString(),
                text = text.trim(),
                emoji = emoji.ifBlank { "✦" },
                backgroundColorHex = bgColor,
                textColorHex = textColor,
                pageIndex = currentHomePage.value
            )
            prefsRepo.saveCustomStickers(next)
        }
    }

    fun removeSticker(stickerId: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.customStickers.filterNot { it.id == stickerId }
            prefsRepo.saveCustomStickers(next)
        }
    }

    fun addHomePage() {
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                s.copy(homePageCount = (s.homePageCount + 1).coerceAtMost(8))
            }
        }
    }

    fun removeCurrentHomePage() {
        viewModelScope.launch {
            val s = uiState.value.persisted.settings
            if (s.homePageCount <= 1) return@launch
            val removeIdx = currentHomePage.value
            val remainingShortcuts = uiState.value.persisted.homeShortcuts
                .filterNot { it.pageIndex == removeIdx }
                .map { if (it.pageIndex > removeIdx) it.copy(pageIndex = it.pageIndex - 1) else it }
            val remainingFolders = uiState.value.persisted.homeFolders
                .filterNot { it.pageIndex == removeIdx }
                .map { if (it.pageIndex > removeIdx) it.copy(pageIndex = it.pageIndex - 1) else it }
            val remainingStickers = uiState.value.persisted.customStickers
                .filterNot { it.pageIndex == removeIdx }
                .map { if (it.pageIndex > removeIdx) it.copy(pageIndex = it.pageIndex - 1) else it }
            prefsRepo.saveHomeShortcuts(remainingShortcuts)
            prefsRepo.saveHomeFolders(remainingFolders)
            prefsRepo.saveCustomStickers(remainingStickers)
            prefsRepo.updateSettings {
                it.copy(
                    homePageCount = (it.homePageCount - 1).coerceAtLeast(1),
                    defaultHomePage = it.defaultHomePage.coerceAtMost((it.homePageCount - 2).coerceAtLeast(0))
                )
            }
            currentHomePage.value = (removeIdx - 1).coerceAtLeast(0)
        }
    }

    // --- Layout Audit ---

    fun runLayoutAudit() {
        val state = uiState.value
        layoutAuditReport.value = LayoutInspector.audit(
            shortcuts = state.persisted.homeShortcuts,
            folders = state.persisted.homeFolders,
            installedApps = state.installedApps,
            hiddenPackages = state.persisted.hiddenPackages
        )
    }

    fun repairLayoutIssues() {
        val state = uiState.value
        viewModelScope.launch {
            pushUndoSnapshot("Repair layout issues")
            val (cleanedShortcuts, cleanedFolders) = LayoutInspector.clean(
                shortcuts = state.persisted.homeShortcuts,
                folders = state.persisted.homeFolders,
                installedApps = state.installedApps,
                hiddenPackages = state.persisted.hiddenPackages
            )
            prefsRepo.saveHomeShortcuts(cleanedShortcuts)
            prefsRepo.saveHomeFolders(cleanedFolders)
            layoutAuditReport.value = null
            statusMessage.value = "Layout cleaned"
        }
    }

    fun dismissLayoutAudit() {
        layoutAuditReport.value = null
    }

    // --- Categories & Custom App Labels ---

    fun setCustomAppLabel(packageName: String, newLabel: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.appCustomLabels.toMutableMap()
            if (newLabel.isBlank()) {
                next.remove(packageName)
            } else {
                next[packageName] = newLabel.trim()
            }
            prefsRepo.saveCustomLabels(next)
        }
    }

    fun moveAppToCategory(packageName: String, categoryId: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.manualCategoryOverrides.toMutableMap()
            next[packageName] = categoryId
            prefsRepo.saveManualOverrides(next)
        }
    }

    fun toggleExcludeFromAutoCategorize(packageName: String) {
        viewModelScope.launch {
            val current = uiState.value.persisted.excludedFromAutoCategorize
            val next = if (packageName in current) current - packageName else current + packageName
            prefsRepo.saveExcludedFromAuto(next)
        }
    }

    fun toggleCategoryVisibility(categoryId: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.categoryConfigs.map { cfg ->
                if (cfg.id == categoryId) cfg.copy(isVisible = !cfg.isVisible) else cfg
            }
            prefsRepo.saveCategoryConfigs(next)
        }
    }

    fun addCustomCategory(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val current = uiState.value.persisted.categoryConfigs
            val next = current + CategoryConfig(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                builtInCategory = null,
                customName = name.trim(),
                order = current.size,
                isVisible = true
            )
            prefsRepo.saveCategoryConfigs(next)
        }
    }

    fun resetAutoCategorization() {
        viewModelScope.launch {
            prefsRepo.saveManualOverrides(emptyMap())
            prefsRepo.saveExcludedFromAuto(emptySet())
            statusMessage.value = "Apps re-categorized automatically"
        }
    }

    fun clearUsageHistory() {
        viewModelScope.launch {
            prefsRepo.clearUsageHistory()
            statusMessage.value = "Usage history cleared"
        }
    }

    // --- Hidden Apps & PIN ---

    fun hideApp(packageName: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.hiddenPackages + packageName
            prefsRepo.saveHiddenPackages(next)
            recomputeSearch(searchQuery.value)
        }
    }

    fun batchHideApps(packages: Set<String>) {
        if (packages.isEmpty()) return
        viewModelScope.launch {
            val next = uiState.value.persisted.hiddenPackages + packages
            prefsRepo.saveHiddenPackages(next)
            recomputeSearch(searchQuery.value)
        }
    }

    fun unhideApp(packageName: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.hiddenPackages - packageName
            prefsRepo.saveHiddenPackages(next)
            recomputeSearch(searchQuery.value)
        }
    }

    fun createOrUpdatePin(pin: String) {
        viewModelScope.launch {
            val cfg = PinSecurity.createPinConfig(pin)
            prefsRepo.savePinConfig(cfg)
            pinError.value = null
            hiddenVaultUnlocked.value = true
            settingsUnlocked.value = true
        }
    }

    fun verifyPinAndUnlock(pinAttempt: String, forSettings: Boolean = false) {
        viewModelScope.launch {
            val current = uiState.value.persisted.pinConfig
            val (result, updated) = PinSecurity.verify(pinAttempt, current, System.currentTimeMillis())
            prefsRepo.savePinConfig(updated)
            when (result) {
                PinSecurity.VerifyResult.Success -> {
                    pinError.value = null
                    if (forSettings) settingsUnlocked.value = true
                    else hiddenVaultUnlocked.value = true
                }
                is PinSecurity.VerifyResult.InvalidPin -> {
                    pinError.value = "Incorrect PIN (${result.remainingAttempts} attempts left)"
                }
                is PinSecurity.VerifyResult.LockedOut -> {
                    pinError.value = "Locked for ${result.remainingSeconds}s"
                }
                PinSecurity.VerifyResult.NotConfigured -> {
                    if (forSettings) settingsUnlocked.value = true
                    else hiddenVaultUnlocked.value = true
                }
            }
        }
    }

    fun lockHiddenVault() {
        hiddenVaultUnlocked.value = false
    }

    fun resetPinAndUnhideAll() {
        viewModelScope.launch {
            prefsRepo.savePinConfig(PinConfig())
            prefsRepo.saveHiddenPackages(emptySet())
            prefsRepo.updateSettings { it.copy(lockSettingsWithPin = false) }
            hiddenVaultUnlocked.value = false
            settingsUnlocked.value = false
            pinError.value = null
            statusMessage.value = "PIN cleared and hidden apps restored"
        }
    }

    // --- Search ---

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
        recomputeSearch(query)
    }

    fun commitSearchHistory(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || !uiState.value.persisted.settings.searchHistoryEnabled) return
        viewModelScope.launch {
            val next = (listOf(trimmed) + uiState.value.persisted.searchHistory)
                .distinct()
                .take(15)
            prefsRepo.saveSearchHistory(next)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { prefsRepo.saveSearchHistory(emptyList()) }
    }

    private fun recomputeSearch(query: String) {
        viewModelScope.launch {
            val persisted = uiState.value.persisted
            val contacts = if (persisted.settings.searchContactsEnabled && contactsRepo.hasPermission() && query.isNotBlank()) {
                contactsRepo.searchContacts(query)
            } else {
                emptyList()
            }
            searchOutput.value = SearchEngine.search(
                query = query,
                installedApps = uiState.value.installedApps,
                hiddenPackages = persisted.hiddenPackages,
                contacts = contacts,
                webEngine = persisted.settings.webSearchEngine,
                folders = persisted.homeFolders,
                appAliases = persisted.appCustomLabels,
                enableUnitConversion = persisted.settings.searchUnitConversionEnabled
            )
        }
    }

    fun dialContact(phone: String) = contactsRepo.openDialer(phone)
    fun openAddContact(prefill: String = "") = contactsRepo.openAddContact(prefill)

    fun executeQuickAction(actionType: QuickActionType) {
        when (actionType) {
            QuickActionType.ADD_CONTACT -> openAddContact(searchQuery.value)
            QuickActionType.OPEN_SYSTEM_SETTINGS -> {
                app.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            QuickActionType.OPEN_WIFI_SETTINGS -> {
                app.startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            QuickActionType.OPEN_LAUNCHER_SETTINGS -> navigateTo(LauncherDestination.PREFERENCES)
            QuickActionType.OPEN_WIDGETS_PANEL -> navigateTo(LauncherDestination.WIDGETS)
            QuickActionType.OPEN_NEWS_READER -> navigateTo(LauncherDestination.NEWS)
        }
    }

    // --- Widgets & Widget Stacks ---

    fun cycleWidgetStack(stackId: String, delta: Int) {
        viewModelScope.launch {
            val next = uiState.value.persisted.widgetStacks.map { stack ->
                if (stack.id == stackId && stack.items.isNotEmpty()) {
                    val size = stack.items.size
                    val nextIdx = ((stack.activeIndex + delta) % size + size) % size
                    stack.copy(activeIndex = nextIdx)
                } else stack
            }
            prefsRepo.saveWidgetStacks(next)
        }
    }

    fun addBuiltInWidgetToStack(stackId: String, type: BuiltInWidgetType) {
        viewModelScope.launch {
            val item = WidgetStackItem(
                id = UUID.randomUUID().toString(),
                builtInType = type,
                providerLabel = type.name
            )
            val next = uiState.value.persisted.widgetStacks.map { stack ->
                if (stack.id == stackId) stack.copy(items = stack.items + item, activeIndex = stack.items.size)
                else stack
            }
            prefsRepo.saveWidgetStacks(next)
            statusMessage.value = "Widget added to stack"
        }
    }

    fun addSystemWidgetToStack(stackId: String, appWidgetId: Int, label: String) {
        viewModelScope.launch {
            val item = WidgetStackItem(
                id = UUID.randomUUID().toString(),
                appWidgetId = appWidgetId,
                providerLabel = label
            )
            val next = uiState.value.persisted.widgetStacks.map { stack ->
                if (stack.id == stackId) stack.copy(items = stack.items + item, activeIndex = stack.items.size)
                else stack
            }
            prefsRepo.saveWidgetStacks(next)
            statusMessage.value = "$label added to stack"
        }
    }

    fun removeWidgetFromStack(stackId: String, itemId: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.widgetStacks.map { stack ->
                if (stack.id == stackId) {
                    val removed = stack.items.firstOrNull { it.id == itemId }
                    removed?.appWidgetId?.let { widgetsRepo.deleteWidgetId(it) }
                    val remaining = stack.items.filterNot { it.id == itemId }
                    stack.copy(
                        items = remaining,
                        activeIndex = stack.activeIndex.coerceIn(0, (remaining.size - 1).coerceAtLeast(0))
                    )
                } else stack
            }
            prefsRepo.saveWidgetStacks(next)
        }
    }

    // --- News / RSS ---

    fun refreshNews() {
        viewModelScope.launch {
            newsState.value = newsState.value.copy(isLoading = true)
            val persisted = uiState.value.persisted
            val outcome = newsRepo.fetchFeeds(
                sources = persisted.rssSources,
                offlineOnlyMode = persisted.settings.offlineOnlyMode
            )
            newsState.value = NewsUiState(
                isLoading = false,
                articles = outcome.articles,
                errors = outcome.errors,
                isOffline = outcome.isOffline
            )
        }
    }

    fun addRssSource(title: String, url: String): Boolean {
        if (!RssParser.isValidFeedUrl(url)) {
            statusMessage.value = "Invalid RSS URL (must start with http:// or https://)"
            return false
        }
        viewModelScope.launch {
            val current = uiState.value.persisted.rssSources
            val next = current + RssSource(
                id = UUID.randomUUID().toString(),
                title = title.trim().ifEmpty { url.trim() },
                url = url.trim(),
                enabled = true,
                order = current.size
            )
            prefsRepo.saveRssSources(next)
            refreshNews()
        }
        return true
    }

    fun toggleRssSource(id: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.rssSources.map {
                if (it.id == id) it.copy(enabled = !it.enabled) else it
            }
            prefsRepo.saveRssSources(next)
            refreshNews()
        }
    }

    fun removeRssSource(id: String) {
        viewModelScope.launch {
            val next = uiState.value.persisted.rssSources.filterNot { it.id == id }
            prefsRepo.saveRssSources(next)
            refreshNews()
        }
    }

    // --- Theme & Wallpaper ---

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch { prefsRepo.updateSettings(transform) }
    }

    fun updateTheme(transform: (ThemeSettings) -> ThemeSettings) {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(theme = transform(it.theme)) }
            appsRepo.clearIconCache()
        }
    }

    fun selectThemePreset(preset: ThemePreset) {
        updateTheme { it.copy(preset = preset) }
    }

    fun refreshWallpaperColors() {
        viewModelScope.launch {
            val colors = wallpaperRepo.extractCurrentColors()
            if (colors.primaryArgb != null) {
                updateTheme {
                    it.copy(
                        extractedPrimaryArgb = colors.primaryArgb,
                        extractedAccentArgb = colors.accentArgb
                    )
                }
            }
            refreshSystemStatus()
        }
    }

    fun backupWallpaper() {
        viewModelScope.launch {
            val res = wallpaperRepo.backupCurrentWallpaper()
            refreshSystemStatus()
            statusMessage.value = if (res.isSuccess) {
                "Current wallpaper backed up"
            } else {
                res.exceptionOrNull()?.message ?: "Could not back up wallpaper"
            }
        }
    }

    fun restoreWallpaper() {
        viewModelScope.launch {
            val res = wallpaperRepo.restoreBackupWallpaper()
            res.onSuccess { colors ->
                updateTheme {
                    it.copy(extractedPrimaryArgb = colors.primaryArgb, extractedAccentArgb = colors.accentArgb)
                }
            }
            statusMessage.value = if (res.isSuccess) {
                "Previous wallpaper restored"
            } else {
                res.exceptionOrNull()?.message ?: "No backup found"
            }
        }
    }

    fun applyBuiltInWallpaper(style: BuiltInWallpaperStyle) {
        viewModelScope.launch {
            val res = wallpaperRepo.applyBuiltInWallpaper(style)
            res.onSuccess { colors ->
                updateTheme {
                    it.copy(extractedPrimaryArgb = colors.primaryArgb, extractedAccentArgb = colors.accentArgb)
                }
            }
            statusMessage.value = if (res.isSuccess) "Wallpaper applied" else "Failed to set wallpaper"
        }
    }

    fun applyWallpaperUri(uri: Uri) {
        viewModelScope.launch {
            val res = wallpaperRepo.applyWallpaperFromUri(uri)
            res.onSuccess { colors ->
                updateTheme {
                    it.copy(extractedPrimaryArgb = colors.primaryArgb, extractedAccentArgb = colors.accentArgb)
                }
            }
            statusMessage.value = res.fold(
                onSuccess = { "Wallpaper updated" },
                onFailure = { it.message ?: "Failed to apply wallpaper" }
            )
        }
    }

    // --- Gestures & Hotkeys ---

    fun updateGesture(trigger: GestureTrigger, action: GestureAction) {
        viewModelScope.launch {
            val next = GestureEngine.updateGesture(uiState.value.persisted.gestures, trigger, action)
            prefsRepo.saveGestures(next)
        }
    }

    fun triggerGesture(trigger: GestureTrigger) {
        val action = uiState.value.persisted.gestures.firstOrNull { it.trigger == trigger }?.action
            ?: GestureAction.NONE
        executeGestureAction(action)
    }

    fun handleHotkey(keyCode: Int): Boolean {
        val match = uiState.value.persisted.hotkeys.firstOrNull { it.keyCode == keyCode } ?: return false
        executeGestureAction(match.action)
        return true
    }

    fun bindHotkey(keyCodeLabel: String, keyCode: Int, action: GestureAction) {
        viewModelScope.launch {
            val res = GestureEngine.upsertHotkey(
                current = uiState.value.persisted.hotkeys,
                binding = HotkeyBinding(keyCodeLabel, keyCode, action),
                overwriteConflict = true
            )
            res.onSuccess { prefsRepo.saveHotkeys(it) }
        }
    }

    fun executeGestureAction(action: GestureAction) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_APP_DRAWER -> navigateTo(LauncherDestination.APP_DRAWER)
            GestureAction.OPEN_SEARCH -> navigateTo(LauncherDestination.SEARCH)
            GestureAction.OPEN_NEWS -> navigateTo(LauncherDestination.NEWS)
            GestureAction.OPEN_WIDGETS -> navigateTo(LauncherDestination.WIDGETS)
            GestureAction.OPEN_SETTINGS -> navigateTo(LauncherDestination.PREFERENCES)
            GestureAction.TOGGLE_DOCK -> updateSettings { it.copy(dock = it.dock.copy(enabled = !it.dock.enabled)) }
            GestureAction.CYCLE_PROFILE -> {
                val profiles = uiState.value.persisted.profiles
                if (profiles.isNotEmpty()) {
                    val idx = profiles.indexOfFirst { it.id == uiState.value.persisted.settings.activeProfileId }
                    val next = profiles[(idx + 1) % profiles.size]
                    switchProfile(next.id)
                }
            }
            GestureAction.EXPAND_NOTIFICATIONS -> {
                val svc = VelaAccessibilityService.current()
                if (svc != null) {
                    svc.openNotificationsShade()
                } else {
                    statusMessage.value = "Enable Vela Accessibility Service in Preferences to expand notifications"
                }
            }
            GestureAction.LOCK_SCREEN -> {
                val svc = VelaAccessibilityService.current()
                if (svc != null && VelaAccessibilityService.isLockScreenSupported()) {
                    svc.lockScreen()
                } else {
                    statusMessage.value = "Enable Vela Accessibility Service (Android 9+) to lock screen"
                }
            }
        }
    }

    // --- Backup & Share ---

    suspend fun generateBackupJson(): String {
        val payload = prefsRepo.buildBackupPayload(BuildConfig.VERSION_NAME)
        return BackupManager.exportToJson(payload)
    }

    fun stageBackupRestore(rawJson: String) {
        val installedPkgs = uiState.value.installedApps.map { it.packageName }.toSet()
        val res = BackupManager.parseAndValidate(rawJson, installedPkgs)
        res.onSuccess { preview ->
            pendingBackupPreview.value = preview
        }.onFailure { err ->
            statusMessage.value = err.message ?: "Invalid backup file"
        }
    }

    fun confirmBackupRestore() {
        val preview = pendingBackupPreview.value ?: return
        viewModelScope.launch {
            prefsRepo.restoreFromBackup(preview.payload)
            pendingBackupPreview.value = null
            statusMessage.value = "Backup restored (${preview.validShortcutCount} shortcuts, ${preview.folderCount} folders)"
        }
    }

    fun dismissBackupPreview() {
        pendingBackupPreview.value = null
    }

    fun buildShareLayoutIntent(includeLabels: Boolean): Intent? {
        val state = uiState.value
        val palette = ThemeEngine.resolvePalette(state.persisted.settings.theme)
        return ShareLayoutHelper.shareHomeLayout(
            context = app,
            settings = state.persisted.settings,
            palette = palette,
            shortcuts = state.persisted.homeShortcuts,
            includeAppLabels = includeLabels
        ).onFailure {
            statusMessage.value = "Could not create share card"
        }.getOrNull()
    }

    fun showStatus(msg: String) {
        statusMessage.value = msg
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    fun resetAllPreferences() {
        viewModelScope.launch {
            prefsRepo.resetAll()
            undoManager.clear()
            canUndoLayout.value = false
            refreshInstalledApps()
            statusMessage.value = "Preferences reset to defaults"
        }
    }

    fun getWidgetsRepository() = widgetsRepo

    private fun readPermissionSnapshot(): PermissionSnapshot {
        val bm = app.getSystemService(BatteryManager::class.java)
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: 100
        val charging = bm?.isCharging == true

        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val freeGb = stat?.let { (it.availableBytes / (1024L * 1024L * 1024L)).toInt() } ?: 0
        val totalGb = stat?.let { (it.totalBytes / (1024L * 1024L * 1024L)).toInt() } ?: 0

        val am = app.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        runCatching { am?.getMemoryInfo(memInfo) }

        return PermissionSnapshot(
            contacts = contactsRepo.hasPermission(),
            notifications = VelaNotificationListenerService.isPermissionGranted(app),
            accessibility = VelaAccessibilityService.isServiceEnabled(app),
            defaultLauncher = DefaultLauncherHelper.isDefaultLauncher(app),
            wallpaperBackup = wallpaperRepo.hasBackup(),
            diagnostics = DeviceDiagnostics(
                batteryPercent = pct,
                isCharging = charging,
                storageFreeGb = freeGb,
                storageTotalGb = totalGb,
                ramAvailableMb = memInfo.availMem / (1024L * 1024L),
                ramTotalMb = memInfo.totalMem / (1024L * 1024L)
            )
        )
    }

    private data class PermissionSnapshot(
        val contacts: Boolean,
        val notifications: Boolean,
        val accessibility: Boolean,
        val defaultLauncher: Boolean,
        val wallpaperBackup: Boolean,
        val diagnostics: DeviceDiagnostics
    )
}
