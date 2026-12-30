package com.vela.launcher.ui.drawer

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.CategoryConfig
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.components.AppIconTile
import com.vela.launcher.ui.components.PinDialog
import com.vela.launcher.ui.i18n.VelaLocal
import com.vela.launcher.ui.i18n.localizedCategoryName
import kotlinx.coroutines.launch

@Composable
fun AppPageScreen(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp, String?) -> Drawable?,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onPinToHome: (InstalledApp) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onUninstallApp: (InstalledApp) -> Unit,
    onMoveAppCategory: (String, String) -> Unit,
    onHideApp: (String) -> Unit,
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
    var categoryPickerApp by remember { mutableStateOf<InstalledApp?>(null) }
    var showHiddenVault by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pendingHidePackage by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(state.hiddenVaultUnlocked) {
        if (state.hiddenVaultUnlocked && showPinDialog) {
            showPinDialog = false
            showHiddenVault = true
        }
    }

    val visibleApps = remember(state.installedApps, state.persisted.hiddenPackages, selectedCategoryId, settings.autoCategorizeEnabled) {
        val unhidden = state.installedApps.filter { it.packageName !in state.persisted.hiddenPackages }
        if (!settings.autoCategorizeEnabled) {
            unhidden
        } else {
            unhidden.filter { it.assignedCategoryId == selectedCategoryId }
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
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Rounded.Search, contentDescription = strings.search)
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
            // App Grid + optional A-Z / أ-ي quick scrubber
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
                            AppIconTile(
                                app = app,
                                iconPackPackage = settings.theme.iconPackPackage,
                                iconShape = settings.theme.iconShape,
                                iconSizeDp = settings.theme.iconSizeDp,
                                notificationCount = state.notificationBadges[app.packageName] ?: 0,
                                loadIcon = loadIcon,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { contextApp = app }
                            )
                        }
                    }
                }

                if (settings.showAlphabeticalIndex && alphabetLetters.isNotEmpty()) {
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

            // Bottom ergonomic Category Tabs (one-handed thumb access)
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
        AlertDialog(
            onDismissRequest = { contextApp = null },
            title = { Text(app.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { contextApp = null; onPinToHome(app) }) {
                        Text(strings.pinToHome)
                    }
                    TextButton(onClick = { contextApp = null; categoryPickerApp = app }) {
                        Text(strings.moveCategory)
                    }
                    TextButton(onClick = { contextApp = null; onOpenAppInfo(app) }) {
                        Text(strings.openAppInfo)
                    }
                    TextButton(
                        onClick = {
                            contextApp = null
                            if (state.persisted.pinConfig.isSet) {
                                onHideApp(app.packageName)
                            } else {
                                pendingHidePackage = app.packageName
                                showPinDialog = true
                            }
                        }
                    ) {
                        Text(strings.hideApp)
                    }
                    if (!app.isSystemApp) {
                        TextButton(onClick = { contextApp = null; onUninstallApp(app) }) {
                            Text(strings.uninstall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { contextApp = null }) { Text(strings.close) }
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
                pendingHidePackage = null
            },
            onSubmitPin = { pin ->
                if (isCreating) {
                    onCreatePin(pin)
                    pendingHidePackage?.let { onHideApp(it) }
                    pendingHidePackage = null
                    showPinDialog = false
                    showHiddenVault = true
                } else {
                    onVerifyPin(pin)
                    // Keep dialog open if error; effect closes when unlocked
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
