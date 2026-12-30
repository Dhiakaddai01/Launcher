package com.vela.launcher

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.vela.launcher.data.SystemWidgetProviderItem
import com.vela.launcher.system.DefaultLauncherHelper
import com.vela.launcher.system.VelaAccessibilityService
import com.vela.launcher.system.VelaNotificationListenerService
import com.vela.launcher.ui.LauncherDestination
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.LauncherViewModel
import com.vela.launcher.ui.components.PinDialog
import com.vela.launcher.ui.drawer.AppPageScreen
import com.vela.launcher.ui.home.HomeScreen
import com.vela.launcher.ui.i18n.LocalVelaStrings
import com.vela.launcher.ui.i18n.layoutDirectionFor
import com.vela.launcher.ui.i18n.stringsFor
import com.vela.launcher.ui.news.NewsScreen
import com.vela.launcher.ui.onboarding.OnboardingScreen
import com.vela.launcher.ui.search.SearchScreen
import com.vela.launcher.ui.settings.PreferencesScreen
import com.vela.launcher.ui.theme.VelaTheme
import com.vela.launcher.ui.widgets.WidgetsPanel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private var pendingWidgetBindStackId: String? = null
    private var pendingWidgetProviderLabel: String? = null
    private var pendingWidgetId: Int = -1

    private val defaultLauncherLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatus()
    }

    private val contactsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSystemStatus()
        viewModel.updateSearchQuery(viewModel.uiState.value.searchQuery)
    }

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.updateSearchQuery(spoken)
            }
        }
    }

    private val wallpaperPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.applyWallpaperUri(uri)
        }
    }

    private val exportBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            lifecycleScope.launch {
                val json = viewModel.generateBackupJson()
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val raw = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            if (raw != null) {
                viewModel.stageBackupRestore(raw)
            }
        }
    }

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val stackId = pendingWidgetBindStackId
        val widgetId = pendingWidgetId
        val label = pendingWidgetProviderLabel.orEmpty()
        if (result.resultCode == RESULT_OK && stackId != null && widgetId != -1) {
            viewModel.addSystemWidgetToStack(stackId, widgetId, label)
        } else if (widgetId != -1) {
            viewModel.getWidgetsRepository().deleteWidgetId(widgetId)
        }
        pendingWidgetBindStackId = null
        pendingWidgetProviderLabel = null
        pendingWidgetId = -1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val current = viewModel.uiState.value
                    when {
                        current.activeFolder != null -> viewModel.openFolder(null)
                        current.destination != LauncherDestination.HOME -> viewModel.navigateTo(LauncherDestination.HOME)
                        current.isEditingHome -> viewModel.toggleEditHome(false)
                        current.currentHomePage != current.persisted.settings.defaultHomePage -> {
                            viewModel.setCurrentHomePage(current.persisted.settings.defaultHomePage)
                        }
                    }
                }
            }
        )

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(state.persisted.settings.immersiveMode) {
                applyImmersiveMode(state.persisted.settings.immersiveMode)
            }

            LauncherAppRoot(
                state = state,
                viewModel = viewModel,
                onRequestDefaultLauncher = {
                    runCatching {
                        defaultLauncherLauncher.launch(DefaultLauncherHelper.createSetDefaultLauncherIntent(this))
                    }
                },
                onRequestContactsPermission = {
                    contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                },
                onStartVoiceSearch = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    }
                    runCatching { voiceSearchLauncher.launch(intent) }.onFailure {
                        viewModel.showStatus("Voice search is unavailable on this device")
                    }
                },
                onPickWallpaper = { wallpaperPickerLauncher.launch("image/*") },
                onExportBackup = { exportBackupLauncher.launch("vela-launcher-backup.json") },
                onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                onAddSystemWidget = { stackId, provider -> handleAddSystemWidget(stackId, provider) },
                onOpenUrl = { url -> openExternalUrl(url) },
                onShareLayout = { includeLabels ->
                    viewModel.buildShareLayoutIntent(includeLabels)?.let { intent ->
                        startActivity(Intent.createChooser(intent, "Share Home Setup"))
                    }
                },
                onOpenNotificationSettings = { VelaNotificationListenerService.openNotificationListenerSettings(this) },
                onOpenAccessibilitySettings = { VelaAccessibilityService.openAccessibilitySettings(this) }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemStatus()
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (viewModel.handleHotkey(keyCode)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun handleAddSystemWidget(stackId: String, provider: SystemWidgetProviderItem) {
        val widgetsRepo = viewModel.getWidgetsRepository()
        val id = widgetsRepo.allocateWidgetId()
        if (widgetsRepo.bindIfAllowed(id, provider.info)) {
            viewModel.addSystemWidgetToStack(stackId, id, provider.label)
        } else {
            pendingWidgetBindStackId = stackId
            pendingWidgetProviderLabel = provider.label
            pendingWidgetId = id
            val intent = widgetsRepo.createBindConsentIntent(id, provider.info)
            bindWidgetLauncher.launch(intent)
        }
    }

    private fun openExternalUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }
    }

    private fun applyImmersiveMode(enabled: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
private fun LauncherAppRoot(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    onRequestDefaultLauncher: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onStartVoiceSearch: () -> Unit,
    onPickWallpaper: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onAddSystemWidget: (String, SystemWidgetProviderItem) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShareLayout: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val strings = stringsFor(state.persisted.settings.preferredLanguageTag)
    val layoutDir = layoutDirectionFor(strings)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    CompositionLocalProvider(
        LocalVelaStrings provides strings,
        LocalLayoutDirection provides layoutDir
    ) {
        VelaTheme(themeSettings = state.persisted.settings.theme) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (!state.persisted.settings.onboardingCompleted) {
                        OnboardingScreen(
                            state = state,
                            onSelectTheme = { viewModel.selectThemePreset(it) },
                            onToggleWallpaperAdapt = { v -> viewModel.updateTheme { it.copy(adaptToWallpaper = v) } },
                            onRequestDefaultLauncher = onRequestDefaultLauncher,
                            onFinish = { viewModel.completeOnboarding() }
                        )
                    } else {
                        when (state.destination) {
                            LauncherDestination.HOME -> HomeScreen(
                                state = state,
                                widgetsRepository = viewModel.getWidgetsRepository(),
                                loadIcon = { app, pack -> viewModel.loadAppIcon(app, pack) },
                                onLaunchApp = { viewModel.launchApp(it) },
                                onNavigate = { viewModel.navigateTo(it) },
                                onGesture = { viewModel.triggerGesture(it) },
                                onSelectPage = { viewModel.setCurrentHomePage(it) },
                                onToggleEdit = { viewModel.toggleEditHome(it) },
                                onUndoLayout = { viewModel.undoLastLayoutChange() },
                                onAuditLayout = { viewModel.runLayoutAudit() },
                                onRepairLayout = { viewModel.repairLayoutIssues() },
                                onDismissAudit = { viewModel.dismissLayoutAudit() },
                                onPinApp = { app, isDock -> viewModel.pinAppToHome(app, isDock) },
                                onRemoveShortcut = { viewModel.removeHomeShortcut(it) },
                                onMoveShortcut = { id, delta -> viewModel.moveHomeShortcut(id, delta) },
                                onCreateFolder = { name, ids, emoji -> viewModel.createFolder(name, ids, emoji) },
                                onOpenFolder = { viewModel.openFolder(it) },
                                onAddAppToFolder = { fId, appId -> viewModel.addAppToFolder(fId, appId) },
                                onRemoveAppFromFolder = { fId, appId -> viewModel.removeAppFromFolder(fId, appId) },
                                onRenameFolder = { fId, newName -> viewModel.renameFolder(fId, newName) },
                                onDeleteFolder = { viewModel.deleteFolder(it) },
                                onAddTile = { viewModel.addTileForApp(it) },
                                onCycleTileSize = { viewModel.cycleTileSize(it) },
                                onRemoveTile = { viewModel.removeTile(it) },
                                onAddTodo = { viewModel.addTodoTask(it) },
                                onToggleTodo = { viewModel.toggleTodoTask(it) },
                                onRemoveTodo = { viewModel.removeTodoTask(it) },
                                onAddCountdown = { title, days -> viewModel.addCountdown(title, days) },
                                onRemoveCountdown = { viewModel.removeCountdown(it) },
                                onSwitchHomeMode = { mode ->
                                    viewModel.updateSettings { it.copy(homeLayoutMode = mode) }
                                },
                                onAddSticker = { t, e, bg, fg -> viewModel.addSticker(t, e, bg, fg) },
                                onRemoveSticker = { viewModel.removeSticker(it) },
                                onAddPage = { viewModel.addHomePage() },
                                onRemovePage = { viewModel.removeCurrentHomePage() },
                                onToggleImmersive = {
                                    viewModel.updateSettings { it.copy(immersiveMode = !it.immersiveMode) }
                                },
                                onCycleWidgetStack = { id, delta -> viewModel.cycleWidgetStack(id, delta) },
                                onUpdateQuickNote = { note ->
                                    viewModel.updateSettings { it.copy(quickNoteText = note) }
                                },
                                onShareLayout = onShareLayout
                            )

                            LauncherDestination.APP_DRAWER -> AppPageScreen(
                                state = state,
                                loadIcon = { app, pack -> viewModel.loadAppIcon(app, pack) },
                                loadDeepShortcuts = { app -> viewModel.loadDeepShortcuts(app) },
                                onLaunchDeepShortcut = { ds -> viewModel.launchDeepShortcut(ds) },
                                onBack = { viewModel.navigateTo(LauncherDestination.HOME) },
                                onOpenSearch = { viewModel.navigateTo(LauncherDestination.SEARCH) },
                                onLaunchApp = { viewModel.launchApp(it) },
                                onPinToHome = { app, isDock -> viewModel.pinAppToHome(app, isDock) },
                                onBatchPinToHome = { apps -> viewModel.batchPinToHome(apps) },
                                onCreateFolderFromSelection = { name, ids -> viewModel.createFolder(name, ids) },
                                onOpenAppInfo = { viewModel.openAppInfo(it) },
                                onOpenInStore = { pkg -> viewModel.openInPlayStore(pkg) },
                                onRenameApp = { pkg, label -> viewModel.setCustomAppLabel(pkg, label) },
                                onUninstallApp = { viewModel.requestUninstall(it) },
                                onMoveAppCategory = { pkg, cat -> viewModel.moveAppToCategory(pkg, cat) },
                                onToggleExcludeFromAuto = { pkg -> viewModel.toggleExcludeFromAutoCategorize(pkg) },
                                onUpdateDrawerLayout = { layout ->
                                    viewModel.updateSettings { it.copy(drawerLayoutMode = layout) }
                                },
                                onUpdateSortMode = { sort ->
                                    viewModel.updateSettings { it.copy(appSortMode = sort) }
                                },
                                onHideApp = { viewModel.hideApp(it) },
                                onBatchHideApps = { pkgs -> viewModel.batchHideApps(pkgs) },
                                onUnhideApp = { viewModel.unhideApp(it) },
                                onVerifyPin = { viewModel.verifyPinAndUnlock(it) },
                                onCreatePin = { viewModel.createOrUpdatePin(it) },
                                onLockVault = { viewModel.lockHiddenVault() },
                                onResetPin = { viewModel.resetPinAndUnhideAll() }
                            )

                            LauncherDestination.SEARCH -> SearchScreen(
                                state = state,
                                loadIcon = { app, pack -> viewModel.loadAppIcon(app, pack) },
                                onBack = { viewModel.navigateTo(LauncherDestination.HOME) },
                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                onCommitHistory = { viewModel.commitSearchHistory(it) },
                                onClearHistory = { viewModel.clearSearchHistory() },
                                onLaunchApp = { viewModel.launchApp(it) },
                                onOpenFolder = { folder ->
                                    viewModel.navigateTo(LauncherDestination.HOME)
                                    viewModel.openFolder(folder.id)
                                },
                                onOpenSettings = { viewModel.navigateTo(LauncherDestination.PREFERENCES) },
                                onPinApp = { viewModel.pinAppToHome(it) },
                                onDialContact = { viewModel.dialContact(it) },
                                onQuickAction = { viewModel.executeQuickAction(it) },
                                onOpenWebSearch = onOpenUrl,
                                onRequestContactsPermission = onRequestContactsPermission,
                                onStartVoiceSearch = onStartVoiceSearch,
                                onCopiedNotice = { msg -> viewModel.showStatus(msg) }
                            )

                            LauncherDestination.NEWS -> NewsScreen(
                                state = state,
                                onBack = { viewModel.navigateTo(LauncherDestination.HOME) },
                                onRefresh = { viewModel.refreshNews() },
                                onOpenArticle = { onOpenUrl(it.link) },
                                onAddSource = { title, url -> viewModel.addRssSource(title, url) },
                                onToggleSource = { viewModel.toggleRssSource(it) },
                                onRemoveSource = { viewModel.removeRssSource(it) }
                            )

                            LauncherDestination.WIDGETS -> WidgetsPanel(
                                state = state,
                                widgetsRepository = viewModel.getWidgetsRepository(),
                                onBack = { viewModel.navigateTo(LauncherDestination.HOME) },
                                onCycleStack = { id, delta -> viewModel.cycleWidgetStack(id, delta) },
                                onUpdateQuickNote = { note ->
                                    viewModel.updateSettings { it.copy(quickNoteText = note) }
                                },
                                onAddBuiltInWidget = { stackId, type -> viewModel.addBuiltInWidgetToStack(stackId, type) },
                                onAddSystemWidget = onAddSystemWidget,
                                onRemoveStackItem = { stackId, itemId -> viewModel.removeWidgetFromStack(stackId, itemId) }
                            )

                            LauncherDestination.PREFERENCES -> {
                                val prefsLocked = state.persisted.settings.lockSettingsWithPin &&
                                    state.persisted.pinConfig.isSet &&
                                    !state.settingsUnlocked
                                if (prefsLocked) {
                                    PinDialog(
                                        isCreatingNewPin = false,
                                        errorMessage = state.pinError,
                                        onDismiss = { viewModel.navigateTo(LauncherDestination.HOME) },
                                        onSubmitPin = { pin -> viewModel.verifyPinAndUnlock(pin, forSettings = true) },
                                        onResetPin = { viewModel.resetPinAndUnhideAll() }
                                    )
                                } else {
                                    PreferencesScreen(
                                        state = state,
                                        onBack = { viewModel.navigateTo(LauncherDestination.HOME) },
                                        onNavigate = { viewModel.navigateTo(it) },
                                        onUpdateSettings = { viewModel.updateSettings(it) },
                                        onUpdateTheme = { viewModel.updateTheme(it) },
                                        onSwitchProfile = { viewModel.switchProfile(it) },
                                        onCreateProfile = { name, preset, mode, theme ->
                                            viewModel.createProfile(name, preset, mode, theme)
                                        },
                                        onToggleCategoryVisibility = { viewModel.toggleCategoryVisibility(it) },
                                        onAddCustomCategory = { viewModel.addCustomCategory(it) },
                                        onResetAutoCategorization = { viewModel.resetAutoCategorization() },
                                        onClearUsageHistory = { viewModel.clearUsageHistory() },
                                        onRunLayoutAudit = { viewModel.runLayoutAudit() },
                                        onRepairLayout = { viewModel.repairLayoutIssues() },
                                        onDismissAudit = { viewModel.dismissLayoutAudit() },
                                        onCreatePin = { viewModel.createOrUpdatePin(it) },
                                        onResetPin = { viewModel.resetPinAndUnhideAll() },
                                        onClearSearchHistory = { viewModel.clearSearchHistory() },
                                        onUpdateGesture = { t, a -> viewModel.updateGesture(t, a) },
                                        onTestGestureAction = { viewModel.executeGestureAction(it) },
                                        onBindHotkey = { l, k, a -> viewModel.bindHotkey(l, k, a) },
                                        onPickWallpaper = onPickWallpaper,
                                        onApplyBuiltInWallpaper = { viewModel.applyBuiltInWallpaper(it) },
                                        onBackupWallpaper = { viewModel.backupWallpaper() },
                                        onRestoreWallpaper = { viewModel.restoreWallpaper() },
                                        onRefreshWallpaperColors = { viewModel.refreshWallpaperColors() },
                                        onRequestContactsPermission = onRequestContactsPermission,
                                        onOpenNotificationSettings = onOpenNotificationSettings,
                                        onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                                        onRequestDefaultLauncher = onRequestDefaultLauncher,
                                        onExportBackup = onExportBackup,
                                        onImportBackup = onImportBackup,
                                        onConfirmRestore = { viewModel.confirmBackupRestore() },
                                        onDismissRestorePreview = { viewModel.dismissBackupPreview() },
                                        onResetAllPreferences = { viewModel.resetAllPreferences() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
