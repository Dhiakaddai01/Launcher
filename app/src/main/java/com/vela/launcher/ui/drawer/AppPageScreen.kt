package com.vela.launcher.ui.drawer

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vela.launcher.data.DeepShortcutItem
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.AppSortMode
import com.vela.launcher.domain.model.CategoryConfig
import com.vela.launcher.domain.model.DrawerLayoutMode
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.components.AppIconTile
import com.vela.launcher.ui.components.PinDialog
import com.vela.launcher.ui.i18n.VelaLocal
import com.vela.launcher.ui.i18n.localizedCategoryName
import com.vela.launcher.ui.i18n.localizedDrawerLayout
import com.vela.launcher.ui.i18n.localizedSortMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppPageScreen(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp, String?) -> Drawable?,
    loadDeepShortcuts: (InstalledApp) -> List<DeepShortcutItem>,
    onLaunchDeepShortcut: (DeepShortcutItem) -> Unit,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onPinToHome: (InstalledApp, Boolean) -> Unit,
    onBatchPinToHome: (List<InstalledApp>) -> Unit,
    onCreateFolderFromSelection: (String, List<String>) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onOpenInStore: (String) -> Unit,
    onRenameApp: (String, String) -> Unit,
    onUninstallApp: (InstalledApp) -> Unit,
    onMoveAppCategory: (String, String) -> Unit,
    onToggleExcludeFromAuto: (String) -> Unit,
    onUpdateDrawerLayout: (DrawerLayoutMode) -> Unit,
    onUpdateSortMode: (AppSortMode) -> Unit,
    onHideApp: (String) -> Unit,
    onBatchHideApps: (Set<String>) -> Unit,
    onUnhideApp: (String) -> Unit,
    onVerifyPin: (String) -> Unit,
    onCreatePin: (String) -> Unit,
    onLockVault: () -> Unit,
    onResetPin: () -> Unit
) {
    val strings = VelaLocal.strings
    val settings = state.persisted.settings
    val palette = ThemeEngine.resolvePalette(settings.theme)
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    val visibleCategories = remember(state.persisted.categoryConfigs) {
        state.persisted.categoryConfigs
            .filter { it.isVisible }
            .sortedBy { it.order }
    }

    var selectedCategoryId by remember(visibleCategories) {
        mutableStateOf(visibleCategories.firstOrNull()?.id ?: "COMMUNICATION")
    }
    var contextApp by remember { mutableStateOf<InstalledApp?>(null) }
    var renameAppTarget by remember { mutableStateOf<InstalledApp?>(null) }
    var categoryPickerApp by remember { mutableStateOf<InstalledApp?>(null) }
    var showHiddenVault by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pendingHidePackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showSortMenu by remember { mutableStateOf(false) }
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }
    var showCreateFolderDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.hiddenVaultUnlocked) {
        if (state.hiddenVaultUnlocked && showPinDialog) {
            showPinDialog = false
            showHiddenVault = true
        }
    }

    val visibleApps = remember(
        state.installedApps,
        state.persisted.hiddenPackages,
        selectedCategoryId,
        settings.autoCategorizeEnabled,
        settings.appSortMode,
        state.persisted.appUsageCounts,
        state.persisted.appLastUsedMs
    ) {
        val unhidden = state.installedApps.filter { it.packageName !in state.persisted.hiddenPackages }
        val filtered = if (!settings.autoCategorizeEnabled) {
            unhidden
        } else {
            unhidden.filter { it.assignedCategoryId == selectedCategoryId }
        }
        when (settings.appSortMode) {
            AppSortMode.ALPHABETICAL_ASC -> filtered.sortedBy { it.label.lowercase() }
            AppSortMode.ALPHABETICAL_DESC -> filtered.sortedByDescending { it.label.lowercase() }
            AppSortMode.MOST_USED -> filtered.sortedWith(
                compareByDescending<InstalledApp> { state.persisted.appUsageCounts[it.packageName] ?: 0 }
                    .thenBy { it.label.lowercase() }
            )
            AppSortMode.RECENTLY_USED -> filtered.sortedWith(
                compareByDescending<InstalledApp> { state.persisted.appLastUsedMs[it.packageName] ?: 0L }
                    .thenBy { it.label.lowercase() }
            )
            AppSortMode.INSTALL_DATE -> filtered.sortedWith(
                compareByDescending<InstalledApp> { it.installedTimeMs }
                    .thenBy { it.label.lowercase() }
            )
            AppSortMode.PACKAGE_NAME -> filtered.sortedBy { it.packageName }
        }
    }

    val hiddenApps = remember(state.installedApps, state.persisted.hiddenPackages) {
        state.installedApps.filter { it.packageName in state.persisted.hiddenPackages }
    }

    val alphabetLetters = remember(visibleApps) {
        visibleApps.mapNotNull { app ->
            app.label.trim().firstOrNull()?.uppercaseChar()?.toString()
        }.distinct()
    }

    val nowMs = remember { System.currentTimeMillis() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(palette.surfaceArgb).copy(alpha = 0.94f))
            .safeDrawingPadding()
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
                Text(
                    text = if (showHiddenVault) strings.hiddenApps else strings.apps,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!showHiddenVault) {
                    // Layout cycle button
                    IconButton(
                        onClick = {
                            val modes = DrawerLayoutMode.entries
                            val next = modes[(modes.indexOf(settings.drawerLayoutMode) + 1) % modes.size]
                            onUpdateDrawerLayout(next)
                        }
                    ) {
                        Icon(
                            imageVector = if (settings.drawerLayoutMode == DrawerLayoutMode.GRID) Icons.Rounded.GridView else Icons.Rounded.ViewList,
                            contentDescription = localizedDrawerLayout(settings.drawerLayoutMode, strings.isArabic)
                        )
                    }

                    // Sort dropdown
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Rounded.SwapVert, contentDescription = "Sort")
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            AppSortMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = {
                                        val prefix = if (settings.appSortMode == mode) "✓ " else ""
                                        Text(prefix + localizedSortMode(mode, strings.isArabic))
                                    },
                                    onClick = {
                                        onUpdateSortMode(mode)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Multi-select toggle
                    IconButton(
                        onClick = {
                            multiSelectMode = !multiSelectMode
                            selectedIds.clear()
                        }
                    ) {
                        Icon(
                            imageVector = if (multiSelectMode) Icons.Rounded.Close else Icons.Rounded.CheckBox,
                            contentDescription = strings.selectMode,
                            tint = if (multiSelectMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(onClick = onOpenSearch) {
                        Icon(Icons.Rounded.Search, contentDescription = strings.search)
                    }
                }

                IconButton(
                    onClick = {
                        if (showHiddenVault) {
                            showHiddenVault = false
                            onLockVault()
                        } else if (!state.persisted.pinConfig.isSet || state.hiddenVaultUnlocked) {
                            showHiddenVault = true
                        } else {
                            showPinDialog = true
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (showHiddenVault) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = strings.hiddenApps
                    )
                }
            }
        }

        // Batch action bar during multi-select
        if (multiSelectMode && !showHiddenVault) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                FlowRow(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val chosen = visibleApps.filter { it.id in selectedIds }
                    Text(
                        text = if (strings.isArabic) "محدد: ${chosen.size}" else "Selected: ${chosen.size}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 6.dp)
                    )
                    if (chosen.isNotEmpty()) {
                        AssistChip(
                            onClick = {
                                onBatchPinToHome(chosen)
                                multiSelectMode = false
                                selectedIds.clear()
                            },
                            label = { Text(strings.pinToHome) }
                        )
                        AssistChip(
                            onClick = { showCreateFolderDialog = true },
                            label = { Text(strings.createFolderFromSelection) },
                            leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null) }
                        )
                        AssistChip(
                            onClick = {
                                val pkgs = chosen.map { it.packageName }.toSet()
                                if (state.persisted.pinConfig.isSet) {
                                    onBatchHideApps(pkgs)
                                    multiSelectMode = false
                                    selectedIds.clear()
                                } else {
                                    pendingHidePackages = pkgs
                                    showPinDialog = true
                                }
                            },
                            label = { Text(strings.hideApp) },
                            leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) }
                        )
                    }
                }
            }
        }

        if (showHiddenVault) {
            if (hiddenApps.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (strings.isArabic) "لا توجد تطبيقات مخفية." else "No hidden apps.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hiddenApps, key = { it.id }) { app ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLaunchApp(app) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(app.label, style = MaterialTheme.typography.bodyLarge)
                                TextButton(onClick = { onUnhideApp(app.packageName) }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (strings.isArabic) "إظهار" else "Unhide")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (visibleApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noAppsInCategory,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    when (settings.drawerLayoutMode) {
                        DrawerLayoutMode.GRID -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(settings.gridColumns.coerceIn(3, 6)),
                                state = gridState,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                items(visibleApps, key = { it.id }) { app ->
                                    val isNew = app.installedTimeMs > 0L && (nowMs - app.installedTimeMs) < 48L * 3_600_000L
                                    val isSelected = app.id in selectedIds
                                    Box {
                                        AppIconTile(
                                            app = app,
                                            iconPackPackage = settings.theme.iconPackPackage,
                                            iconShape = settings.theme.iconShape,
                                            iconSizeDp = settings.theme.iconSizeDp,
                                            notificationCount = state.notificationBadges[app.packageName] ?: 0,
                                            showLabel = settings.theme.showDrawerLabels,
                                            showNotificationCount = settings.showNotificationCounts,
                                            monochromeIcons = settings.theme.monochromeIcons,
                                            labelSizeSp = settings.theme.labelSizeSp,
                                            loadIcon = loadIcon,
                                            onClick = {
                                                if (multiSelectMode) {
                                                    if (isSelected) selectedIds.remove(app.id) else selectedIds.add(app.id)
                                                } else {
                                                    onLaunchApp(app)
                                                }
                                            },
                                            onLongClick = { contextApp = app }
                                        )
                                        if (multiSelectMode) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = {
                                                    if (it) selectedIds.add(app.id) else selectedIds.remove(app.id)
                                                },
                                                modifier = Modifier.align(Alignment.TopStart)
                                            )
                                        } else if (isNew) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.align(Alignment.TopStart)
                                            ) {
                                                Text(
                                                    text = strings.newLabelBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        DrawerLayoutMode.VERTICAL_LIST -> {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                items(visibleApps, key = { it.id }) { app ->
                                    val isSelected = app.id in selectedIds
                                    val usage = state.persisted.appUsageCounts[app.packageName] ?: 0
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (multiSelectMode) {
                                                    if (isSelected) selectedIds.remove(app.id) else selectedIds.add(app.id)
                                                } else {
                                                    onLaunchApp(app)
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (multiSelectMode) {
                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = {
                                                        if (it) selectedIds.add(app.id) else selectedIds.remove(app.id)
                                                    }
                                                )
                                            }
                                            AppIconTile(
                                                app = app,
                                                iconPackPackage = settings.theme.iconPackPackage,
                                                iconShape = settings.theme.iconShape,
                                                iconSizeDp = 42,
                                                notificationCount = state.notificationBadges[app.packageName] ?: 0,
                                                showLabel = false,
                                                showNotificationCount = settings.showNotificationCounts,
                                                monochromeIcons = settings.theme.monochromeIcons,
                                                loadIcon = loadIcon,
                                                onClick = { onLaunchApp(app) },
                                                onLongClick = { contextApp = app }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (app.isWorkProfile) "💼 ${app.label}" else app.label,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (settings.trackAppUsageLocally && usage > 0) {
                                                    Text(
                                                        text = if (strings.isArabic) "عدد الفتح: $usage" else "Opens: $usage",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            TextButton(onClick = { contextApp = app }) {
                                                Text("•••")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        DrawerLayoutMode.TEXT_ONLY -> {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                items(visibleApps, key = { it.id }) { app ->
                                    val isSelected = app.id in selectedIds
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                if (multiSelectMode) {
                                                    if (isSelected) selectedIds.remove(app.id) else selectedIds.add(app.id)
                                                } else {
                                                    onLaunchApp(app)
                                                }
                                            }
                                            .padding(vertical = 8.dp, horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (app.isWorkProfile) "💼 ${app.label}" else app.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (multiSelectMode) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = {
                                                    if (it) selectedIds.add(app.id) else selectedIds.remove(app.id)
                                                }
                                            )
                                        } else {
                                            TextButton(onClick = { contextApp = app }) { Text("•••") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (settings.showAlphabeticalIndex &&
                    settings.drawerLayoutMode == DrawerLayoutMode.GRID &&
                    settings.appSortMode == AppSortMode.ALPHABETICAL_ASC &&
                    alphabetLetters.isNotEmpty()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        items(alphabetLetters) { letter ->
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        val targetIdx = visibleApps.indexOfFirst {
                                            it.label.trim().startsWith(letter, ignoreCase = true)
                                        }
                                        if (targetIdx >= 0) {
                                            coroutineScope.launch { gridState.animateScrollToItem(targetIdx) }
                                        }
                                    }
                                    .padding(vertical = 3.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            // Bottom ergonomic Category Tabs
            if (settings.autoCategorizeEnabled) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleCategories, key = { it.id }) { category ->
                            val count = state.installedApps.count {
                                it.assignedCategoryId == category.id &&
                                    it.packageName !in state.persisted.hiddenPackages
                            }
                            FilterChip(
                                selected = selectedCategoryId == category.id,
                                onClick = { selectedCategoryId = category.id },
                                label = {
                                    Text("${localizedCategoryName(category, strings.isArabic)} ($count)")
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    contextApp?.let { app ->
        val deepShortcuts = remember(app.id) { loadDeepShortcuts(app) }
        val isExcludedAuto = app.packageName in state.persisted.excludedFromAutoCategorize
        AlertDialog(
            onDismissRequest = { contextApp = null },
            title = { Text(app.label) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (deepShortcuts.isNotEmpty()) {
                        item {
                            Text(
                                text = if (strings.isArabic) "اختصارات التطبيق" else "App Shortcuts",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(deepShortcuts, key = { it.id }) { ds ->
                            TextButton(
                                onClick = {
                                    contextApp = null
                                    onLaunchDeepShortcut(ds)
                                }
                            ) {
                                Text("↳ ${ds.label}")
                            }
                        }
                    }

                    item {
                        TextButton(onClick = { contextApp = null; onPinToHome(app, false) }) {
                            Text(strings.pinToHome)
                        }
                    }
                    item {
                        TextButton(onClick = { contextApp = null; onPinToHome(app, true) }) {
                            Text(strings.pinToDock)
                        }
                    }
                    item {
                        TextButton(onClick = { contextApp = null; renameAppTarget = app }) {
                            Text(strings.renameLabel)
                        }
                    }
                    item {
                        TextButton(onClick = { contextApp = null; categoryPickerApp = app }) {
                            Text(strings.moveCategory)
                        }
                    }
                    item {
                        TextButton(onClick = { contextApp = null; onToggleExcludeFromAuto(app.packageName) }) {
                            Text(
                                if (isExcludedAuto) {
                                    if (strings.isArabic) "إعادة للتصنيف التلقائي" else "Include in auto-categorize"
                                } else {
                                    if (strings.isArabic) "استبعاد من التصنيف التلقائي" else "Exclude from auto-categorize"
                                }
                            )
                        }
                    }
                    item {
                        TextButton(onClick = { contextApp = null; onOpenAppInfo(app) }) {
                            Text(strings.openAppInfo)
                        }
                    }
                    item {
                        TextButton(onClick = { contextApp = null; onOpenInStore(app.packageName) }) {
                            Text(strings.openInStore)
                        }
                    }
                    item {
                        TextButton(
                            onClick = {
                                contextApp = null
                                if (state.persisted.pinConfig.isSet) {
                                    onHideApp(app.packageName)
                                } else {
                                    pendingHidePackages = setOf(app.packageName)
                                    showPinDialog = true
                                }
                            }
                        ) {
                            Text(strings.hideApp)
                        }
                    }
                    if (!app.isSystemApp) {
                        item {
                            TextButton(onClick = { contextApp = null; onUninstallApp(app) }) {
                                Text(strings.uninstall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { contextApp = null }) { Text(strings.close) }
            }
        )
    }

    renameAppTarget?.let { target ->
        var aliasText by remember(target.id) {
            mutableStateOf(state.persisted.appCustomLabels[target.packageName] ?: target.label)
        }
        AlertDialog(
            onDismissRequest = { renameAppTarget = null },
            title = { Text(strings.renameLabel) },
            text = {
                OutlinedTextField(
                    value = aliasText,
                    onValueChange = { aliasText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameApp(target.packageName, aliasText)
                        renameAppTarget = null
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onRenameApp(target.packageName, "")
                        renameAppTarget = null
                    }
                ) { Text(if (strings.isArabic) "استعادة الأصلي" else "Reset") }
            }
        )
    }

    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text(strings.createFolderFromSelection) },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text(if (strings.isArabic) "اسم المجلد" else "Folder name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            onCreateFolderFromSelection(folderName, selectedIds.toList())
                            showCreateFolderDialog = false
                            multiSelectMode = false
                            selectedIds.clear()
                        }
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    categoryPickerApp?.let { app ->
        AlertDialog(
            onDismissRequest = { categoryPickerApp = null },
            title = { Text(strings.moveCategory) },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(state.persisted.categoryConfigs, key = { it.id }) { cat: CategoryConfig ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onMoveAppCategory(app.packageName, cat.id)
                                    selectedCategoryId = cat.id
                                    categoryPickerApp = null
                                }
                                .padding(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text(localizedCategoryName(cat, strings.isArabic))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { categoryPickerApp = null }) { Text(strings.cancel) }
            }
        )
    }

    if (showPinDialog) {
        val isCreating = !state.persisted.pinConfig.isSet
        PinDialog(
            isCreatingNewPin = isCreating,
            errorMessage = state.pinError,
            onDismiss = {
                showPinDialog = false
                pendingHidePackages = emptySet()
            },
            onSubmitPin = { pin ->
                if (isCreating) {
                    onCreatePin(pin)
                    if (pendingHidePackages.size == 1) {
                        onHideApp(pendingHidePackages.first())
                    } else if (pendingHidePackages.size > 1) {
                        onBatchHideApps(pendingHidePackages)
                    }
                    pendingHidePackages = emptySet()
                    multiSelectMode = false
                    selectedIds.clear()
                    showPinDialog = false
                    showHiddenVault = true
                } else {
                    onVerifyPin(pin)
                    if (state.hiddenVaultUnlocked) {
                        showPinDialog = false
                        showHiddenVault = true
                    }
                }
            },
            onResetPin = if (!isCreating) {
                {
                    onResetPin()
                    showPinDialog = false
                }
            } else null
        )
    }
}
