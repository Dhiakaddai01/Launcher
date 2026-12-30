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
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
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
import com.vela.launcher.domain.model.AppSortMode
import com.vela.launcher.domain.model.DrawerLayoutMode
import com.vela.launcher.domain.model.FontChoice
import com.vela.launcher.domain.model.GestureAction
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HandednessBias
import com.vela.launcher.domain.model.HomeLayoutMode
import com.vela.launcher.domain.model.IconShape
import com.vela.launcher.domain.model.LauncherSettings
import com.vela.launcher.domain.model.PageTransitionStyle
import com.vela.launcher.domain.model.ProfilePresetType
import com.vela.launcher.domain.model.ThemePreset
import com.vela.launcher.domain.model.ThemeSettings
import com.vela.launcher.domain.model.WebSearchEngine
import com.vela.launcher.ui.LauncherDestination
import com.vela.launcher.ui.LauncherUiState
import com.vela.launcher.ui.components.PinDialog
import com.vela.launcher.ui.i18n.VelaLocal
import com.vela.launcher.ui.i18n.localizedCategoryName
import com.vela.launcher.ui.i18n.localizedDrawerLayout
import com.vela.launcher.ui.i18n.localizedGestureAction
import com.vela.launcher.ui.i18n.localizedGestureTrigger
import com.vela.launcher.ui.i18n.localizedHomeMode
import com.vela.launcher.ui.i18n.localizedSortMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreferencesScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onNavigate: (LauncherDestination) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onUpdateTheme: ((ThemeSettings) -> ThemeSettings) -> Unit,
    onSwitchProfile: (String) -> Unit,
    onCreateProfile: (String, ProfilePresetType, HomeLayoutMode, ThemePreset) -> Unit,
    onToggleCategoryVisibility: (String) -> Unit,
    onAddCustomCategory: (String) -> Unit,
    onResetAutoCategorization: () -> Unit,
    onClearUsageHistory: () -> Unit,
    onRunLayoutAudit: () -> Unit,
    onRepairLayout: () -> Unit,
    onDismissAudit: () -> Unit,
    onCreatePin: (String) -> Unit,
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
    onDismissRestorePreview: () -> Unit,
    onResetAllPreferences: () -> Unit
) {
    val strings = VelaLocal.strings
    val settings = state.persisted.settings
    val palette = ThemeEngine.resolvePalette(settings.theme)

    var settingsQuery by remember { mutableStateOf("") }
    var newCategoryName by remember { mutableStateOf("") }
    var gestureEditTrigger by remember { mutableStateOf<GestureTrigger?>(null) }
    var showCreateProfileDialog by remember { mutableStateOf(false) }
    var showCreatePinForSettings by remember { mutableStateOf(false) }
    var showResetAllConfirm by remember { mutableStateOf(false) }

    fun matchesSection(keywords: String): Boolean {
        val q = settingsQuery.trim().lowercase()
        return q.isEmpty() || keywords.lowercase().contains(q)
    }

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

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = settingsQuery,
            onValueChange = { settingsQuery = it },
            placeholder = { Text(strings.settingsSearchPlaceholder) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (settingsQuery.isNotEmpty()) {
                    IconButton(onClick = { settingsQuery = "" }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (matchesSection("profile mode work focus gaming minimal tiles dashboard ملف شخصي أوضاع عمل تركيز")) {
                item {
                    SectionCard(title = if (strings.isArabic) "الملفات الشخصية والأوضاع" else "Profiles & Modes") {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.persisted.profiles.forEach { profile ->
                                FilterChip(
                                    selected = settings.activeProfileId == profile.id,
                                    onClick = { onSwitchProfile(profile.id) },
                                    label = { Text(profile.name) }
                                )
                            }
                            AssistChip(
                                onClick = { showCreateProfileDialog = true },
                                label = { Text(if (strings.isArabic) "+ ملف جديد" else "+ New Profile") }
                            )
                        }
                    }
                }
            }

            if (matchesSection("appearance theme preset dark light monochrome icon pack font language liquid glass rain motion المظهر السمة الخط أيقونات أحادي اللغة")) {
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
                            label = if (strings.isArabic) "أيقونات أحادية اللون" else "Monochrome icons",
                            checked = settings.theme.monochromeIcons,
                            onCheckedChange = { v -> onUpdateTheme { it.copy(monochromeIcons = v) } }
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
            }

            if (matchesSection("home layout minimal tiles dashboard dock grid columns labels transition lock circular hijri clock tasks countdowns audit الرئيسية شبكة شريط لوحة")) {
                item {
                    SectionCard(title = if (strings.isArabic) "2. الشاشة الرئيسية والـ Dock ولوحة المعلومات" else "2. Home Layout, Dock & Dashboard") {
                        Text(if (strings.isArabic) "نمط الشاشة الرئيسية" else "Home Layout Mode", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HomeLayoutMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.homeLayoutMode == mode,
                                    onClick = { onUpdateSettings { it.copy(homeLayoutMode = mode) } },
                                    label = { Text(localizedHomeMode(mode, strings.isArabic)) }
                                )
                            }
                        }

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
                        Text("${if (strings.isArabic) "حجم نص الأيقونة" else "Label Size"}: ${settings.theme.labelSizeSp}sp")
                        Slider(
                            value = settings.theme.labelSizeSp.toFloat(),
                            onValueChange = { v -> onUpdateTheme { it.copy(labelSizeSp = v.toInt().coerceIn(9, 16)) } },
                            valueRange = 9f..16f
                        )

                        Text(if (strings.isArabic) "تأثير انتقال الصفحات" else "Page Transition", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PageTransitionStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = settings.theme.pageTransitionStyle == style,
                                    onClick = { onUpdateTheme { it.copy(pageTransitionStyle = style) } },
                                    label = { Text(style.name) }
                                )
                            }
                        }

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
                            label = if (strings.isArabic) "إظهار أسماء الأيقونات على الرئيسية" else "Show labels on Home",
                            checked = settings.theme.showHomeLabels,
                            onCheckedChange = { v -> onUpdateTheme { it.copy(showHomeLabels = v) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "إظهار مؤشر الصفحات" else "Show page indicators",
                            checked = settings.showPageIndicators,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(showPageIndicators = v) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "تمرير دائري بين الصفحات" else "Circular page scrolling",
                            checked = settings.circularScrolling,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(circularScrolling = v) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "قفل تخطيط الشاشة الرئيسية" else "Lock Home layout",
                            checked = settings.lockHomeLayout,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(lockHomeLayout = v) } }
                        )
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
                        SwitchRow(
                            label = if (strings.isArabic) "إظهار عدد الإشعارات الرقمي" else "Numeric badge counts",
                            checked = settings.showNotificationCounts,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(showNotificationCounts = v) } }
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(if (strings.isArabic) "إعدادات شريط Dock" else "Dock Settings", style = MaterialTheme.typography.labelLarge)
                        SwitchRow(
                            label = if (strings.isArabic) "تفعيل شريط Dock" else "Enable Dock",
                            checked = settings.dock.enabled,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(dock = it.dock.copy(enabled = v)) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "إظهار الأسماء في الـ Dock" else "Show labels in Dock",
                            checked = settings.dock.showLabels,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(dock = it.dock.copy(showLabels = v)) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "تثبيت الـ Dock بكل الصفحات" else "Fixed Dock across pages",
                            checked = settings.dock.fixedAcrossPages,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(dock = it.dock.copy(fixedAcrossPages = v)) } }
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(if (strings.isArabic) "بطاقات لوحة المعلومات" else "Dashboard Modules", style = MaterialTheme.typography.labelLarge)
                        SwitchRow(
                            label = if (strings.isArabic) "ساعة تناظرية" else "Analog clock dial",
                            checked = settings.dashboard.showAnalogClock,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(dashboard = it.dashboard.copy(showAnalogClock = v)) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "التاريخ الهجري والميلادي" else "Show Hijri + Gregorian date",
                            checked = settings.dashboard.showHijriDate,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(dashboard = it.dashboard.copy(showHijriDate = v)) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "بطاقة حالة الجهاز" else "Device diagnostics card",
                            checked = settings.dashboard.showDeviceStats,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(dashboard = it.dashboard.copy(showDeviceStats = v)) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "إخفاء المهام والملاحظات في اللوحة" else "Hide personal tasks & notes",
                            checked = settings.dashboard.hidePersonalInfo,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(dashboard = it.dashboard.copy(hidePersonalInfo = v)) } }
                        )

                        OutlinedButton(onClick = onRunLayoutAudit, modifier = Modifier.fillMaxWidth()) {
                            Text(strings.auditLayout)
                        }
                    }
                }
            }

            if (matchesSection("drawer apps category sort usage list grid text alphabetical فئات صفحة التطبيقات فرز استخدام قائمة")) {
                item {
                    SectionCard(title = if (strings.isArabic) "3. صفحة التطبيقات والفرز" else "3. App Page & Sorting") {
                        Text(if (strings.isArabic) "طريقة عرض التطبيقات" else "Drawer Layout", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DrawerLayoutMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.drawerLayoutMode == mode,
                                    onClick = { onUpdateSettings { it.copy(drawerLayoutMode = mode) } },
                                    label = { Text(localizedDrawerLayout(mode, strings.isArabic)) }
                                )
                            }
                        }

                        Text(if (strings.isArabic) "ترتيب التطبيقات" else "App Sort Order", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppSortMode.entries.forEach { sort ->
                                FilterChip(
                                    selected = settings.appSortMode == sort,
                                    onClick = { onUpdateSettings { it.copy(appSortMode = sort) } },
                                    label = { Text(localizedSortMode(sort, strings.isArabic)) }
                                )
                            }
                        }

                        SwitchRow(
                            label = if (strings.isArabic) "إظهار أسماء التطبيقات في الدرج" else "Show labels in App Page",
                            checked = settings.theme.showDrawerLabels,
                            onCheckedChange = { v -> onUpdateTheme { it.copy(showDrawerLabels = v) } }
                        )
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
                        SwitchRow(
                            label = if (strings.isArabic) "تتبع عدد الفتح محلياً للفرز الذكي" else "Track local app launches for sorting",
                            checked = settings.trackAppUsageLocally,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(trackAppUsageLocally = v) } }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onResetAutoCategorization, modifier = Modifier.weight(1f)) {
                                Text(if (strings.isArabic) "إعادة التصنيف" else "Re-categorize")
                            }
                            OutlinedButton(onClick = onClearUsageHistory, modifier = Modifier.weight(1f)) {
                                Text(if (strings.isArabic) "مسح سجل الاستخدام" else "Clear Usage")
                            }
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
            }

            if (matchesSection("search web contacts history unit converter بحث ويب جهات محول وحدات")) {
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
                            label = if (strings.isArabic) "تحويل الوحدات دون إنترنت" else "Offline unit conversion in Search",
                            checked = settings.searchUnitConversionEnabled,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(searchUnitConversionEnabled = v) } }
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
            }

            if (matchesSection("widgets news rss أخبار أدوات")) {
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
            }

            if (matchesSection("gestures hotkeys swipe double tap إيماءات اختصارات سحب نقر")) {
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
                        Text(if (strings.isArabic) "اختصار لوحة المفاتيح السريع" else "Quick Hardware Hotkey Presets", style = MaterialTheme.typography.labelLarge)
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
            }

            if (matchesSection("wallpaper background خلفيات صورة")) {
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
            }

            if (matchesSection("privacy security pin permissions offline contacts notification accessibility خصوصية أمان رمز أذونات دون إنترنت")) {
                item {
                    SectionCard(title = if (strings.isArabic) "9. الخصوصية والأمان" else "9. Privacy & Security") {
                        SwitchRow(
                            label = if (strings.isArabic) "وضع عدم الاتصال (إيقاف جلب الأخبار عبر الشبكة)" else "Offline-only mode (disable RSS network fetches)",
                            checked = settings.offlineOnlyMode,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(offlineOnlyMode = v) } }
                        )
                        SwitchRow(
                            label = if (strings.isArabic) "قفل إعدادات اللانشر برمز PIN" else "Lock Launcher Preferences with PIN",
                            checked = settings.lockSettingsWithPin,
                            onCheckedChange = { v ->
                                if (v && !state.persisted.pinConfig.isSet) {
                                    showCreatePinForSettings = true
                                } else {
                                    onUpdateSettings { it.copy(lockSettingsWithPin = v) }
                                }
                            }
                        )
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
            }

            if (matchesSection("backup restore export import json reset نسخ احتياطي استعادة تصدير استيراد إعادة ضبط")) {
                item {
                    SectionCard(title = if (strings.isArabic) "10. النسخ الاحتياطي وإعادة الضبط" else "10. Backup, Restore & Reset") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                                Text(strings.exportBackup)
                            }
                            OutlinedButton(onClick = onImportBackup, modifier = Modifier.weight(1f)) {
                                Text(strings.importBackup)
                            }
                        }
                        OutlinedButton(
                            onClick = { showResetAllConfirm = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.resetAllPrefs, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            if (matchesSection("about version default launcher حول إصدار افتراضي")) {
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
    }

    gestureEditTrigger?.let { trigger ->
        AlertDialog(
            onDismissRequest = { gestureEditTrigger = null },
            title = { Text(localizedGestureTrigger(trigger, strings.isArabic)) },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(GestureAction.entries.size) { idx ->
                        val action = GestureAction.entries[idx]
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

    if (showCreateProfileDialog) {
        var name by remember { mutableStateOf("") }
        var selectedPreset by remember { mutableStateOf(ProfilePresetType.WORK) }
        var selectedMode by remember { mutableStateOf(HomeLayoutMode.STANDARD) }
        AlertDialog(
            onDismissRequest = { showCreateProfileDialog = false },
            title = { Text(if (strings.isArabic) "إنشاء ملف شخصي" else "Create Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (strings.isArabic) "الاسم" else "Profile Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProfilePresetType.entries.forEach { p ->
                            FilterChip(
                                selected = selectedPreset == p,
                                onClick = { selectedPreset = p },
                                label = { Text(p.name) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HomeLayoutMode.entries.forEach { m ->
                            FilterChip(
                                selected = selectedMode == m,
                                onClick = { selectedMode = m },
                                label = { Text(localizedHomeMode(m, strings.isArabic)) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateProfile(name, selectedPreset, selectedMode, settings.theme.preset)
                            showCreateProfileDialog = false
                        }
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateProfileDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showCreatePinForSettings) {
        PinDialog(
            isCreatingNewPin = true,
            errorMessage = state.pinError,
            onDismiss = { showCreatePinForSettings = false },
            onSubmitPin = { pin ->
                onCreatePin(pin)
                onUpdateSettings { it.copy(lockSettingsWithPin = true) }
                showCreatePinForSettings = false
            }
        )
    }

    if (showResetAllConfirm) {
        AlertDialog(
            onDismissRequest = { showResetAllConfirm = false },
            title = { Text(strings.resetAllPrefs) },
            text = {
                Text(
                    if (strings.isArabic) {
                        "سيتم مسح تخطيطك وتفضيلاتك المخصصة والعودة للإعدادات الافتراضية."
                    } else {
                        "This resets all custom layouts, folders, and settings back to defaults."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetAllConfirm = false
                        onResetAllPreferences()
                    }
                ) { Text(strings.confirm, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetAllConfirm = false }) { Text(strings.cancel) }
            }
        )
    }

    state.layoutAuditReport?.let { report ->
        AlertDialog(
            onDismissRequest = onDismissAudit,
            title = { Text(strings.auditLayout) },
            text = {
                Text(
                    if (strings.isArabic) {
                        "اختصارات تالفة: ${report.brokenShortcutIds.size}\nمكررة بنفس الصفحة: ${report.duplicateShortcutIds.size}\nتطبيقات مخفية مثبتة: ${report.hiddenPinnedShortcutIds.size}\nمجلدات فارغة: ${report.emptyFolderIds.size}"
                    } else {
                        "Broken shortcuts: ${report.brokenShortcutIds.size}\nDuplicates on page: ${report.duplicateShortcutIds.size}\nHidden apps pinned: ${report.hiddenPinnedShortcutIds.size}\nEmpty folders: ${report.emptyFolderIds.size}"
                    }
                )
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

    state.pendingBackupPreview?.let { preview ->
        AlertDialog(
            onDismissRequest = onDismissRestorePreview,
            title = { Text(strings.importBackup) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (strings.isArabic) {
                            "اختصارات صالحة: ${preview.validShortcutCount} • مجلدات: ${preview.folderCount} • ملصقات: ${preview.stickerCount} • RSS: ${preview.rssCount}"
                        } else {
                            "Valid shortcuts: ${preview.validShortcutCount} • Folders: ${preview.folderCount} • Stickers: ${preview.stickerCount} • RSS: ${preview.rssCount}"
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
