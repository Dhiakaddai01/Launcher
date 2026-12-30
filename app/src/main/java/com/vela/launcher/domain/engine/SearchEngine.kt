package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.ContactResult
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

data class SmartSearchOutput(
    val query: String,
    val mathResult: MathEvaluator.EvalResult,
    val apps: List<InstalledApp>,
    val contacts: List<ContactResult>,
    val quickActions: List<QuickActionResult>,
    val webSearchUrl: String?
)

/**
 * Unified local & web search engine with Arabic + English matching and relevance scoring.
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

    fun search(
        query: String,
        installedApps: List<InstalledApp>,
        hiddenPackages: Set<String>,
        contacts: List<ContactResult>,
        webEngine: WebSearchEngine
    ): SmartSearchOutput {
        val trimmed = query.trim()
        val visibleApps = installedApps.filter { it.packageName !in hiddenPackages }

        if (trimmed.isEmpty()) {
            return SmartSearchOutput(
                query = "",
                mathResult = MathEvaluator.EvalResult.NotAMathExpression,
                apps = emptyList(),
                contacts = emptyList(),
                quickActions = allQuickActions.take(4),
                webSearchUrl = null
            )
        }

        val normalizedQuery = normalizeForSearch(trimmed)
        val mathResult = MathEvaluator.evaluateIfExpression(trimmed)

        val scoredApps = visibleApps
            .mapNotNull { app ->
                val score = scoreTextMatch(normalizeForSearch(app.label), normalizedQuery, normalizeForSearch(app.packageName))
                if (score > 0) app to score else null
            }
            .sortedWith(compareByDescending<Pair<InstalledApp, Int>> { it.second }.thenBy { it.first.label.lowercase() })
            .map { it.first }

        val matchedContacts = contacts.filter { contact ->
            val normName = normalizeForSearch(contact.displayName)
            normName.contains(normalizedQuery) ||
                (contact.phoneNumber?.contains(trimmed) == true) ||
                (contact.email?.lowercase()?.contains(normalizedQuery) == true)
        }.take(8)

        val matchedActions = allQuickActions.filter { action ->
            normalizeForSearch(action.titleEn).contains(normalizedQuery) ||
                normalizeForSearch(action.titleAr).contains(normalizedQuery)
        }

        val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
        val webUrl = webEngine.queryUrlTemplate.replace("%s", encoded)

        return SmartSearchOutput(
            query = trimmed,
            mathResult = mathResult,
            apps = scoredApps,
            contacts = matchedContacts,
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
            packageNorm.contains(queryNorm) -> 15
            else -> 0
        }
    }

    internal fun normalizeForSearch(input: String): String {
        // Normalize Arabic Alef/Teh Marbuta/diacritics & lowercase Latin for forgiving matching
        return input.trim().lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "") // Arabic diacritics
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
