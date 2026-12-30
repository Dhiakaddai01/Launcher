package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.RssArticle
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

/**
 * Pure XmlPullParser RSS 2.0 & Atom parser.
 * Strips HTML tags from summaries and ignores untrusted script payloads.
 */
object RssParser {

    fun isValidFeedUrl(url: String): Boolean {
        val trimmed = url.trim()
        return (trimmed.startsWith("https://") || trimmed.startsWith("http://")) &&
            trimmed.length > 10 &&
            !trimmed.contains(" ")
    }

    fun parse(xmlContent: String, sourceTitle: String): Result<List<RssArticle>> {
        if (xmlContent.isBlank()) {
            return Result.failure(IllegalArgumentException("Empty RSS response"))
        }
        return runCatching {
            val factory = XmlPullParserFactory.newInstance().apply {
                isNamespaceAware = false
            }
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xmlContent.trim()))

            val articles = mutableListOf<RssArticle>()
            var eventType = parser.eventType

            var insideItem = false
            var currentTag = ""
            var title = ""
            var link = ""
            var summary = ""
            var pubDate = ""
            var imageUrl: String? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name.lowercase()
                        if (currentTag == "item" || currentTag == "entry") {
                            insideItem = true
                            title = ""
                            link = ""
                            summary = ""
                            pubDate = ""
                            imageUrl = null
                        } else if (insideItem && currentTag == "link") {
                            val href = parser.getAttributeValue(null, "href")
                            if (!href.isNullOrBlank()) {
                                link = href.trim()
                            }
                        } else if (insideItem && (currentTag == "enclosure" || currentTag == "media:content" || currentTag == "media:thumbnail")) {
                            val urlAttr = parser.getAttributeValue(null, "url")
                            if (!urlAttr.isNullOrBlank() && imageUrl == null) {
                                imageUrl = urlAttr.trim()
                            }
                        }
                    }

                    XmlPullParser.TEXT -> {
                        if (insideItem) {
                            val text = parser.text ?: ""
                            when (currentTag) {
                                "title" -> title += text
                                "link" -> if (link.isBlank()) link += text
                                "description", "summary", "content", "content:encoded" -> summary += text
                                "pubdate", "published", "updated" -> pubDate += text
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        val endName = parser.name.lowercase()
                        if (endName == "item" || endName == "entry") {
                            insideItem = false
                            val cleanTitle = stripHtml(title).trim()
                            val cleanLink = link.trim()
                            if (cleanTitle.isNotEmpty() && isValidFeedUrl(cleanLink)) {
                                articles += RssArticle(
                                    id = "${cleanLink.hashCode()}_${cleanTitle.hashCode()}",
                                    title = cleanTitle,
                                    link = cleanLink,
                                    summary = stripHtml(summary).trim().take(240),
                                    sourceTitle = sourceTitle,
                                    publishedLabel = pubDate.trim().take(32),
                                    imageUrl = imageUrl
                                )
                            }
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
            articles
        }
    }

    private fun stripHtml(raw: String): String {
        return raw
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\\s+"), " ")
    }
}
