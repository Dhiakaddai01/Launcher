package com.vela.launcher.ui.home

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vela.launcher.data.WidgetsRepository
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.FolderSortMode
import com.vela.launcher.domain.model.FolderViewStyle
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HandednessBias
import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.HomeLayoutMode
import com.vela.launcher.domain.model.HomeTile
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.domain.model.TileSize
import com.vela.launcher.ui.LauncherDestination
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.components.AmbientRainOverlay
import com.vela.launcher.ui.components.AppIconTile
import com.vela.launcher.ui.components.LiquidGlassEdgeOverlay
import com.vela.launcher.ui.i18n.VelaLocal
import com.vela.launcher.ui.i18n.localizedHomeMode
import com.vela.launcher.ui.widgets.WidgetStackCard
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    widgetsRepository: WidgetsRepository,
    loadIcon: suspend (InstalledApp, String?) -> Drawable?,
    onLaunchApp: (InstalledApp) -> Unit,
    onNavigate: (LauncherDestination) -> Unit,
    onGesture: (GestureTrigger) -> Unit,
    onSelectPage: (Int) -> Unit,
    onToggleEdit: (Boolean) -> Unit,
    onUndoLayout: () -> Unit,
    onAuditLayout: () -> Unit,
    onRepairLayout: () -> Unit,
    onDismissAudit: () -> Unit,
    onPinApp: (InstalledApp, Boolean) -> Unit,
    onRemoveShortcut: (String) -> Unit,
    onMoveShortcut: (String, Int) -> Unit,
    onCreateFolder: (String, List<String>, String) -> Unit,
    onOpenFolder: (String?) -> Unit,
    onAddAppToFolder: (String, String) -> Unit,
    onRemoveAppFromFolder: (String, String) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onAddTile: (InstalledApp) -> Unit,
    onCycleTileSize: (String) -> Unit,
    onRemoveTile: (String) -> Unit,
    onAddTodo: (String) -> Unit,
    onToggleTodo: (String) -> Unit,
    onRemoveTodo: (String) -> Unit,
    onAddCountdown: (String, Int) -> Unit,
    onRemoveCountdown: (String) -> Unit,
    onSwitchHomeMode: (HomeLayoutMode) -> Unit,
    onAddSticker: (String, String, Long, Long) -> Unit,
    onRemoveSticker: (String) -> Unit,
    onAddPage: () -> Unit,
    onRemovePage: () -> Unit,
    onToggleImmersive: () -> Unit,
    onCycleWidgetStack: (String, Int) -> Unit,
    onUpdateQuickNote: (String) -> Unit,
    onShareLayout: (Boolean) -> Unit
) {
    val strings = VelaLocal.strings
    val settings = state.persisted.settings
    val palette = ThemeEngine.resolvePalette(settings.theme)

    var showAddAppDialog by remember { mutableStateOf(false) }
    var addAppToDock by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showAddTileDialog by remember { mutableStateOf(false) }
    var showAddStickerDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showAddCountdownDialog by remember { mutableStateOf(false) }

    val visibleApps = remember(state.installedApps, state.persisted.hiddenPackages) {
        state.installedApps.filter { it.packageName !in state.persisted.hiddenPackages }
    }
    val visibleAppMap = remember(visibleApps) { visibleApps.associateBy { it.id } }

    val pageShortcuts = remember(state.persisted.homeShortcuts, state.currentHomePage, visibleAppMap) {
        state.persisted.homeShortcuts
            .filter { !it.isDockItem && (it.pageIndex == state.currentHomePage || it.pinnedAcrossPages) }
            .sortedBy { it.slotOrder }
            .mapNotNull { shortcut -> visibleAppMap[shortcut.appId]?.let { shortcut to it } }
    }

    val dockShortcuts = remember(state.persisted.homeShortcuts, state.currentHomePage, settings.dock.fixedAcrossPages, visibleAppMap) {
        state.persisted.homeShortcuts
            .filter { it.isDockItem && (settings.dock.fixedAcrossPages || it.pageIndex == state.currentHomePage) }
            .sortedBy { it.slotOrder }
            .mapNotNull { shortcut -> visibleAppMap[shortcut.appId]?.let { shortcut to it } }
    }

    val pageFolders = remember(state.persisted.homeFolders, state.currentHomePage) {
        state.persisted.homeFolders
            .filter { !it.isDockFolder && it.pageIndex == state.currentHomePage }
            .sortedBy { it.slotOrder }
    }

    val dockFolders = remember(state.persisted.homeFolders, state.currentHomePage, settings.dock.fixedAcrossPages) {
        state.persisted.homeFolders
            .filter { it.isDockFolder && (settings.dock.fixedAcrossPages || it.pageIndex == state.currentHomePage) }
            .sortedBy { it.slotOrder }
    }

    val pageStickers = remember(state.persisted.customStickers, state.currentHomePage) {
        state.persisted.customStickers.filter { it.pageIndex == state.currentHomePage }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onGesture(GestureTrigger.DOUBLE_TAP_HOME) },
                    onLongPress = { onToggleEdit(true) }
                )
            }
            .pointerInput(state.currentHomePage, settings.homePageCount, settings.circularScrolling) {
                detectDragGestures(
                    onDragStart = {
                        dragX = 0f
                        dragY = 0f
                    },
                    onDrag = { _, dragAmount ->
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                    },
                    onDragEnd = {
                        val threshold = 110f
                        if (abs(dragY) > abs(dragX) && abs(dragY) > threshold) {
                            if (dragY < 0) onGesture(GestureTrigger.SWIPE_UP_HOME)
                            else onGesture(GestureTrigger.SWIPE_DOWN_HOME)
                        } else if (abs(dragX) > abs(dragY) && abs(dragX) > threshold) {
                            if (dragX < 0) {
                                if (settings.circularScrolling || state.currentHomePage < settings.homePageCount - 1) {
                                    onSelectPage(state.currentHomePage + 1)
                                } else {
                                    onGesture(GestureTrigger.SWIPE_LEFT_HOME)
                                }
                            } else {
                                if (settings.circularScrolling || state.currentHomePage > 0) {
                                    onSelectPage(state.currentHomePage - 1)
                                } else {
                                    onGesture(GestureTrigger.SWIPE_RIGHT_HOME)
                                }
                            }
                        }
                    }
                )
            }
    ) {
        LiquidGlassEdgeOverlay(
            palette = palette,
            enabled = settings.theme.liquidGlassEdgeGlow,
            reduceMotion = settings.theme.reduceMotion
        )
        AmbientRainOverlay(
            enabled = settings.theme.ambientRainEffect,
            reduceMotion = settings.theme.reduceMotion,
            tint = Color(palette.primaryArgb)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (state.isEditingHome) {
                HomeEditBar(
                    state = state,
                    onAddApp = {
                        addAppToDock = false
                        showAddAppDialog = true
                    },
                    onAddDockApp = {
                        addAppToDock = true
                        showAddAppDialog = true
                    },
                    onAddFolder = { showCreateFolderDialog = true },
                    onAddTile = { showAddTileDialog = true },
                    onAddSticker = { showAddStickerDialog = true },
                    onOpenWidgets = { onNavigate(LauncherDestination.WIDGETS) },
                    onUndo = onUndoLayout,
                    onAudit = onAuditLayout,
                    onAddPage = onAddPage,
                    onRemovePage = onRemovePage,
                    onToggleImmersive = onToggleImmersive,
                    onShare = { showShareDialog = true },
                    onSwitchMode = onSwitchHomeMode,
                    onDone = { onToggleEdit(false) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Main content body according to active HomeLayoutMode
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (settings.homeLayoutMode) {
                    HomeLayoutMode.STANDARD -> {
                        StandardHomeBody(
                            state = state,
                            widgetsRepository = widgetsRepository,
                            pageShortcuts = pageShortcuts,
                            pageFolders = pageFolders,
                            pageStickers = pageStickers,
                            loadIcon = loadIcon,
                            onLaunchApp = onLaunchApp,
                            onOpenFolder = onOpenFolder,
                            onToggleEdit = onToggleEdit,
                            onMoveShortcut = onMoveShortcut,
                            onRemoveShortcut = onRemoveShortcut,
                            onDeleteFolder = onDeleteFolder,
                            onRemoveSticker = onRemoveSticker,
                            onCycleWidgetStack = onCycleWidgetStack,
                            onUpdateQuickNote = onUpdateQuickNote
                        )
                    }
                    HomeLayoutMode.MINIMAL -> {
                        MinimalHomeBody(
                            state = state,
                            pinnedApps = (dockShortcuts + pageShortcuts).map { it.second }.distinctBy { it.id }.take(8),
                            onLaunchApp = onLaunchApp,
                            onOpenSearch = { onNavigate(LauncherDestination.SEARCH) },
                            onOpenApps = { onNavigate(LauncherDestination.APP_DRAWER) },
                            onSwitchToStandard = { onSwitchHomeMode(HomeLayoutMode.STANDARD) }
                        )
                    }
                    HomeLayoutMode.TILES -> {
                        TilesHomeBody(
                            state = state,
                            tiles = state.persisted.homeTiles.sortedBy { it.order },
                            visibleAppMap = visibleAppMap,
                            onLaunchApp = onLaunchApp,
                            onOpenFolder = onOpenFolder,
                            onCycleTileSize = onCycleTileSize,
                            onRemoveTile = onRemoveTile,
                            onAddTileClick = { showAddTileDialog = true }
                        )
                    }
                    HomeLayoutMode.DASHBOARD -> {
                        DashboardHomeBody(
                            state = state,
                            onAddTodo = onAddTodo,
                            onToggleTodo = onToggleTodo,
                            onRemoveTodo = onRemoveTodo,
                            onRequestAddCountdown = { showAddCountdownDialog = true },
                            onRemoveCountdown = onRemoveCountdown,
                            onUpdateQuickNote = onUpdateQuickNote
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Thumb Zone: Dock (Standard mode) + Page Indicators + Navigation Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (settings.homeLayoutMode == HomeLayoutMode.STANDARD &&
                    settings.dock.enabled &&
                    (dockShortcuts.isNotEmpty() || dockFolders.isNotEmpty())
                ) {
                    Surface(
                        shape = RoundedCornerShape(settings.dock.cornerRadiusDp.coerceIn(8, 36).dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = settings.dock.opacity.coerceIn(0.25f, 1f)),
                        tonalElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dockFolders.forEach { folder ->
                                FolderTile(
                                    folder = folder,
                                    showLabel = settings.dock.showLabels,
                                    isEditing = state.isEditingHome,
                                    onClick = { onOpenFolder(folder.id) },
                                    onLongClick = { onToggleEdit(true) },
                                    onDelete = { onDeleteFolder(folder.id) }
                                )
                            }
                            dockShortcuts.take(5).forEach { (shortcut, app) ->
                                Box {
                                    AppIconTile(
                                        app = app,
                                        iconPackPackage = settings.theme.iconPackPackage,
                                        iconShape = settings.theme.iconShape,
                                        iconSizeDp = (settings.theme.iconSizeDp - 4).coerceAtLeast(40),
                                        notificationCount = state.notificationBadges[app.packageName] ?: 0,
                                        showLabel = settings.dock.showLabels,
                                        showNotificationCount = settings.showNotificationCounts,
                                        monochromeIcons = settings.theme.monochromeIcons,
                                        labelSizeSp = settings.theme.labelSizeSp,
                                        loadIcon = loadIcon,
                                        onClick = {
                                            if (!state.isEditingHome) onLaunchApp(app)
                                        },
                                        onLongClick = { onToggleEdit(true) }
                                    )
                                    if (state.isEditingHome) {
                                        IconButton(
                                            onClick = { onRemoveShortcut(shortcut.id) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(20.dp)
                                                .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = strings.removeFromHome, tint = Color(0xFFFCA5A5), modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (settings.homeLayoutMode == HomeLayoutMode.STANDARD &&
                    settings.showPageIndicators &&
                    settings.homePageCount > 1
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(settings.homePageCount) { idx ->
                            val isLocked = settings.lockHomeLayout || idx in settings.lockedPages
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (idx == state.currentHomePage) 10.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == state.currentHomePage) MaterialTheme.colorScheme.primary
                                        else Color.White.copy(alpha = 0.45f)
                                    )
                                    .clickable { onSelectPage(idx) }
                            )
                            if (isLocked && idx == state.currentHomePage) {
                                Icon(
                                    Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // Ergonomic Bottom Search & Navigation Bar
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onNavigate(LauncherDestination.SEARCH) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = strings.search, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = strings.search,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = { onNavigate(LauncherDestination.APP_DRAWER) }) {
                            Icon(Icons.Rounded.Apps, contentDescription = strings.apps)
                        }
                        IconButton(onClick = { onNavigate(LauncherDestination.NEWS) }) {
                            Icon(Icons.Rounded.Newspaper, contentDescription = strings.news)
                        }
                        IconButton(onClick = { onNavigate(LauncherDestination.WIDGETS) }) {
                            Icon(Icons.Rounded.Widgets, contentDescription = strings.widgets)
                        }
                        IconButton(onClick = { onNavigate(LauncherDestination.PREFERENCES) }) {
                            Icon(Icons.Rounded.Settings, contentDescription = strings.settings)
                        }
                    }
                }
            }
        }
    }

    // Active Folder Popup or Fullscreen Overlay
    state.activeFolder?.let { folder ->
        FolderDialog(
            folder = folder,
            visibleAppMap = visibleAppMap,
            allVisibleApps = visibleApps,
            settings = settings,
            badges = state.notificationBadges,
            loadIcon = loadIcon,
            onDismiss = { onOpenFolder(null) },
            onLaunchApp = {
                onOpenFolder(null)
                onLaunchApp(it)
            },
            onAddApp = { appId -> onAddAppToFolder(folder.id, appId) },
            onRemoveApp = { appId -> onRemoveAppFromFolder(folder.id, appId) },
            onRename = { newName -> onRenameFolder(folder.id, newName) },
            onDelete = { onDeleteFolder(folder.id) }
        )
    }

    // Layout Audit Report Dialog
    state.layoutAuditReport?.let { report ->
        AlertDialog(
            onDismissRequest = onDismissAudit,
            title = { Text(strings.auditLayout) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (strings.isArabic) {
                            "اختصارات تالفة: ${report.brokenShortcutIds.size}\nمكررة بنفس الصفحة: ${report.duplicateShortcutIds.size}\nتطبيقات مخفية مثبتة: ${report.hiddenPinnedShortcutIds.size}\nمجلدات فارغة: ${report.emptyFolderIds.size}"
                        } else {
                            "Broken shortcuts: ${report.brokenShortcutIds.size}\nDuplicates on page: ${report.duplicateShortcutIds.size}\nHidden apps pinned: ${report.hiddenPinnedShortcutIds.size}\nEmpty folders: ${report.emptyFolderIds.size}"
                        }
                    )
                }
            },
            confirmButton = {
                if (report.totalIssues > 0) {
                    TextButton(onClick = onRepairLayout) { Text(strings.repairLayout) }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissAudit) { Text(strings.close) }
            }
        )
    }

    if (showAddAppDialog) {
        AlertDialog(
            onDismissRequest = { showAddAppDialog = false },
            title = { Text(if (addAppToDock) strings.pinToDock else strings.addApp) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(visibleApps, key = { it.id }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPinApp(app, addAppToDock)
                                    showAddAppDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.label, style = MaterialTheme.typography.bodyMedium)
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddAppDialog = false }) { Text(strings.close) }
            }
        )
    }

    if (showAddTileDialog) {
        AlertDialog(
            onDismissRequest = { showAddTileDialog = false },
            title = { Text(strings.addTile) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(visibleApps, key = { it.id }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAddTile(app)
                                    showAddTileDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.label, style = MaterialTheme.typography.bodyMedium)
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddTileDialog = false }) { Text(strings.close) }
            }
        )
    }

    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        var emoji by remember { mutableStateOf("📁") }
        val selectedIds = remember { mutableStateListOf<String>() }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text(strings.addFolder) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = emoji,
                            onValueChange = { if (it.length <= 4) emoji = it },
                            label = { Text(if (strings.isArabic) "رمز" else "Icon") },
                            singleLine = true,
                            modifier = Modifier.width(80.dp)
                        )
                        OutlinedTextField(
                            value = folderName,
                            onValueChange = { folderName = it },
                            label = { Text(if (strings.isArabic) "اسم المجلد" else "Folder name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LazyColumn(modifier = Modifier.height(220.dp)) {
                        items(visibleApps, key = { it.id }) { app ->
                            val checked = app.id in selectedIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selectedIds.remove(app.id) else selectedIds.add(app.id)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = {
                                        if (it) selectedIds.add(app.id) else selectedIds.remove(app.id)
                                    }
                                )
                                Text(app.label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            onCreateFolder(folderName, selectedIds.toList(), emoji)
                            showCreateFolderDialog = false
                        }
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showAddStickerDialog) {
        var stickerText by remember { mutableStateOf("") }
        var stickerEmoji by remember { mutableStateOf("✦") }
        AlertDialog(
            onDismissRequest = { showAddStickerDialog = false },
            title = { Text(strings.addSticker) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stickerEmoji,
                        onValueChange = { if (it.length <= 4) stickerEmoji = it },
                        label = { Text(if (strings.isArabic) "الرمز / الإيموجي" else "Emoji / Icon") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stickerText,
                        onValueChange = { stickerText = it },
                        label = { Text(if (strings.isArabic) "نص الملصق" else "Sticker label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (stickerText.isNotBlank()) {
                            onAddSticker(stickerText, stickerEmoji, palette.cardSurfaceArgb, palette.textPrimaryArgb)
                            showAddStickerDialog = false
                        }
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showAddStickerDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showAddCountdownDialog) {
        var title by remember { mutableStateOf("") }
        var daysText by remember { mutableStateOf("7") }
        AlertDialog(
            onDismissRequest = { showAddCountdownDialog = false },
            title = { Text(strings.countdownsTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (strings.isArabic) "عنوان الحدث" else "Event title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(if (strings.isArabic) "عدد الأيام من اليوم" else "Days from today") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val days = daysText.toIntOrNull() ?: 1
                        if (title.isNotBlank()) {
                            onAddCountdown(title, days)
                            showAddCountdownDialog = false
                        }
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showAddCountdownDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showShareDialog) {
        var includeLabels by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text(strings.shareLayout) },
            text = {
                Column {
                    Text(
                        text = if (strings.isArabic) {
                            "يتم إنشاء بطاقة مشاركة لتخطيط الشاشة الرئيسية دون تضمين جهات الاتصال أو محتوى الأدوات الحساس."
                        } else {
                            "Generates a layout card of your Home setup without sharing contacts or private widget contents."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { includeLabels = !includeLabels }
                    ) {
                        Checkbox(checked = includeLabels, onCheckedChange = { includeLabels = it })
                        Text(if (strings.isArabic) "إظهار أسماء التطبيقات" else "Include app names")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showShareDialog = false
                        onShareLayout(includeLabels)
                    }
                ) { Text(strings.shareLayout) }
            },
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeEditBar(
    state: LauncherUiState,
    onAddApp: () -> Unit,
    onAddDockApp: () -> Unit,
    onAddFolder: () -> Unit,
    onAddTile: () -> Unit,
    onAddSticker: () -> Unit,
    onOpenWidgets: () -> Unit,
    onUndo: () -> Unit,
    onAudit: () -> Unit,
    onAddPage: () -> Unit,
    onRemovePage: () -> Unit,
    onToggleImmersive: () -> Unit,
    onShare: () -> Unit,
    onSwitchMode: (HomeLayoutMode) -> Unit,
    onDone: () -> Unit
) {
    val strings = VelaLocal.strings
    val settings = state.persisted.settings
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HomeLayoutMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.homeLayoutMode == mode,
                        onClick = { onSwitchMode(mode) },
                        label = { Text(localizedHomeMode(mode, strings.isArabic)) }
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AssistChip(
                    onClick = onAddApp,
                    label = { Text(strings.addApp) },
                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                )
                AssistChip(
                    onClick = onAddDockApp,
                    label = { Text(strings.pinToDock) },
                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                )
                AssistChip(
                    onClick = onAddFolder,
                    label = { Text(strings.addFolder) },
                    leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null) }
                )
                if (settings.homeLayoutMode == HomeLayoutMode.TILES) {
                    AssistChip(
                        onClick = onAddTile,
                        label = { Text(strings.addTile) }
                    )
                }
                AssistChip(
                    onClick = onAddSticker,
                    label = { Text(strings.addSticker) },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }
                )
                AssistChip(
                    onClick = onOpenWidgets,
                    label = { Text(strings.addWidget) },
                    leadingIcon = { Icon(Icons.Rounded.Widgets, contentDescription = null) }
                )
                if (state.canUndoLayout) {
                    AssistChip(
                        onClick = onUndo,
                        label = { Text(strings.undo) },
                        leadingIcon = { Icon(Icons.Rounded.Replay, contentDescription = null) }
                    )
                }
                AssistChip(
                    onClick = onAudit,
                    label = { Text(strings.auditLayout) },
                    leadingIcon = { Icon(Icons.Rounded.Build, contentDescription = null) }
                )
                AssistChip(onClick = onAddPage, label = { Text(strings.addPage) })
                if (settings.homePageCount > 1) {
                    AssistChip(onClick = onRemovePage, label = { Text(strings.removePage) })
                }
                AssistChip(
                    onClick = onToggleImmersive,
                    label = { Text(strings.immersiveMode) },
                    leadingIcon = { Icon(Icons.Rounded.Fullscreen, contentDescription = null) }
                )
                AssistChip(
                    onClick = onShare,
                    label = { Text(strings.shareLayout) },
                    leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) }
                )
                Button(onClick = onDone) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.doneEditing)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StandardHomeBody(
    state: LauncherUiState,
    widgetsRepository: WidgetsRepository,
    pageShortcuts: List<Pair<com.vela.launcher.domain.model.HomeShortcut, InstalledApp>>,
    pageFolders: List<HomeFolder>,
    pageStickers: List<com.vela.launcher.domain.model.CustomSticker>,
    loadIcon: suspend (InstalledApp, String?) -> Drawable?,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenFolder: (String?) -> Unit,
    onToggleEdit: (Boolean) -> Unit,
    onMoveShortcut: (String, Int) -> Unit,
    onRemoveShortcut: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onRemoveSticker: (String) -> Unit,
    onCycleWidgetStack: (String, Int) -> Unit,
    onUpdateQuickNote: (String) -> Unit
) {
    val strings = VelaLocal.strings
    val settings = state.persisted.settings
    val horizontalPaddingStart = if (settings.handednessBias == HandednessBias.RIGHT_HANDED) 24.dp else 0.dp
    val horizontalPaddingEnd = if (settings.handednessBias == HandednessBias.LEFT_HANDED) 24.dp else 0.dp

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val stack = state.persisted.widgetStacks.firstOrNull { it.pageIndex == state.currentHomePage }
                ?: state.persisted.widgetStacks.firstOrNull()
            if (stack != null && state.currentHomePage == 0) {
                WidgetStackCard(
                    stack = stack,
                    batteryPercent = state.batteryPercent,
                    quickNoteText = settings.quickNoteText,
                    widgetsRepository = widgetsRepository,
                    onCycleStack = { delta -> onCycleWidgetStack(stack.id, delta) },
                    onUpdateQuickNote = onUpdateQuickNote
                )
            }

            if (pageStickers.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pageStickers.forEach { sticker ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(sticker.backgroundColorHex).copy(alpha = 0.88f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(sticker.emoji)
                                Text(
                                    text = sticker.text,
                                    color = Color(sticker.textColorHex),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                if (state.isEditingHome) {
                                    IconButton(
                                        onClick = { onRemoveSticker(sticker.id) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Remove sticker",
                                            tint = Color(sticker.textColorHex),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val totalGridItems = pageFolders.size + pageShortcuts.size
        LazyVerticalGrid(
            columns = GridCells.Fixed(settings.gridColumns.coerceIn(3, 6)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = horizontalPaddingStart, end = horizontalPaddingEnd)
                .height(if (totalGridItems > settings.gridColumns) 196.dp else 102.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(pageFolders, key = { "folder_${it.id}" }) { folder ->
                FolderTile(
                    folder = folder,
                    showLabel = settings.theme.showHomeLabels,
                    isEditing = state.isEditingHome,
                    onClick = { onOpenFolder(folder.id) },
                    onLongClick = { onToggleEdit(true) },
                    onDelete = { onDeleteFolder(folder.id) }
                )
            }

            items(pageShortcuts, key = { it.first.id }) { (shortcut, app) ->
                Box(
                    modifier = if (state.isEditingHome) {
                        Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    } else Modifier
                ) {
                    AppIconTile(
                        app = app,
                        iconPackPackage = settings.theme.iconPackPackage,
                        iconShape = settings.theme.iconShape,
                        iconSizeDp = settings.theme.iconSizeDp,
                        notificationCount = state.notificationBadges[app.packageName] ?: 0,
                        showLabel = settings.theme.showHomeLabels,
                        showNotificationCount = settings.showNotificationCounts,
                        monochromeIcons = settings.theme.monochromeIcons,
                        labelSizeSp = settings.theme.labelSizeSp,
                        loadIcon = loadIcon,
                        onClick = {
                            if (!state.isEditingHome) onLaunchApp(app)
                        },
                        onLongClick = { onToggleEdit(true) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.isEditingHome) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(onClick = { onMoveShortcut(shortcut.id, -1) }, modifier = Modifier.size(22.dp)) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move left", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                            IconButton(onClick = { onMoveShortcut(shortcut.id, 1) }, modifier = Modifier.size(22.dp)) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move right", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                            IconButton(onClick = { onRemoveShortcut(shortcut.id) }, modifier = Modifier.size(22.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.removeFromHome, tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalHomeBody(
    state: LauncherUiState,
    pinnedApps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenApps: () -> Unit,
    onSwitchToStandard: () -> Unit
) {
    val strings = VelaLocal.strings
    var nowTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowTime = LocalTime.now()
            delay(15_000L)
        }
    }

    val timeStr = remember(nowTime) { nowTime.format(DateTimeFormatter.ofPattern("HH:mm")) }
    val dateStr = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
    }
    val hijriStr = remember(strings.isArabic) {
        runCatching {
            val h = HijrahDate.now()
            h.format(DateTimeFormatter.ofPattern("d MMM yyyy", if (strings.isArabic) Locale("ar") else Locale.ENGLISH))
        }.getOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = timeStr,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Light
            )
            Text(
                text = if (hijriStr != null) "$dateStr  •  $hijriStr" else dateStr,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(pinnedApps, key = { it.id }) { app ->
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLaunchApp(app) }
                        .padding(vertical = 8.dp, horizontal = 6.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onOpenApps) { Text(strings.apps) }
            OutlinedButton(onClick = onOpenSearch) { Text(strings.search) }
            TextButton(onClick = onSwitchToStandard) {
                Text(localizedHomeMode(HomeLayoutMode.STANDARD, strings.isArabic), color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TilesHomeBody(
    state: LauncherUiState,
    tiles: List<HomeTile>,
    visibleAppMap: Map<String, InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenFolder: (String?) -> Unit,
    onCycleTileSize: (String) -> Unit,
    onRemoveTile: (String) -> Unit,
    onAddTileClick: () -> Unit
) {
    val strings = VelaLocal.strings
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = tiles,
            key = { it.id },
            span = { tile ->
                val cols = when (tile.size) {
                    TileSize.SMALL -> 1
                    TileSize.MEDIUM -> 2
                    TileSize.WIDE -> 4
                    TileSize.LARGE -> 2
                }
                GridItemSpan(cols)
            }
        ) { tile ->
            val height = when (tile.size) {
                TileSize.SMALL -> 86.dp
                TileSize.MEDIUM -> 104.dp
                TileSize.WIDE -> 96.dp
                TileSize.LARGE -> 156.dp
            }
            val app = tile.appId?.let { visibleAppMap[it] }
            val badge = tile.packageName?.let { state.notificationBadges[it] } ?: 0

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(tile.colorHex).copy(alpha = 0.88f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .combinedClickable(
                        onClick = {
                            if (state.isEditingHome) {
                                onCycleTileSize(tile.id)
                            } else if (tile.folderId != null) {
                                onOpenFolder(tile.folderId)
                            } else if (app != null) {
                                onLaunchApp(app)
                            }
                        },
                        onLongClick = { onCycleTileSize(tile.id) }
                    )
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    Text(
                        text = tile.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                    if (badge > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("$badge", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (state.isEditingHome) {
                        IconButton(
                            onClick = { onRemoveTile(tile.id) },
                            modifier = Modifier.align(Alignment.TopStart).size(24.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.removeFromHome, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        if (state.isEditingHome || tiles.isEmpty()) {
            item(span = { GridItemSpan(4) }) {
                OutlinedButton(onClick = onAddTileClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addTile)
                }
            }
        }
    }
}

@Composable
private fun DashboardHomeBody(
    state: LauncherUiState,
    onAddTodo: (String) -> Unit,
    onToggleTodo: (String) -> Unit,
    onRemoveTodo: (String) -> Unit,
    onRequestAddCountdown: () -> Unit,
    onRemoveCountdown: (String) -> Unit,
    onUpdateQuickNote: (String) -> Unit
) {
    val strings = VelaLocal.strings
    val cfg = state.persisted.settings.dashboard
    val diag = state.diagnostics

    var nowTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowTime = LocalTime.now()
            delay(15_000L)
        }
    }

    var newTaskTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (cfg.showClock) {
            item {
                val timeStr = nowTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                val dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()))
                val hijriStr = if (cfg.showHijriDate) {
                    runCatching {
                        HijrahDate.now().format(
                            DateTimeFormatter.ofPattern("d MMMM yyyy", if (strings.isArabic) Locale("ar") else Locale.ENGLISH)
                        )
                    }.getOrNull()
                } else null

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(timeStr, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                            Text(dateStr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (hijriStr != null) {
                                Text(hijriStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        if (cfg.showAnalogClock) {
                            AnalogClockDial(time = nowTime, primary = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        if (cfg.showDeviceStats) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.deviceStatsTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val chargingTag = if (diag.isCharging) " ⚡" else ""
                            Text(
                                text = if (strings.isArabic) "البطارية: ${diag.batteryPercent}%$chargingTag" else "Battery: ${diag.batteryPercent}%$chargingTag",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = if (strings.isArabic) "التخزين: ${diag.storageFreeGb}/${diag.storageTotalGb} GB" else "Storage: ${diag.storageFreeGb}/${diag.storageTotalGb} GB",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "RAM: ${diag.ramAvailableMb}/${diag.ramTotalMb} MB",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        if (cfg.showTasks && !cfg.hidePersonalInfo) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.tasksTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        state.persisted.todoTasks.forEach { task ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = task.completed, onCheckedChange = { onToggleTodo(task.id) })
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onRemoveTodo(task.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newTaskTitle,
                                onValueChange = { newTaskTitle = it },
                                placeholder = { Text(if (strings.isArabic) "مهمة جديدة..." else "New task...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                if (newTaskTitle.isNotBlank()) {
                                    onAddTodo(newTaskTitle)
                                    newTaskTitle = ""
                                }
                            }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add")
                            }
                        }
                    }
                }
            }
        }

        if (cfg.showCountdowns && !cfg.hidePersonalInfo) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.countdownsTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            TextButton(onClick = onRequestAddCountdown) {
                                Text(if (strings.isArabic) "+ إضافة" else "+ Add")
                            }
                        }
                        state.persisted.countdowns.forEach { cd ->
                            val diffDays = ((cd.targetEpochMs - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cd.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(
                                    text = if (strings.isArabic) "بعد $diffDays يوم" else "in $diffDays d",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(onClick = { onRemoveCountdown(cd.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (cfg.showQuickNote && !cfg.hidePersonalInfo) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.quickNoteTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = state.persisted.settings.quickNoteText,
                            onValueChange = onUpdateQuickNote,
                            placeholder = { Text(if (strings.isArabic) "اكتب ملاحظة سريعة..." else "Write a quick note...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogClockDial(time: LocalTime, primary: Color) {
    val ringColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
    val handColor = MaterialTheme.colorScheme.onSurface
    Canvas(modifier = Modifier.size(72.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = ringColor, radius = radius - 2f, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))

        val hourAngle = Math.toRadians(((time.hour % 12) + time.minute / 60.0) * 30.0 - 90.0)
        val minAngle = Math.toRadians(time.minute * 6.0 - 90.0)

        drawLine(
            color = handColor,
            start = center,
            end = Offset(center.x + (radius * 0.5f * cos(hourAngle)).toFloat(), center.y + (radius * 0.5f * sin(hourAngle)).toFloat()),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = primary,
            start = center,
            end = Offset(center.x + (radius * 0.76f * cos(minAngle)).toFloat(), center.y + (radius * 0.76f * sin(minAngle)).toFloat()),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderTile(
    folder: HomeFolder,
    showLabel: Boolean,
    isEditing: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Box {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(folder.colorHex).copy(alpha = 0.85f),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(folder.iconEmoji, style = MaterialTheme.typography.titleLarge)
                }
            }
            if (isEditing) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Delete folder", tint = Color(0xFFFCA5A5), modifier = Modifier.size(12.dp))
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FolderDialog(
    folder: HomeFolder,
    visibleAppMap: Map<String, InstalledApp>,
    allVisibleApps: List<InstalledApp>,
    settings: com.vela.launcher.domain.model.LauncherSettings,
    badges: Map<String, Int>,
    loadIcon: suspend (InstalledApp, String?) -> Drawable?,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onAddApp: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    val strings = VelaLocal.strings
    var showAddPicker by remember { mutableStateOf(false) }
    var renameText by remember(folder.id) { mutableStateOf(folder.name) }
    var isRenaming by remember { mutableStateOf(false) }

    val folderApps = remember(folder, visibleAppMap) {
        val raw = folder.appIds.mapNotNull { visibleAppMap[it] }
        if (folder.sortMode == FolderSortMode.ALPHABETICAL) raw.sortedBy { it.label.lowercase() } else raw
    }

    val content: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (isRenaming) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = renameText,
                        onValueChange = { renameText = it },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        onRename(renameText)
                        isRenaming = false
                    }) { Text(strings.confirm) }
                }
            }

            if (folderApps.isEmpty()) {
                Text(
                    text = if (strings.isArabic) "المجلد فارغ — أضف تطبيقات." else "Empty folder — add apps below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(220.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(folderApps, key = { it.id }) { app ->
                        Box {
                            AppIconTile(
                                app = app,
                                iconPackPackage = settings.theme.iconPackPackage,
                                iconShape = settings.theme.iconShape,
                                iconSizeDp = 48,
                                notificationCount = badges[app.packageName] ?: 0,
                                showNotificationCount = settings.showNotificationCounts,
                                monochromeIcons = settings.theme.monochromeIcons,
                                loadIcon = loadIcon,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onRemoveApp(app.id) }
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showAddPicker = !showAddPicker }) {
                    Text(strings.addApp)
                }
                OutlinedButton(onClick = { isRenaming = !isRenaming }) {
                    Text(strings.renameLabel)
                }
                TextButton(onClick = onDelete) {
                    Text(strings.uninstall.takeIf { false } ?: (if (strings.isArabic) "حذف" else "Delete"), color = MaterialTheme.colorScheme.error)
                }
            }

            if (showAddPicker) {
                LazyColumn(modifier = Modifier.height(140.dp)) {
                    items(allVisibleApps.filter { it.id !in folder.appIds }, key = { it.id }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAddApp(app.id)
                                    showAddPicker = false
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.label, style = MaterialTheme.typography.bodyMedium)
                            Icon(Icons.Rounded.Add, contentDescription = null)
                        }
                    }
                }
            }
        }
    }

    if (folder.viewStyle == FolderViewStyle.FULLSCREEN) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        ) {
            Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${folder.iconEmoji} ${folder.name}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = strings.close) }
                }
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("${folder.iconEmoji} ${folder.name}") },
            text = content,
            confirmButton = {
                TextButton(onClick = onDismiss) { Text(strings.close) }
            }
        )
    }
}
