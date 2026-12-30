package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.AppCategory
import com.vela.launcher.domain.model.InstalledApp
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCategorizerTest {

    @Test
    fun categorizesBySystemCategoryFirstWhenNoManualOverride() {
        val cat = AppCategorizer.categorize(
            packageName = "com.example.chess",
            label = "Chess",
            systemCategory = AppCategorizer.SYS_CATEGORY_GAME
        )
        assertEquals(AppCategory.GAMES.name, cat)
    }

    @Test
    fun manualOverrideTakesPrecedenceOverSystemAndHeuristics() {
        val cat = AppCategorizer.categorize(
            packageName = "com.whatsapp",
            label = "WhatsApp",
            systemCategory = AppCategorizer.SYS_CATEGORY_SOCIAL,
            manualOverrides = mapOf("com.whatsapp" to AppCategory.PRODUCTIVITY.name)
        )
        assertEquals(AppCategory.PRODUCTIVITY.name, cat)
    }

    @Test
    fun excludedFromAutoFallsBackToOther() {
        val cat = AppCategorizer.categorize(
            packageName = "com.spotify.music",
            label = "Spotify",
            systemCategory = AppCategorizer.SYS_CATEGORY_AUDIO,
            excludedFromAuto = setOf("com.spotify.music")
        )
        assertEquals(AppCategory.OTHER.name, cat)
    }

    @Test
    fun recognizesArabicAndEnglishKeywordsWhenSystemCategoryUndefined() {
        val arFinance = AppCategorizer.categorize(
            packageName = "com.example.app",
            label = "تطبيق بنك الرياض",
            systemCategory = AppCategorizer.SYS_CATEGORY_UNDEFINED
        )
        assertEquals(AppCategory.FINANCE.name, arFinance)

        val enBrowser = AppCategorizer.categorize(
            packageName = "org.mozilla.firefox",
            label = "Firefox",
            systemCategory = AppCategorizer.SYS_CATEGORY_UNDEFINED
        )
        assertEquals(AppCategory.INTERNET.name, enBrowser)
    }

    @Test
    fun categorizeAllRespectsDisabledAutoCategorization() {
        val apps = listOf(
            InstalledApp(
                id = "com.whatsapp/Main#0",
                packageName = "com.whatsapp",
                activityName = "Main",
                label = "WhatsApp",
                systemCategory = AppCategorizer.SYS_CATEGORY_SOCIAL
            )
        )
        val result = AppCategorizer.categorizeAll(
            apps = apps,
            autoCategorizeEnabled = false,
            manualOverrides = emptyMap(),
            excludedFromAuto = emptySet(),
            categories = AppCategorizer.defaultCategoryConfigs()
        )
        assertEquals(AppCategory.OTHER.name, result.first().assignedCategoryId)
    }
}
