package com.vela.launcher.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.vela.launcher.domain.engine.RssParser
import com.vela.launcher.domain.model.RssArticle
import com.vela.launcher.domain.model.RssSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class NewsFetchOutcome(
    val articles: List<RssArticle>,
    val errors: List<String>,
    val isOffline: Boolean
)

class NewsRepository(private val context: Context) {

    private var cachedArticles: List<RssArticle> = emptyList()

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchFeeds(
        sources: List<RssSource>,
        offlineOnlyMode: Boolean = false
    ): NewsFetchOutcome = withContext(Dispatchers.IO) {
        val enabled = sources.filter { it.enabled }.sortedBy { it.order }
        if (enabled.isEmpty()) {
            return@withContext NewsFetchOutcome(emptyList(), emptyList(), isOffline = false)
        }

        if (offlineOnlyMode) {
            return@withContext NewsFetchOutcome(
                articles = cachedArticles,
                errors = listOf("Offline-only mode is enabled in Privacy settings"),
                isOffline = true
            )
        }

        if (!isNetworkAvailable()) {
            return@withContext NewsFetchOutcome(
                articles = cachedArticles,
                errors = listOf("No internet connection"),
                isOffline = true
            )
        }

        val collected = mutableListOf<RssArticle>()
        val errors = mutableListOf<String>()

        for (source in enabled) {
            if (!RssParser.isValidFeedUrl(source.url)) {
                errors += "${source.title}: Invalid URL"
                continue
            }
            val xml = downloadText(source.url)
            if (xml.isFailure) {
                errors += "${source.title}: ${xml.exceptionOrNull()?.message ?: "Network error"}"
                continue
            }
            val parsed = RssParser.parse(xml.getOrThrow(), source.title)
            if (parsed.isSuccess) {
                collected += parsed.getOrThrow().take(15)
            } else {
                errors += "${source.title}: Invalid RSS/Atom format"
            }
        }

        if (collected.isNotEmpty()) {
            cachedArticles = collected
        }
        NewsFetchOutcome(
            articles = if (collected.isNotEmpty()) collected else cachedArticles,
            errors = errors,
            isOffline = false
        )
    }

    private fun downloadText(urlString: String): Result<String> = runCatching {
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 7000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "VelaLauncher/1.0")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                // Limit download size to 512 KB for battery & memory safety
                val buffer = CharArray(512 * 1024)
                val read = reader.read(buffer)
                if (read > 0) String(buffer, 0, read) else ""
            }
        } finally {
            conn.disconnect()
        }
    }
}
