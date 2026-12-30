package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.ContactResult
import com.vela.launcher.domain.model.InstalledApp
import com.vela.launcher.domain.model.WebSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEngineTest {

    private val sampleApps = listOf(
        InstalledApp("1", "com.whatsapp", "Main", "WhatsApp"),
        InstalledApp("2", "com.example.notes", "Main", "ملاحظات سريعة"),
        InstalledApp("3", "com.example.secret", "Main", "Secret Vault"),
        InstalledApp("4", "com.example.cam", "Main", "Pro Camera")
    )

    @Test
    fun excludesHiddenAppsAndRanksExactPrefixFirst() {
        val out = SearchEngine.search(
            query = "cam",
            installedApps = sampleApps,
            hiddenPackages = setOf("com.example.secret"),
            contacts = emptyList(),
            webEngine = WebSearchEngine.DUCKDUCKGO
        )
        assertEquals(1, out.apps.size)
        assertEquals("Pro Camera", out.apps.first().label)
    }

    @Test
    fun doesNotRevealHiddenAppsEvenOnExactMatch() {
        val out = SearchEngine.search(
            query = "Secret Vault",
            installedApps = sampleApps,
            hiddenPackages = setOf("com.example.secret"),
            contacts = emptyList(),
            webEngine = WebSearchEngine.GOOGLE
        )
        assertTrue(out.apps.isEmpty())
    }

    @Test
    fun matchesArabicNormalizationAndContacts() {
        val out = SearchEngine.search(
            query = "سريعه",
            installedApps = sampleApps,
            hiddenPackages = emptySet(),
            contacts = listOf(ContactResult("c1", "أحمد سريعة", "+12345")),
            webEngine = WebSearchEngine.DUCKDUCKGO
        )
        assertEquals(1, out.apps.size)
        assertEquals(1, out.contacts.size)
        assertTrue(out.webSearchUrl!!.startsWith("https://duckduckgo.com/?q="))
    }
}
