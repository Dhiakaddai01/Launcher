package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.ContactResult
import com.vela.launcher.domain.model.HomeFolder
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.domain.model.WebSearchEngine
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

enum class QuickActionType {
    ADD_CONTACT,
    OPEN_SYSTEM_SETTINGS,
    OPEN_WIFI_SETTINGS,
    OPEN_LAUNCHER_SETTINGS,
    OPEN_WIDGETS_PANEL,
    OPEN_NEWS_READER
}

data class QuickActionResult(
    val type: QuickActionType,
    val titleEn: String,
    val titleAr: String
)

data class SettingSearchHit(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val keywords: String
)

data class SmartSearchOutput(
    val query: String,
    val mathResult: MathEvaluator.EvalResult,
    val unitConversion: UnitConverter.ConversionResult?,
    val apps: List<InstalledApp>,
    val folders: List<HomeFolder>,
    val contacts: List<ContactResult>,
    val settingHits: List<SettingSearchHit>,
    val quickActions: List<QuickActionResult>,
    val webSearchUrl: String?
)

/**
 * Unified local & web search engine with Arabic + English normalization,
 * custom app aliases, folders, launcher settings, inline math, unit conversion, and contacts.
 */
object SearchEngine {

    private val allQuickActions = listOf(
        QuickActionResult(QuickActionType.ADD_CONTACT, "Add new contact", "إضافة جهة اتصال جديدة"),
        QuickActionResult(QuickActionType.OPEN_SYSTEM_SETTINGS, "Open Android settings", "فتح إعدادات النظام"),
        QuickActionResult(QuickActionType.OPEN_WIFI_SETTINGS, "Wi-Fi settings", "إعدادات الواي فاي"),
        QuickActionResult(QuickActionType.OPEN_LAUNCHER_SETTINGS, "Launcher preferences", "إعدادات اللانشر"),
        QuickActionResult(QuickActionType.OPEN_WIDGETS_PANEL, "Add widgets & stacks", "إضافة أدوات ومجموعات"),
        QuickActionResult(QuickActionType.OPEN_NEWS_READER, "Open news reader", "فتح قارئ الأخبار")
    )

    private val searchableSettings = listOf(
        SettingSearchHit("theme", "Theme & Colors", "السمات والألوان", "theme dark light colors palette liquid glass rain font"),
        SettingSearchHit("home", "Home Mode & Grid", "نمط الشاشة الرئيسية والشبكة", "home grid minimal tiles dashboard dock columns labels"),
        SettingSearchHit("drawer", "App Page & Categories", "صفحة التطبيقات والفئات", "drawer sort category alphabetical list hidden"),
        SettingSearchHit("gestures", "Gestures & Hotkeys", "الإيماءات والاختصارات", "gesture swipe double tap hotkey keyboard"),
        SettingSearchHit("wallpaper", "Wallpaper & Backup", "الخلفيات والنسخ الاحتياطي", "wallpaper image backup restore"),
        SettingSearchHit("privacy", "Privacy, PIN & Permissions", "الخصوصية ورمز PIN والأذونات", "pin lock contacts accessibility notification"),
        SettingSearchHit("backup", "Backup & Restore JSON", "النسخ الاحتياطي والاستعادة", "backup export import json"),
        SettingSearchHit("profiles", "Profiles & Modes", "الملفات الشخصية والأوضاع", "profile work focus gaming study travel")
    )

    fun search(
        query: String,
        installedApps: List<InstalledApp>,
        hiddenPackages: Set<String>,
        contacts: List<ContactResult>,
        webEngine: WebSearchEngine,
        folders: List<HomeFolder> = emptyList(),
        appAliases: Map<String, String> = emptyMap(),
        enableUnitConversion: Boolean = true
    ): SmartSearchOutput {
        val trimmed = query.trim()
        val visibleApps = installedApps.filter { it.packageName !in hiddenPackages }

        if (trimmed.isEmpty()) {
            return SmartSearchOutput(
                query = "",
                mathResult = MathEvaluator.EvalResult.NotAMathExpression,
                unitConversion = null,
                apps = emptyList(),
                folders = emptyList(),
                contacts = emptyList(),
                settingHits = emptyList(),
                quickActions = allQuickActions.take(4),
                webSearchUrl = null
            )
        }

        val normalizedQuery = normalizeForSearch(trimmed)
        val mathResult = MathEvaluator.evaluateIfExpression(trimmed)
        val unitConversion = if (enableUnitConversion) UnitConverter.convertIfMatch(trimmed) else null

        val scoredApps = visibleApps
            .mapNotNull { app ->
                val alias = appAliases[app.packageName].orEmpty()
                val labelScore = scoreTextMatch(normalizeForSearch(app.label), normalizedQuery, normalizeForSearch(app.packageName))
                val aliasScore = if (alias.isNotBlank()) scoreTextMatch(normalizeForSearch(alias), normalizedQuery, "") else 0
                val best = maxOf(labelScore, aliasScore)
                if (best > 0) app to best else null
            }
            .sortedWith(compareByDescending<Pair<InstalledApp, Int>> { it.second }.thenBy { it.first.label.lowercase() })
            .map { it.first }

        val matchedFolders = folders.filter {
            normalizeForSearch(it.name).contains(normalizedQuery)
        }

        val matchedContacts = contacts.filter { contact ->
            val normName = normalizeForSearch(contact.displayName)
            normName.contains(normalizedQuery) ||
                (contact.phoneNumber?.contains(trimmed) == true) ||
                (contact.email?.lowercase()?.contains(normalizedQuery) == true)
        }.take(8)

        val matchedSettings = searchableSettings.filter { hit ->
            normalizeForSearch(hit.titleEn).contains(normalizedQuery) ||
                normalizeForSearch(hit.titleAr).contains(normalizedQuery) ||
                hit.keywords.contains(normalizedQuery)
        }.take(4)

        val matchedActions = allQuickActions.filter { action ->
            normalizeForSearch(action.titleEn).contains(normalizedQuery) ||
                normalizeForSearch(action.titleAr).contains(normalizedQuery)
        }

        val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
        val webUrl = webEngine.queryUrlTemplate.replace("%s", encoded)

        return SmartSearchOutput(
            query = trimmed,
            mathResult = mathResult,
            unitConversion = unitConversion,
            apps = scoredApps,
            folders = matchedFolders,
            contacts = matchedContacts,
            settingHits = matchedSettings,
            quickActions = matchedActions,
            webSearchUrl = webUrl
        )
    }

    internal fun scoreTextMatch(labelNorm: String, queryNorm: String, packageNorm: String): Int {
        if (queryNorm.isEmpty()) return 0
        return when {
            labelNorm == queryNorm -> 100
            labelNorm.startsWith(queryNorm) -> 80
            labelNorm.split(' ', '-', '_').any { it.startsWith(queryNorm) } -> 65
            labelNorm.contains(queryNorm) -> 45
            isSubsequence(queryNorm, labelNorm) -> 25
            packageNorm.isNotEmpty() && packageNorm.contains(queryNorm) -> 15
            else -> 0
        }
    }

    internal fun normalizeForSearch(input: String): String {
        return input.trim().lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        if (needle.length < 2) return false
        var i = 0
        for (c in haystack) {
            if (i < needle.length && c == needle[i]) i++
        }
        return i == needle.length
    }
}
