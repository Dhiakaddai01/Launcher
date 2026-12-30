package com.vela.launcher.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RssParserTest {

    @Test
    fun parsesRss20FeedAndSanitizesHtml() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8" ?>
            <rss version="2.0">
              <channel>
                <title>Sample</title>
                <item>
                  <title>Android Launcher &amp; Compose</title>
                  <link>https://example.com/post-1</link>
                  <description>&lt;p&gt;Hello &lt;b&gt;World&lt;/b&gt;&lt;/p&gt;&lt;script&gt;alert(1)&lt;/script&gt;</description>
                  <pubDate>Mon, 01 Jan 2026 10:00:00 GMT</pubDate>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val result = RssParser.parse(xml, "Tech Feed")
        assertTrue(result.isSuccess)
        val articles = result.getOrThrow()
        assertEquals(1, articles.size)
        assertEquals("Android Launcher & Compose", articles.first().title)
        assertEquals("Hello World", articles.first().summary)
        assertEquals("https://example.com/post-1", articles.first().link)
    }

    @Test
    fun validatesFeedUrls() {
        assertTrue(RssParser.isValidFeedUrl("https://hnrss.org/frontpage"))
        assertFalse(RssParser.isValidFeedUrl("javascript:alert(1)"))
        assertFalse(RssParser.isValidFeedUrl("not a url"))
    }
}
