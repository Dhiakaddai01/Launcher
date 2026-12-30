package com.vela.launcher.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import com.vela.launcher.domain.model.AppCategory
import com.vela.launcher.domain.model.AppSortMode
import com.vela.launcher.domain.model.CategoryConfig
import com.vela.launcher.domain.model.DrawerLayoutMode
import com.vela.launcher.domain.model.GestureAction
import com.vela.launcher.domain.model.GestureTrigger
import com.vela.launcher.domain.model.HomeLayoutMode
import java.util.Locale

data class VelaStrings(
    val isArabic: Boolean,
    val appName: String,
    val home: String,
    val apps: String,
    val search: String,
    val news: String,
    val widgets: String,
    val settings: String,
    val searchPlaceholder: String,
    val settingsSearchPlaceholder: String,
    val noResults: String,
    val noAppsInCategory: String,
    val webSearchPrefix: String,
    val mathResultLabel: String,
    val unitConverterLabel: String,
    val contactsSection: String,
    val appsSection: String,
    val foldersSection: String,
    val settingsSection: String,
    val quickActionsSection: String,
    val contactsPermissionTitle: String,
    val contactsPermissionDesc: String,
    val grantPermission: String,
    val editHome: String,
    val doneEditing: String,
    val addApp: String,
    val addFolder: String,
    val addTile: String,
    val addSticker: String,
    val addWidget: String,
    val addPage: String,
    val removePage: String,
    val undo: String,
    val auditLayout: String,
    val repairLayout: String,
    val setDefaultHome: String,
    val shareLayout: String,
    val immersiveMode: String,
    val openAppInfo: String,
    val openInStore: String,
    val renameLabel: String,
    val pinToHome: String,
    val pinToDock: String,
    val removeFromHome: String,
    val moveCategory: String,
    val hideApp: String,
    val hiddenApps: String,
    val uninstall: String,
    val refresh: String,
    val offlineNotice: String,
    val noNewsTitle: String,
    val noNewsDesc: String,
    val addRssSource: String,
    val backupWallpaper: String,
    val restoreWallpaper: String,
    val exportBackup: String,
    val importBackup: String,
    val pinEnterTitle: String,
    val pinCreateTitle: String,
    val pinResetAction: String,
    val voiceSearch: String,
    val copyValue: String,
    val copiedNotice: String,
    val selectMode: String,
    val createFolderFromSelection: String,
    val tasksTitle: String,
    val countdownsTitle: String,
    val deviceStatsTitle: String,
    val quickNoteTitle: String,
    val newLabelBadge: String,
    val resetAllPrefs: String,
    val cancel: String,
    val confirm: String,
    val retry: String,
    val close: String
)

fun stringsFor(preferredLanguageTag: String): VelaStrings {
    val isAr = when (preferredLanguageTag) {
        "ar" -> true
        "en" -> false
        else -> Locale.getDefault().language == "ar"
    }
    return if (isAr) ArabicStrings else EnglishStrings
}

fun layoutDirectionFor(strings: VelaStrings): LayoutDirection =
    if (strings.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

fun localizedCategoryName(config: CategoryConfig, isArabic: Boolean): String {
    if (!config.customName.isNullOrBlank()) return config.customName
    return when (config.builtInCategory) {
        AppCategory.COMMUNICATION -> if (isArabic) "التواصل" else "Communication"
        AppCategory.INTERNET -> if (isArabic) "الإنترنت" else "Internet"
        AppCategory.GAMES -> if (isArabic) "الألعاب" else "Games"
        AppCategory.MEDIA -> if (isArabic) "الوسائط" else "Media"
        AppCategory.PHOTOS -> if (isArabic) "الصور" else "Photos"
        AppCategory.PRODUCTIVITY -> if (isArabic) "الإنتاجية" else "Productivity"
        AppCategory.SETTINGS -> if (isArabic) "الإعدادات" else "Settings"
        AppCategory.UTILITIES -> if (isArabic) "الأدوات" else "Utilities"
        AppCategory.SHOPPING -> if (isArabic) "التسوق" else "Shopping"
        AppCategory.FINANCE -> if (isArabic) "المال" else "Finance"
        AppCategory.NAVIGATION -> if (isArabic) "الخرائط" else "Navigation"
        AppCategory.LIFESTYLE -> if (isArabic) "نمط الحياة" else "Lifestyle"
        AppCategory.EDUCATION -> if (isArabic) "التعليم" else "Education"
        AppCategory.OTHER, null -> if (isArabic) "أخرى" else "Other"
    }
}

fun localizedGestureTrigger(trigger: GestureTrigger, isArabic: Boolean): String = when (trigger) {
    GestureTrigger.DOUBLE_TAP_HOME -> if (isArabic) "نقر مزدوج على الشاشة" else "Double tap on Home"
    GestureTrigger.SWIPE_UP_HOME -> if (isArabic) "سحب للأعلى" else "Swipe up"
    GestureTrigger.SWIPE_DOWN_HOME -> if (isArabic) "سحب للأسفل" else "Swipe down"
    GestureTrigger.SWIPE_LEFT_HOME -> if (isArabic) "سحب لليسار" else "Swipe left"
    GestureTrigger.SWIPE_RIGHT_HOME -> if (isArabic) "سحب لليمين" else "Swipe right"
    GestureTrigger.LONG_PRESS_HOME -> if (isArabic) "ضغط مطول على مساحة فارغة" else "Long press on empty space"
}

fun localizedGestureAction(action: GestureAction, isArabic: Boolean): String = when (action) {
    GestureAction.NONE -> if (isArabic) "بلا إجراء" else "None"
    GestureAction.OPEN_APP_DRAWER -> if (isArabic) "فتح صفحة التطبيقات" else "Open App Page"
    GestureAction.OPEN_SEARCH -> if (isArabic) "فتح البحث الذكي" else "Open Smart Search"
    GestureAction.OPEN_NEWS -> if (isArabic) "فتح صفحة الأخبار" else "Open News Reader"
    GestureAction.OPEN_WIDGETS -> if (isArabic) "فتح لوحة الأدوات" else "Open Widgets Panel"
    GestureAction.OPEN_SETTINGS -> if (isArabic) "فتح الإعدادات" else "Open Preferences"
    GestureAction.EXPAND_NOTIFICATIONS -> if (isArabic) "إظهار لوحة الإشعارات" else "Expand Notifications"
    GestureAction.LOCK_SCREEN -> if (isArabic) "قفل الشاشة" else "Lock Screen"
    GestureAction.TOGGLE_DOCK -> if (isArabic) "إظهار أو إخفاء شريط Dock" else "Toggle Dock"
    GestureAction.CYCLE_PROFILE -> if (isArabic) "تبديل الملف الشخصي" else "Switch Profile"
}

fun localizedHomeMode(mode: HomeLayoutMode, isArabic: Boolean): String = when (mode) {
    HomeLayoutMode.STANDARD -> if (isArabic) "قياسي" else "Standard"
    HomeLayoutMode.MINIMAL -> if (isArabic) "بسيط (نصي)" else "Minimal"
    HomeLayoutMode.TILES -> if (isArabic) "بلاطات (Tiles)" else "Tiles"
    HomeLayoutMode.DASHBOARD -> if (isArabic) "لوحة معلومات" else "Dashboard"
}

fun localizedDrawerLayout(mode: DrawerLayoutMode, isArabic: Boolean): String = when (mode) {
    DrawerLayoutMode.GRID -> if (isArabic) "شبكة" else "Grid"
    DrawerLayoutMode.VERTICAL_LIST -> if (isArabic) "قائمة عمودية" else "List"
    DrawerLayoutMode.TEXT_ONLY -> if (isArabic) "نص فقط" else "Text Only"
}

fun localizedSortMode(mode: AppSortMode, isArabic: Boolean): String = when (mode) {
    AppSortMode.ALPHABETICAL_ASC -> if (isArabic) "أبجدي (أ-ي)" else "A–Z"
    AppSortMode.ALPHABETICAL_DESC -> if (isArabic) "عكسي (ي-أ)" else "Z–A"
    AppSortMode.MOST_USED -> if (isArabic) "الأكثر استخداماً" else "Most Used"
    AppSortMode.RECENTLY_USED -> if (isArabic) "المستخدمة مؤخراً" else "Recently Used"
    AppSortMode.INSTALL_DATE -> if (isArabic) "الأحدث تثبيتاً" else "Newest Installed"
    AppSortMode.PACKAGE_NAME -> if (isArabic) "اسم الحزمة" else "Package Name"
}

private val EnglishStrings = VelaStrings(
    isArabic = false,
    appName = "Vela Launcher",
    home = "Home",
    apps = "Apps",
    search = "Search",
    news = "News",
    widgets = "Widgets",
    settings = "Preferences",
    searchPlaceholder = "Search apps, folders, contacts, math, units (10 km to mi)...",
    settingsSearchPlaceholder = "Search preferences...",
    noResults = "No matching apps, folders, contacts, or actions found.",
    noAppsInCategory = "No apps in this category yet.",
    webSearchPrefix = "Search web:",
    mathResultLabel = "Calculator",
    unitConverterLabel = "Unit Converter",
    contactsSection = "Contacts",
    appsSection = "Applications",
    foldersSection = "Folders",
    settingsSection = "Preferences",
    quickActionsSection = "Quick Actions",
    contactsPermissionTitle = "Search your contacts",
    contactsPermissionDesc = "Grant Contacts permission only if you want contact names and dial shortcuts inside Smart Search. Your address book stays on-device.",
    grantPermission = "Grant Permission",
    editHome = "Edit Home",
    doneEditing = "Done",
    addApp = "Add App",
    addFolder = "New Folder",
    addTile = "Add Tile",
    addSticker = "Add Sticker",
    addWidget = "Add Widget",
    addPage = "Add Page",
    removePage = "Remove Page",
    undo = "Undo",
    auditLayout = "Audit Layout",
    repairLayout = "Clean & Repair",
    setDefaultHome = "Set as Default Launcher",
    shareLayout = "Share Setup",
    immersiveMode = "Immersive Mode",
    openAppInfo = "App Info",
    openInStore = "View in Store",
    renameLabel = "Custom Label",
    pinToHome = "Pin to Home",
    pinToDock = "Pin to Dock",
    removeFromHome = "Remove from Home",
    moveCategory = "Move Category",
    hideApp = "Hide App",
    hiddenApps = "Hidden Apps",
    uninstall = "Uninstall",
    refresh = "Refresh",
    offlineNotice = "Offline mode — showing cached articles if available.",
    noNewsTitle = "No articles loaded",
    noNewsDesc = "Enable an RSS source or add a valid RSS/Atom feed URL to read articles here.",
    addRssSource = "Add RSS Source",
    backupWallpaper = "Backup Current Wallpaper",
    restoreWallpaper = "Restore Wallpaper Backup",
    exportBackup = "Export Backup JSON",
    importBackup = "Import Backup JSON",
    pinEnterTitle = "Enter PIN to unlock",
    pinCreateTitle = "Create 4–8 digit PIN",
    pinResetAction = "Reset PIN & Unhide",
    voiceSearch = "Voice Search",
    copyValue = "Copy",
    copiedNotice = "Copied to clipboard",
    selectMode = "Select",
    createFolderFromSelection = "Create Folder",
    tasksTitle = "Tasks",
    countdownsTitle = "Countdowns",
    deviceStatsTitle = "Device Diagnostics",
    quickNoteTitle = "Quick Note",
    newLabelBadge = "NEW",
    resetAllPrefs = "Reset All Preferences",
    cancel = "Cancel",
    confirm = "Confirm",
    retry = "Retry",
    close = "Close"
)

private val ArabicStrings = VelaStrings(
    isArabic = true,
    appName = "فيلا لانشر",
    home = "الرئيسية",
    apps = "التطبيقات",
    search = "البحث",
    news = "الأخبار",
    widgets = "الأدوات",
    settings = "الإعدادات",
    searchPlaceholder = "ابحث عن التطبيقات، المجلدات، الجهات، الحساب، أو تحويل الوحدات (10 km to mi)...",
    settingsSearchPlaceholder = "ابحث داخل الإعدادات...",
    noResults = "لا توجد نتائج مطابقة من التطبيقات أو المجلدات أو الجهات.",
    noAppsInCategory = "لا توجد تطبيقات في هذه الفئة حالياً.",
    webSearchPrefix = "ابحث في الويب:",
    mathResultLabel = "الحاسبة",
    unitConverterLabel = "محول الوحدات",
    contactsSection = "جهات الاتصال",
    appsSection = "التطبيقات",
    foldersSection = "المجلدات",
    settingsSection = "الإعدادات",
    quickActionsSection = "إجراءات سريعة",
    contactsPermissionTitle = "البحث في جهات الاتصال",
    contactsPermissionDesc = "امنح إذن جهات الاتصال فقط إذا أردت ظهور الأسماء واختصارات الاتصال في البحث الذكي. تبقى بياناتك على جهازك.",
    grantPermission = "منح الإذن",
    editHome = "تحرير الشاشة",
    doneEditing = "تم",
    addApp = "إضافة تطبيق",
    addFolder = "مجلد جديد",
    addTile = "إضافة بلاطة",
    addSticker = "إضافة ملصق",
    addWidget = "إضافة أداة",
    addPage = "إضافة صفحة",
    removePage = "حذف الصفحة",
    undo = "تراجع",
    auditLayout = "فحص التخطيط",
    repairLayout = "تنظيف وإصلاح",
    setDefaultHome = "تعيين كـ Launcher افتراضي",
    shareLayout = "مشاركة الشاشة",
    immersiveMode = "الوضع الغامر",
    openAppInfo = "معلومات التطبيق",
    openInStore = "فتح في المتجر",
    renameLabel = "تغيير الاسم",
    pinToHome = "تثبيت على الرئيسية",
    pinToDock = "تثبيت في شريط Dock",
    removeFromHome = "إزالة من الشاشة",
    moveCategory = "نقل إلى فئة",
    hideApp = "إخفاء التطبيق",
    hiddenApps = "التطبيقات المخفية",
    uninstall = "إلغاء التثبيت",
    refresh = "تحديث",
    offlineNotice = "الوضع غير متصل أو بلا إنترنت — يتم عرض النسخة المخزنة إن توفرت.",
    noNewsTitle = "لا توجد مقالات حالياً",
    noNewsDesc = "فعّل أحد مصادر RSS أو أضف رابط خلاصة صالحاً لقراءة الأخبار هنا.",
    addRssSource = "إضافة مصدر RSS",
    backupWallpaper = "نسخ الخلفية الحالية احتياطياً",
    restoreWallpaper = "استعادة الخلفية السابقة",
    exportBackup = "تصدير نسخة احتياطية JSON",
    importBackup = "استيراد نسخة احتياطية JSON",
    pinEnterTitle = "أدخل رمز PIN للفتح",
    pinCreateTitle = "أنشئ رمز PIN من 4 إلى 8 أرقام",
    pinResetAction = "إعادة تعيين PIN وإظهار التطبيقات",
    voiceSearch = "البحث الصوتي",
    copyValue = "نسخ",
    copiedNotice = "تم النسخ للحافظة",
    selectMode = "تحديد",
    createFolderFromSelection = "إنشاء مجلد",
    tasksTitle = "المهام",
    countdownsTitle = "العد التنازلي",
    deviceStatsTitle = "حالة الجهاز",
    quickNoteTitle = "ملاحظة سريعة",
    newLabelBadge = "جديد",
    resetAllPrefs = "إعادة ضبط كافة الإعدادات",
    cancel = "إلغاء",
    confirm = "تأكيد",
    retry = "إعادة المحاولة",
    close = "إغلاق"
)

val LocalVelaStrings = staticCompositionLocalOf { EnglishStrings }

object VelaLocal {
    val strings: VelaStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalVelaStrings.current
}
