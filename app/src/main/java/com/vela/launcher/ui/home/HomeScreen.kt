package com.vela.launcher.ui.home

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Newspaper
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vela.launcher.data.WidgetsRepository
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HandednessBias
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.ui.LauncherDestination
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.components.AmbientRainOverlay
import com.vela.launcher.ui.components.AppIconTile
import com.vela.launcher.ui.components.LiquidGlassEdgeOverlay
import com.vela.launcher.ui.i18n.VelaLocal
import com.vela.launcher.ui.widgets.WidgetStackCard
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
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
    onPinApp: (InstalledApp) -> Unit,
    onRemoveShortcut: (String) -> Unit,
    onMoveShortcut: (String, Int) -> Unit,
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
    var showAddStickerDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }

    val pageShortcuts = remember(state.persisted.homeShortcuts, state.currentHomePage, state.installedApps, state.persisted.hiddenPackages) {
        val visibleAppMap = state.installedApps
            .filter { it.packageName !in state.persisted.hiddenPackages }
            .associateBy { it.id }
        state.persisted.homeShortcuts
            .filter { it.pageIndex == state.currentHomePage }
            .sortedBy { it.slotOrder }
            .mapNotNull { shortcut ->
                val app = visibleAppMap[shortcut.appId]
                if (app != null) shortcut to app else null
            }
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
            .pointerInput(state.currentHomePage, settings.homePageCount) {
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
                                if (state.currentHomePage < settings.homePageCount - 1) {
                                    onSelectPage(state.currentHomePage + 1)
                                } else {
                                    onGesture(GestureTrigger.SWIPE_LEFT_HOME)
                                }
                            } else {
                                if (state.currentHomePage > 0) {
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
            // Top area: Edit bar (when editing) + Widget Stack + Custom Stickers
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.isEditingHome) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AssistChip(
                                onClick = { showAddAppDialog = true },
                                label = { Text(strings.addApp) },
                                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                            )
                            AssistChip(
                                onClick = { showAddStickerDialog = true },
                                label = { Text(strings.addSticker) },
                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }
                            )
                            AssistChip(
                                onClick = { onNavigate(LauncherDestination.WIDGETS) },
                                label = { Text(strings.addWidget) },
                                leadingIcon = { Icon(Icons.Rounded.Widgets, contentDescription = null) }
                            )
                            AssistChip(
                                onClick = onAddPage,
                                label = { Text(strings.addPage) }
                            )
                            if (settings.homePageCount > 1) {
                                AssistChip(
                                    onClick = onRemovePage,
                                    label = { Text(strings.removePage) }
                                )
                            }
                            AssistChip(
                                onClick = onToggleImmersive,
                                label = { Text(strings.immersiveMode) },
                                leadingIcon = { Icon(Icons.Rounded.Fullscreen, contentDescription = null) }
                            )
                            AssistChip(
                                onClick = { showShareDialog = true },
                                label = { Text(strings.shareLayout) },
                                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) }
                            )
                            Button(onClick = { onToggleEdit(false) }) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.doneEditing)
                            }
                        }
                    }
                }

                // Active Widget Stack on primary home page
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

                // Custom Stickers strip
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

            // Bottom Thumb Zone: Pinned apps grid + Page dots + One-handed Action Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // One-handed bias alignment wrapper
                val horizontalPaddingStart = if (settings.handednessBias == HandednessBias.RIGHT_HANDED) 24.dp else 0.dp
                val horizontalPaddingEnd = if (settings.handednessBias == HandednessBias.LEFT_HANDED) 24.dp else 0.dp

                LazyVerticalGrid(
                    columns = GridCells.Fixed(settings.gridColumns.coerceIn(3, 6)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = horizontalPaddingStart, end = horizontalPaddingEnd)
                        .height(if (pageShortcuts.size > settings.gridColumns) 186.dp else 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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

                // Page indicators
                if (settings.homePageCount > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(settings.homePageCount) { idx ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (idx == state.currentHomePage) 9.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == state.currentHomePage) MaterialTheme.colorScheme.primary
                                        else Color.White.copy(alpha = 0.45f)
                                    )
                                    .clickable { onSelectPage(idx) }
                            )
                        }
                    }
                }

                // Ergonomic Bottom Search & Navigation Bar (always within thumb reach)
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

    if (showAddAppDialog) {
        AlertDialog(
            onDismissRequest = { showAddAppDialog = false },
            title = { Text(strings.addApp) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(state.installedApps.filter { it.packageName !in state.persisted.hiddenPackages }, key = { it.id }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPinApp(app)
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
