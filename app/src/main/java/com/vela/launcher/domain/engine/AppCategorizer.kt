package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.AppCategory
import com.vela.launcher.domain.model.CategoryConfig
import com.vela.launcher.domain.model.InstalledApp

/**
 * Classifies installed apps into ergonomic categories using:
 * 1. Manual user overrides (highest priority, preserved across syncs)
 * 2. Exclusion from auto-categorization (falls back to OTHER)
 * 3. Android ApplicationInfo.category (API 26+)
 * 4. Package name & label keyword heuristics (English & Arabic)
 */
object AppCategorizer {

    // Mirrors android.content.pm.ApplicationInfo.CATEGORY_* constants cleanly in pure Kotlin
    const val SYS_CATEGORY_UNDEFINED = -1
    const val SYS_CATEGORY_GAME = 0
    const val SYS_CATEGORY_AUDIO = 1
    const val SYS_CATEGORY_VIDEO = 2
    const val SYS_CATEGORY_IMAGE = 3
    const val SYS_CATEGORY_SOCIAL = 4
    const val SYS_CATEGORY_NEWS = 5
    const val SYS_CATEGORY_MAPS = 6
    const val SYS_CATEGORY_PRODUCTIVITY = 7
    const val SYS_CATEGORY_ACCESSIBILITY = 8

    fun defaultCategoryConfigs(): List<CategoryConfig> =
        AppCategory.entries.map { cat ->
            CategoryConfig(
                id = cat.name,
                builtInCategory = cat,
                customName = null,
                order = cat.defaultOrder,
                isVisible = true
            )
        }

    fun categorize(
        packageName: String,
        label: String,
        systemCategory: Int,
        manualOverrides: Map<String, String> = emptyMap(),
        excludedFromAuto: Set<String> = emptySet(),
        validCategoryIds: Set<String> = AppCategory.entries.map { it.name }.toSet()
    ): String {
        val manual = manualOverrides[packageName]
        if (manual != null && manual in validCategoryIds) {
            return manual
        }
        if (packageName in excludedFromAuto) {
            return AppCategory.OTHER.name
        }

        val fromSystem = when (systemCategory) {
            SYS_CATEGORY_GAME -> AppCategory.GAMES
            SYS_CATEGORY_AUDIO, SYS_CATEGORY_VIDEO -> AppCategory.MEDIA
            SYS_CATEGORY_IMAGE -> AppCategory.PHOTOS
            SYS_CATEGORY_SOCIAL -> AppCategory.COMMUNICATION
            SYS_CATEGORY_NEWS -> AppCategory.INTERNET
            SYS_CATEGORY_MAPS -> AppCategory.NAVIGATION
            SYS_CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
            SYS_CATEGORY_ACCESSIBILITY -> AppCategory.UTILITIES
            else -> null
        }
        if (fromSystem != null) {
            return fromSystem.name
        }

        val pkg = packageName.lowercase()
        val lbl = label.lowercase()

        return when {
            matchesAny(pkg, lbl, "whatsapp", "telegram", "signal", "messenger", "discord", "slack", "dialer", "contacts", "mms", "sms", "phone", "call", "viber", "skype", "اتصال", "رسائل", "تواصل", "واتساب") ->
                AppCategory.COMMUNICATION.name

            matchesAny(pkg, lbl, "chrome", "firefox", "browser", "opera", "brave", "edge", "duckduckgo", "webview", "reddit", "news", "rss", "متصفح", "أخبار") ->
                AppCategory.INTERNET.name

            matchesAny(pkg, lbl, "game", "unity", "unreal", "roblox", "minecraft", "pubg", "chess", "puzzle", "sudoku", "لعبة", "ألعاب") ->
                AppCategory.GAMES.name

            matchesAny(pkg, lbl, "spotify", "music", "youtube", "vlc", "netflix", "podcast", "audio", "radio", "player", "video", "mxplayer", "موسيقى", "فيديو", "صوت") ->
                AppCategory.MEDIA.name

            matchesAny(pkg, lbl, "camera", "gallery", "photos", "lightroom", "snapseed", "pixlr", "canva", "كاميرا", "معرض", "صور") ->
                AppCategory.PHOTOS.name

            matchesAny(pkg, lbl, "docs", "sheets", "slides", "office", "notion", "obsidian", "keep", "notes", "calendar", "drive", "dropbox", "todo", "tasks", "mail", "gmail", "outlook", "ملاحظات", "تقويم", "بريد") ->
                AppCategory.PRODUCTIVITY.name

            matchesAny(pkg, lbl, "settings", "permission", "security", "launcher", "wallpaper", "theme", "إعدادات", "النظام") ->
                AppCategory.SETTINGS.name

            matchesAny(pkg, lbl, "calculator", "clock", "alarm", "compass", "flashlight", "files", "filemanager", "recorder", "scanner", "qr", "vpn", "weather", "طقس", "حاسبة", "ساعة", "ملفات") ->
                AppCategory.UTILITIES.name

            matchesAny(pkg, lbl, "amazon", "ebay", "aliexpress", "noon", "shein", "shop", "store", "market", "تسوق", "متجر") ->
                AppCategory.SHOPPING.name

            matchesAny(pkg, lbl, "bank", "pay", "wallet", "paypal", "wise", "revolut", "crypto", "binance", "finance", "بنك", "محفظة", "مالية") ->
                AppCategory.FINANCE.name

            matchesAny(pkg, lbl, "maps", "waze", "uber", "careem", "bolt", "transit", "gps", "navigation", "خرائط", "توصيل") ->
                AppCategory.NAVIGATION.name

            matchesAny(pkg, lbl, "fitness", "health", "strava", "nike", "sleep", "meditation", "food", "recipe", "صحة", "لياقة", "طعام") ->
                AppCategory.LIFESTYLE.name

            matchesAny(pkg, lbl, "duolingo", "khan", "coursera", "udemy", "anki", "dictionary", "translate", "bible", "quran", "تعليم", "قاموس", "ترجمة") ->
                AppCategory.EDUCATION.name

            else -> AppCategory.OTHER.name
        }
    }

    fun categorizeAll(
        apps: List<InstalledApp>,
        autoCategorizeEnabled: Boolean,
        manualOverrides: Map<String, String>,
        excludedFromAuto: Set<String>,
        categories: List<CategoryConfig>
    ): List<InstalledApp> {
        val validIds = categories.map { it.id }.toSet()
        return apps.map { app ->
            val categoryId = if (autoCategorizeEnabled) {
                categorize(
                    packageName = app.packageName,
                    label = app.label,
                    systemCategory = app.systemCategory,
                    manualOverrides = manualOverrides,
                    excludedFromAuto = excludedFromAuto,
                    validCategoryIds = validIds
                )
            } else {
                manualOverrides[app.packageName]?.takeIf { it in validIds } ?: AppCategory.OTHER.name
            }
            app.copy(assignedCategoryId = categoryId)
        }
    }

    private fun matchesAny(pkg: String, label: String, vararg tokens: String): Boolean {
        return tokens.any { token -> pkg.contains(token) || label.contains(token) }
    }
}
