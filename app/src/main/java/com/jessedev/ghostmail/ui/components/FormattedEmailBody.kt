package com.jessedev.ghostmail.ui.components

import android.graphics.Color
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.CookieManager
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.viewinterop.AndroidView
import com.jessedev.ghostmail.ui.theme.GhostTextSecondary
import com.jessedev.ghostmail.util.EmailHtml
import java.io.ByteArrayInputStream

@Composable
fun FormattedEmailBody(html: String, onOpenLink: (String) -> Unit) {
    var showImages by remember(html) { mutableStateOf(false) }
    val hasImages = remember(html) { EmailHtml.containsImages(html) }
    val rendered = remember(html, showImages) { EmailHtml.render(html, showImages) }
    val openLink by rememberUpdatedState(onOpenLink)
    val remoteAllowed = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    Column(Modifier.fillMaxWidth()) {
        if (hasImages && !showImages) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("External images are hidden for privacy.", color = GhostTextSecondary)
                OutlinedButton(onClick = { showImages = true }) { Text("Show images") }
                Spacer(Modifier.height(8.dp))
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(16.dp)).heightIn(min = 160.dp, max = 1400.dp),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    setBackgroundColor(Color.rgb(20, 15, 46))
                    settings.javaScriptEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.allowFileAccessFromFileURLs = false
                    settings.allowUniversalAccessFromFileURLs = false
                    settings.domStorageEnabled = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.setSupportMultipleWindows(false)
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = false
                    setPadding(0, 0, 0, 0)
                    scrollBarStyle = android.view.View.SCROLLBARS_INSIDE_OVERLAY
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val url = request.url.toString()
                            if (request.isForMainFrame && request.hasGesture() && EmailHtml.isWebLink(url)) openLink(url)
                            return true
                        }
                        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                            val scheme = request.url.scheme
                            if (scheme == "data" || scheme == "about") return null
                            if (scheme == "https" && !request.isForMainFrame && remoteAllowed.get()) return null
                            return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                        }
                    }
                }
            },
            update = { view ->
                if (view.tag != rendered) {
                    view.tag = rendered
                    remoteAllowed.set(showImages)
                    view.settings.blockNetworkLoads = !showImages
                    view.loadDataWithBaseURL("https://ghostmail.invalid/", rendered, "text/html", "UTF-8", null)
                }
            },
            onRelease = { view -> view.stopLoading(); view.destroy() }
        )
    }
}
