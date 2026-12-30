package com.vela.launcher.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import com.vela.launcher.domain.model.AppCategory
import com.vela.launcher.domain.model.CategoryConfig
import com.vela.launcher.domain.model.GestureAction
import com.vela.launcher.domain.model.GestureTrigger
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
    val noResults: String,
    val noAppsInCategory: String,
    val webSearchPrefix: String,
    val mathResultLabel: String,
    val contactsSection: String,
    val appsSection: String,
    val quickActionsSection: String,
    val contactsPermissionTitle: String,
    val contactsPermissionDesc: String,
    val grantPermission: String,
    val editHome: String,
    val doneEditing: String,
    val addApp: String,
    val addSticker: String,
    val addWidget: String,
    val addPage: String,
    val removePage: String,
    val setDefaultHome: String,
    val shareLayout: String,
    val immersiveMode: String,
    val openAppInfo: String,
    val pinToHome: String,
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
    searchPlaceholder = "Search apps, contacts, math (e.g. 24*8), web...",
    noResults = "No matching apps, contacts, or actions found.",
    noAppsInCategory = "No apps in this category yet.",
    webSearchPrefix = "Search web:",
    mathResultLabel = "Calculator",
    contactsSection = "Contacts",
    appsSection = "Applications",
    quickActionsSection = "Quick Actions",
    contactsPermissionTitle = "Search your contacts",
    contactsPermissionDesc = "Grant Contacts permission only if you want contact names and dial shortcuts inside Smart Search. Your address book stays on-device.",
    grantPermission = "Grant Permission",
    editHome = "Edit Home",
    doneEditing = "Done",
    addApp = "Add App",
    addSticker = "Add Sticker",
    addWidget = "Add Widget",
    addPage = "Add Page",
    removePage = "Remove Page",
    setDefaultHome = "Set as Default Launcher",
    shareLayout = "Share Setup",
    immersiveMode = "Immersive Mode",
    openAppInfo = "App Info",
    pinToHome = "Pin to Home",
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
    searchPlaceholder = "ابحث عن التطبيقات، الجهات، الحساب (مثل 24*8)، أو الويب...",
    noResults = "لا توجد نتائج مطابقة من التطبيقات أو الجهات أو الإجراءات.",
    noAppsInCategory = "لا توجد تطبيقات في هذه الفئة حالياً.",
    webSearchPrefix = "ابحث في الويب:",
    mathResultLabel = "الحاسبة",
    contactsSection = "جهات الاتصال",
    appsSection = "التطبيقات",
    quickActionsSection = "إجراءات سريعة",
    contactsPermissionTitle = "البحث في جهات الاتصال",
    contactsPermissionDesc = "امنح إذن جهات الاتصال فقط إذا أردت ظهور الأسماء واختصارات الاتصال في البحث الذكي. تبقى بياناتك على جهازك.",
    grantPermission = "منح الإذن",
    editHome = "تحرير الشاشة",
    doneEditing = "تم",
    addApp = "إضافة تطبيق",
    addSticker = "إضافة ملصق",
    addWidget = "إضافة أداة",
    addPage = "إضافة صفحة",
    removePage = "حذف الصفحة",
    setDefaultHome = "تعيين كـ Launcher افتراضي",
    shareLayout = "مشاركة الشاشة",
    immersiveMode = "الوضع الغامر",
    openAppInfo = "معلومات التطبيق",
    pinToHome = "تثبيت على الرئيسية",
    removeFromHome = "إزالة من الشاشة",
    moveCategory = "نقل إلى فئة",
    hideApp = "إخفاء التطبيق",
    hiddenApps = "التطبيقات المخفية",
    uninstall = "إلغاء التثبيت",
    refresh = "تحديث",
    offlineNotice = "لا يوجد اتصال بالإنترنت — يتم عرض النسخة المخزنة مؤقتاً إن توفرت.",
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
