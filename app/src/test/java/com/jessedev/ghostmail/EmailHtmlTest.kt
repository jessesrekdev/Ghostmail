package com.jessedev.ghostmail

import com.jessedev.ghostmail.util.EmailHtml
import org.jsoup.Jsoup
import org.junit.Assert.*
import org.junit.Test

class EmailHtmlTest {
    @Test fun guerrillaPreformattedEmailIsRendered() {
        val input = "<pre>Dear User,\nTips &amp; Notes\n<a href=\"https://example.com\">Visit</a></pre>"
        assertTrue(EmailHtml.looksLikeHtml(input))
        val doc = Jsoup.parse(EmailHtml.render(input, false))
        assertTrue(doc.selectFirst("pre")!!.wholeText().contains("Tips & Notes"))
        assertEquals("https://example.com", doc.selectFirst("a")!!.attr("href"))
    }
    @Test fun blocksActiveContentAndExternalImagesByDefault() {
        val input = "<script>alert(1)</script><iframe src='https://example.com'></iframe><img src='https://example.com/pixel.png' onerror='alert(1)'><a href='javascript:alert(1)'>x</a>"
        val doc = Jsoup.parse(EmailHtml.render(input, false))
        assertTrue(doc.select("script, iframe, [onerror]").isEmpty())
        assertFalse(doc.selectFirst("img")!!.hasAttr("src"))
        assertFalse(doc.selectFirst("a")!!.hasAttr("href"))
        assertEquals("https://example.com/pixel.png", Jsoup.parse(EmailHtml.render(input, true)).selectFirst("img")!!.attr("src"))
    }
}
