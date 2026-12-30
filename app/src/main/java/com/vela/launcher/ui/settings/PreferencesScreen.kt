package com.vela.launcher.ui.settings

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vela.launcher.BuildConfig
import com.vela.launcher.data.BuiltInWallpaperStyle
import com.vela.launcher.domain.engine.ThemeEngine
import com.vela.launcher.domain.model.FontChoice
import com.vela.launcher.domain.model.GestureAction
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HandednessBias
import com.vela.launcher.domain.model.IconShape
import com.vela.launcher.domain.model.LauncherSettings
import com.vela.launcher.domain.model.ThemePreset
import com.vela.launcher.domain.model.ThemeSettings
import com.vela.launcher.domain.model.WebSearchEngine
import com.vela.launcher.ui.LauncherDestination
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.i18n.VelaLocal
import com.vela.launcher.ui.i18n.localizedCategoryName
import com.vela.launcher.ui.i18n.localizedGestureAction
import com.vela.launcher.ui.i18n.localizedGestureTrigger

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreferencesScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onNavigate: (LauncherDestination) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onUpdateTheme: ((ThemeSettings) -> ThemeSettings) -> Unit,
    onToggleCategoryVisibility: (String) -> Unit,
    onAddCustomCategory: (String) -> Unit,
    onResetAutoCategorization: () -> Unit,
    onResetPin: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onUpdateGesture: (GestureTrigger, GestureAction) -> Unit,
    onTestGestureAction: (GestureAction) -> Unit,
    onBindHotkey: (String, Int, GestureAction) -> Unit,
    onPickWallpaper: () -> Unit,
    onApplyBuiltInWallpaper: (BuiltInWallpaperStyle) -> Unit,
    onBackupWallpaper: () -> Unit,
    onRestoreWallpaper: () -> Unit,
    onRefreshWallpaperColors: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onConfirmRestore: () -> Unit,
    onDismissRestorePreview: () -> Unit
) {
    val strings = VelaLocal.strings
    val settings = state.persisted.settings
    val palette = ThemeEngine.resolvePalette(settings.theme)

    var newCategoryName by remember { mutableStateOf("") }
    var gestureEditTrigger by remember { mutableStateOf<GestureTrigger?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(palette.surfaceArgb).copy(alpha = 0.96f))
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
            }
            Text(strings.settings, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Global Appearance
            item {
                SectionCard(title = if (strings.isArabic) "1. المظهر العام" else "1. Global Appearance") {
                    Text(if (strings.isArabic) "الثيم" else "Theme Preset", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThemePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = settings.theme.preset == preset,
                                onClick = { onUpdateTheme { it.copy(preset = preset) } },
                                label = { Text(preset.name.replace('_', ' ')) }
                            )
                        }
                    }

                    SwitchRow(
                        label = if (strings.isArabic) "تكييف الألوان مع الخلفية" else "Adapt colors to wallpaper",
                        checked = settings.theme.adaptToWallpaper,
                        onCheckedChange = { v -> onUpdateTheme { it.copy(adaptToWallpaper = v) } }
                    )
                    SwitchRow(
                        label = if (strings.isArabic) "إضاءة حواف Liquid Glass" else "Liquid Glass edge glow",
                        checked = settings.theme.liquidGlassEdgeGlow,
                        onCheckedChange = { v -> onUpdateTheme { it.copy(liquidGlassEdgeGlow = v) } }
                    )
                    SwitchRow(
                        label = if (strings.isArabic) "تأثير المطر" else "Ambient rain effect",
                        checked = settings.theme.ambientRainEffect,
                        onCheckedChange = { v -> onUpdateTheme { it.copy(ambientRainEffect = v) } }
                    )
                    SwitchRow(
                        label = if (strings.isArabic) "تقليل الحركة" else "Reduce motion",
                        checked = settings.theme.reduceMotion,
                        onCheckedChange = { v -> onUpdateTheme { it.copy(reduceMotion = v) } }
                    )

                    Text(if (strings.isArabic) "الخط" else "Font", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FontChoice.entries.forEach { font ->
                            FilterChip(
                                selected = settings.theme.fontChoice == font,
                                onClick = { onUpdateTheme { it.copy(fontChoice = font) } },
                                label = { Text(font.name.replace('_', ' ')) }
                            )
                        }
                    }

                    Text(if (strings.isArabic) "شكل الأيقونات" else "Icon Shape", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconShape.entries.forEach { shape ->
                            FilterChip(
                                selected = settings.theme.iconShape == shape,
                                onClick = { onUpdateTheme { it.copy(iconShape = shape) } },
                                label = { Text(shape.name.replace('_', ' ')) }
                            )
                        }
                    }

                    Text(if (strings.isArabic) "حزم الأيقونات المثبتة" else "Installed Icon Packs", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = settings.theme.iconPackPackage == null,
                            onClick = { onUpdateTheme { it.copy(iconPackPackage = null) } },
                            label = { Text(if (strings.isArabic) "الافتراضية" else "System Default") }
                        )
                        state.availableIconPacks.forEach { pack ->
                            FilterChip(
                                selected = settings.theme.iconPackPackage == pack.packageName,
                                onClick = { onUpdateTheme { it.copy(iconPackPackage = pack.packageName) } },
                                label = { Text(pack.label) }
                            )
                        }
                    }

                    Text(if (strings.isArabic) "اللغة" else "Language", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("system" to "System", "en" to "English", "ar" to "العربية").forEach { (tag, label) ->
                            FilterChip(
                                selected = settings.preferredLanguageTag == tag,
                                onClick = { onUpdateSettings { it.copy(preferredLanguageTag = tag) } },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // 2. Home Page
            item {
                SectionCard(title = if (strings.isArabic) "2. الشاشة الرئيسية" else "2. Home Page") {
                    Text("${if (strings.isArabic) "أعمدة الشبكة" else "Grid Columns"}: ${settings.gridColumns}")
                    Slider(
                        value = settings.gridColumns.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(gridColumns = v.toInt().coerceIn(3, 6)) } },
                        valueRange = 3f..6f,
                        steps = 2
                    )
                    Text("${if (strings.isArabic) "حجم الأيقونات" else "Icon Size"}: ${settings.theme.iconSizeDp}dp")
                    Slider(
                        value = settings.theme.iconSizeDp.toFloat(),
                        onValueChange = { v -> onUpdateTheme { it.copy(iconSizeDp = v.toInt().coerceIn(40, 72)) } },
                        valueRange = 40f..72f
                    )
                    Text(if (strings.isArabic) "انحياز اليد الواحدة" else "One-Handed Bias", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HandednessBias.entries.forEach { bias ->
                            FilterChip(
                                selected = settings.handednessBias == bias,
                                onClick = { onUpdateSettings { it.copy(handednessBias = bias) } },
                                label = { Text(bias.name) }
                            )
                        }
                    }
                    SwitchRow(
                        label = strings.immersiveMode,
                        checked = settings.immersiveMode,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(immersiveMode = v) } }
                    )
                    SwitchRow(
                        label = if (strings.isArabic) "مؤشرات الإشعارات على الأيقونات" else "Notification badges on icons",
                        checked = settings.showNotificationDots,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showNotificationDots = v) } }
                    )
                }
            }

            // 3. App Page
            item {
                SectionCard(title = if (strings.isArabic) "3. صفحة التطبيقات" else "3. App Page") {
                    SwitchRow(
                        label = if (strings.isArabic) "تصنيف تلقائي للتطبيقات" else "Auto-categorize apps",
                        checked = settings.autoCategorizeEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoCategorizeEnabled = v) } }
                    )
                    SwitchRow(
                        label = if (strings.isArabic) "شريط الفهرس الأبجدي" else "Alphabetical index scrubber",
                        checked = settings.showAlphabeticalIndex,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showAlphabeticalIndex = v) } }
                    )
                    OutlinedButton(onClick = onResetAutoCategorization, modifier = Modifier.fillMaxWidth()) {
                        Text(if (strings.isArabic) "إعادة التصنيف التلقائي للكل" else "Re-run auto-categorization")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            label = { Text(if (strings.isArabic) "فئة مخصصة" else "Custom category") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            onAddCustomCategory(newCategoryName)
                            newCategoryName = ""
                        }) {
                            Text(if (strings.isArabic) "إضافة" else "Add")
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.persisted.categoryConfigs.forEach { cat ->
                            FilterChip(
                                selected = cat.isVisible,
                                onClick = { onToggleCategoryVisibility(cat.id) },
                                label = { Text(localizedCategoryName(cat, strings.isArabic)) }
                            )
                        }
                    }
                }
            }

            // 4. Search
            item {
                SectionCard(title = if (strings.isArabic) "4. البحث الذكي" else "4. Search") {
                    Text(if (strings.isArabic) "محرك البحث" else "Web Search Engine", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WebSearchEngine.entries.forEach { eng ->
                            FilterChip(
                                selected = settings.webSearchEngine == eng,
                                onClick = { onUpdateSettings { it.copy(webSearchEngine = eng) } },
                                label = { Text(eng.label) }
                            )
                        }
                    }
                    SwitchRow(
                        label = if (strings.isArabic) "إظهار جهات الاتصال في البحث" else "Include contacts in search",
                        checked = settings.searchContactsEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(searchContactsEnabled = v) } }
                    )
                    SwitchRow(
                        label = if (strings.isArabic) "حفظ سجل البحث محلياً" else "Save local search history",
                        checked = settings.searchHistoryEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(searchHistoryEnabled = v) } }
                    )
                    TextButton(onClick = onClearSearchHistory) {
                        Text(if (strings.isArabic) "مسح سجل البحث" else "Clear search history")
                    }
                }
            }

            // 5. Widgets & 6. News
            item {
                SectionCard(title = if (strings.isArabic) "5 و6. الأدوات والأخبار" else "5 & 6. Widgets & News") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onNavigate(LauncherDestination.WIDGETS) }, modifier = Modifier.weight(1f)) {
                            Text(strings.widgets)
                        }
                        OutlinedButton(onClick = { onNavigate(LauncherDestination.NEWS) }, modifier = Modifier.weight(1f)) {
                            Text(strings.news)
                        }
                    }
                    SwitchRow(
                        label = if (strings.isArabic) "عرض صور الأخبار" else "Show article thumbnails",
                        checked = settings.newsShowImages,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(newsShowImages = v) } }
                    )
                }
            }

            // 7. Gestures & Hotkeys
            item {
                SectionCard(title = if (strings.isArabic) "7. الإيماءات والاختصارات" else "7. Gestures & Hotkeys") {
                    state.persisted.gestures.forEach { binding ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { gestureEditTrigger = binding.trigger }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(localizedGestureTrigger(binding.trigger, strings.isArabic), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = localizedGestureAction(binding.action, strings.isArabic),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            TextButton(onClick = { onTestGestureAction(binding.action) }) {
                                Text(if (strings.isArabic) "اختبار" else "Test")
                            }
                        }
                    }
                    Text(if (strings.isArabic) "اختصار لوحة المفاتيح السريع (زر القائمة/البحث)" else "Quick Hardware Hotkey Presets", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AssistChip(
                            onClick = { onBindHotkey("F1", KeyEvent.KEYCODE_F1, GestureAction.OPEN_SEARCH) },
                            label = { Text("F1 → Search") }
                        )
                        AssistChip(
                            onClick = { onBindHotkey("F2", KeyEvent.KEYCODE_F2, GestureAction.OPEN_APP_DRAWER) },
                            label = { Text("F2 → Apps") }
                        )
                    }
                }
            }

            // 8. Wallpaper
            item {
                SectionCard(title = if (strings.isArabic) "8. الخلفيات" else "8. Wallpaper") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BuiltInWallpaperStyle.entries.forEach { style ->
                            AssistChip(
                                onClick = { onApplyBuiltInWallpaper(style) },
                                label = { Text(if (strings.isArabic) style.titleAr else style.titleEn) }
                            )
                        }
                    }
                    Button(onClick = onPickWallpaper, modifier = Modifier.fillMaxWidth()) {
                        Text(if (strings.isArabic) "اختيار صورة من الجهاز" else "Choose Image Wallpaper")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onBackupWallpaper, modifier = Modifier.weight(1f)) {
                            Text(strings.backupWallpaper)
                        }
                        OutlinedButton(
                            onClick = onRestoreWallpaper,
                            enabled = state.hasWallpaperBackup,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.restoreWallpaper)
                        }
                    }
                    TextButton(onClick = onRefreshWallpaperColors) {
                        Text(if (strings.isArabic) "إعادة استخراج ألوان الخلفية" else "Re-extract wallpaper colors")
                    }
                }
            }

            // 9. Privacy & Security
            item {
                SectionCard(title = if (strings.isArabic) "9. الخصوصية والأمان" else "9. Privacy & Security") {
                    PermissionRow(
                        title = if (strings.isArabic) "جهات الاتصال (بحث الأشخاص)" else "Contacts (People search)",
                        granted = state.hasContactsPermission,
                        onAction = onRequestContactsPermission
                    )
                    PermissionRow(
                        title = if (strings.isArabic) "وصول الإشعارات (نقاط الأيقونات)" else "Notification Access (Icon badges)",
                        granted = state.hasNotificationPermission,
                        onAction = onOpenNotificationSettings
                    )
                    PermissionRow(
                        title = if (strings.isArabic) "إمكانية الوصول (قفل الشاشة/الإشعارات)" else "Accessibility (Lock screen / Shade)",
                        granted = state.hasAccessibilityEnabled,
                        onAction = onOpenAccessibilitySettings
                    )
                    if (state.persisted.pinConfig.isSet) {
                        OutlinedButton(onClick = onResetPin, modifier = Modifier.fillMaxWidth()) {
                            Text(strings.pinResetAction)
                        }
                    }
                    Text(
                        text = if (strings.isArabic) {
                            "ملاحظة: إخفاء التطبيقات برمز PIN يحمي ظهورها داخل اللانشر فقط ولا يستبدل Private Space في Android."
                        } else {
                            "Note: Hiding apps with a PIN restricts visibility inside Vela Launcher only and does not replace OS Private Space."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 10. Backup & Restore
            item {
                SectionCard(title = if (strings.isArabic) "10. النسخ الاحتياطي والاستعادة" else "10. Backup & Restore") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                            Text(strings.exportBackup)
                        }
                        OutlinedButton(onClick = onImportBackup, modifier = Modifier.weight(1f)) {
                            Text(strings.importBackup)
                        }
                    }
                }
            }

            // 11. About & Support
            item {
                SectionCard(title = if (strings.isArabic) "11. حول التطبيق والدعم" else "11. About & Support") {
                    Text("${strings.appName} v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (state.isDefaultLauncher) {
                            if (strings.isArabic) "الحالة: معيّن كـ Launcher افتراضي" else "Status: Active Default Launcher"
                        } else {
                            if (strings.isArabic) "الحالة: ليس التطبيق الافتراضي بعد" else "Status: Not default launcher"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!state.isDefaultLauncher) {
                        Button(onClick = onRequestDefaultLauncher, modifier = Modifier.fillMaxWidth()) {
                            Text(strings.setDefaultHome)
                        }
                    }
                }
            }
        }
    }

    gestureEditTrigger?.let { trigger ->
        AlertDialog(
            onDismissRequest = { gestureEditTrigger = null },
            title = { Text(localizedGestureTrigger(trigger, strings.isArabic)) },
            text = {
                Column {
                    GestureAction.entries.forEach { action ->
                        TextButton(
                            onClick = {
                                onUpdateGesture(trigger, action)
                                gestureEditTrigger = null
                            }
                        ) {
                            Text(localizedGestureAction(action, strings.isArabic))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { gestureEditTrigger = null }) { Text(strings.cancel) }
            }
        )
    }

    state.pendingBackupPreview?.let { preview ->
        AlertDialog(
            onDismissRequest = onDismissRestorePreview,
            title = { Text(strings.importBackup) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (strings.isArabic) {
                            "اختصارات صالحة: ${preview.validShortcutCount} • ملصقات: ${preview.stickerCount} • RSS: ${preview.rssCount}"
                        } else {
                            "Valid shortcuts: ${preview.validShortcutCount} • Stickers: ${preview.stickerCount} • RSS: ${preview.rssCount}"
                        }
                    )
                    if (preview.missingPackages.isNotEmpty()) {
                        Text(
                            text = if (strings.isArabic) {
                                "تم تجاهل ${preview.missingPackages.size} تطبيقاً غير مثبت حالياً."
                            } else {
                                "${preview.missingPackages.size} uninstalled apps will be skipped."
                            },
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirmRestore) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestorePreview) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    onAction: () -> Unit
) {
    val strings = VelaLocal.strings
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (granted) {
                    if (strings.isArabic) "ممنوح" else "Granted"
                } else {
                    if (strings.isArabic) "غير ممنوح" else "Not granted"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onAction) {
            Text(if (strings.isArabic) "إدارة" else "Manage")
        }
    }
}
