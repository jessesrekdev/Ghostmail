package com.jessedev.ghostmail.util

import org.jsoup.Jsoup
import org.jsoup.safety.Cleaner
import org.jsoup.safety.Safelist

/** Inert email HTML: preserve visual markup, never execute sender code. */
object EmailHtml {
    private val htmlTags = Regex("""(?i)<(?:!doctype\s+html|html|head|body|div|p|pre|span|table|tr|td|th|a|img|br|hr|h[1-6]|b|strong|i|em|ul|ol|li|blockquote|font|style)(?=[\s>/])""")
    fun looksLikeHtml(text: String): Boolean = htmlTags.containsMatchIn(text)
    fun isWebLink(url: String): Boolean = url.startsWith("https://", true) || url.startsWith("http://", true)
    fun containsImages(html: String): Boolean = Jsoup.parse(html).select("img[src]").any { it.attr("src").startsWith("https://", true) }

    fun links(html: String): List<String> = Jsoup.parse(html).select("a[href]")
        .map { it.attr("href").trim() }.filter(::isWebLink).distinct()

    fun render(html: String, showRemoteImages: Boolean): String {
        val original = Jsoup.parse(html)
        val safe = Safelist.relaxed()
            .addTags("font", "center", "caption", "thead", "tbody", "tfoot", "colgroup", "col", "sup", "sub", "del", "s")
            .addAttributes(":all", "style", "class", "id", "dir", "lang", "align", "bgcolor", "width", "height")
            .addAttributes("font", "color", "face", "size")
            .addAttributes("table", "cellspacing", "cellpadding", "border", "role")
            .addAttributes("td", "valign", "colspan", "rowspan")
            .addAttributes("img", "alt", "title")
            .addProtocols("img", "src", "data")
            .removeProtocols("img", "src", "http")
            .removeProtocols("a", "href", "ftp")
        val document = Cleaner(safe).clean(original)
        val body = document.body()
        for (name in listOf("style", "class", "dir", "bgcolor")) {
            if (original.body().hasAttr(name)) body.attr(name, original.body().attr(name))
        }
        document.select("img[src]").forEach { image ->
            val src = image.attr("src")
            val raster = src.startsWith("data:image/png;base64,", true) || src.startsWith("data:image/jpeg;base64,", true) ||
                src.startsWith("data:image/gif;base64,", true) || src.startsWith("data:image/webp;base64,", true)
            if (!raster && (!showRemoteImages || !src.startsWith("https://", true))) image.removeAttr("src")
        }
        val policy = "default-src 'none'; script-src 'none'; style-src 'unsafe-inline'; img-src data:" +
            (if (showRemoteImages) " https:" else "") + "; object-src 'none'; frame-src 'none'; form-action 'none'; base-uri 'none'; connect-src 'none'; font-src 'none'; media-src 'none'"
        document.head().prependElement("meta").attr("http-equiv", "Content-Security-Policy").attr("content", policy)
        document.head().appendElement("meta").attr("name", "viewport").attr("content", "width=device-width, initial-scale=1")
        document.head().appendElement("meta").attr("name", "referrer").attr("content", "no-referrer")
        document.head().appendElement("style").appendText("")
        document.head().select("style").first()?.appendChild(org.jsoup.nodes.DataNode("""
            html { background:#140F2E; color:#fff; }
            body { margin:0; padding:0; font:15px/1.55 Arial,sans-serif; overflow-wrap:anywhere; }
            pre { white-space:pre-wrap; overflow-wrap:anywhere; font:inherit; }
            img { max-width:100% !important; height:auto; }
            table { max-width:100%; } a { color:#A56EFF; }
        """.trimIndent()))
        // Explicit sender backgrounds retain a conventional readable foreground.
        if (original.select("[bgcolor], [style]").any { it.hasAttr("bgcolor") || Regex("(?i)background(?:-color)?\\s*:").containsMatchIn(it.attr("style")) } ||
            original.select("style").any { Regex("(?i)background(?:-color)?\\s*:").containsMatchIn(it.data()) }) {
            document.head().appendElement("style").appendChild(org.jsoup.nodes.DataNode("html { background:#fff; color:#222; } a { color:#6541bd; }"))
        }
        // Keep embedded sender styles. The policy blocks scripts, external styles/fonts and other active resources.
        original.select("style").forEach { source ->
            val css = source.data().replace(Regex("(?i)</style"), "").take(100_000)
            document.head().appendElement("style").appendChild(org.jsoup.nodes.DataNode(css))
        }
        // The app owns the outer viewport; keep the sender's internal formatting.
        body.removeAttr("marginwidth").removeAttr("marginheight")
        body.attr("style", body.attr("style") + ";margin:0!important;padding:14px!important;min-width:0!important;max-width:100%!important;box-sizing:border-box!important;")
        document.head().appendElement("style").appendChild(org.jsoup.nodes.DataNode("""
            html, body { margin:0 !important; padding:0 !important; min-width:0 !important; max-width:100% !important; box-sizing:border-box !important; }
            body { padding:14px !important; }
            table { max-width:100% !important; }
        """.trimIndent()))
        return document.outerHtml()
    }
}
