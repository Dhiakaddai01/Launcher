package com.vela.launcher.domain.engine

import com.vela.launcher.domain.model.RssArticle
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Pure JDK DOM RSS 2.0 & Atom parser (works identically on Android and JVM unit tests).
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
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                isExpandEntityReferences = false
                runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
                runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
                runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            }
            val builder = factory.newDocumentBuilder()
            val document = builder.parse(InputSource(StringReader(xmlContent.trim())))
            document.documentElement.normalize()

            val articles = mutableListOf<RssArticle>()
            val nodes = document.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val node = nodes.item(i)
                if (node.nodeType != Node.ELEMENT_NODE) continue
                val elem = node as Element
                val tag = elem.tagName.lowercase()
                if (tag != "item" && tag != "entry") continue

                var title = ""
                var link = ""
                var summary = ""
                var pubDate = ""
                var imageUrl: String? = null

                val children = elem.childNodes
                for (j in 0 until children.length) {
                    val child = children.item(j)
                    if (child.nodeType != Node.ELEMENT_NODE) continue
                    val childElem = child as Element
                    when (childElem.tagName.lowercase()) {
                        "title" -> title += childElem.textContent.orEmpty()
                        "link" -> {
                            val href = childElem.getAttribute("href")
                            if (!href.isNullOrBlank()) {
                                link = href.trim()
                            } else if (link.isBlank()) {
                                link = childElem.textContent.orEmpty().trim()
                            }
                        }
                        "description", "summary", "content", "content:encoded" -> {
                            summary += childElem.textContent.orEmpty()
                        }
                        "pubdate", "published", "updated" -> {
                            pubDate += childElem.textContent.orEmpty()
                        }
                        "enclosure", "media:content", "media:thumbnail" -> {
                            val urlAttr = childElem.getAttribute("url")
                            if (!urlAttr.isNullOrBlank() && imageUrl == null) {
                                imageUrl = urlAttr.trim()
                            }
                        }
                    }
                }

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
