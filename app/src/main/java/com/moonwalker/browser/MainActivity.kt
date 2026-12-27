package com.moonwalker.browser

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private val Silver = Color(0xFFE7E9EC)
private val Ink = Color(0xFF343A40)

class MainActivity : ComponentActivity() {
    private var browser: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var address by remember { mutableStateOf("https://www.google.com") }
            var input by remember { mutableStateOf("") }
            var isArabic by remember { mutableStateOf(true) }
            var pageTitle by remember { mutableStateOf("Moonwalker Browser") }
            var progress by remember { mutableIntStateOf(0) }

            fun navigate(raw: String) {
                val value = raw.trim()
                if (value.isBlank()) return
                val target = when {
                    value.startsWith("https://") || value.startsWith("http://") -> value
                    value.contains(" ") || !value.contains(".") -> "https://www.google.com/search?q=" + Uri.encode(value)
                    else -> "https://$value"
                }
                address = target
                browser?.loadUrl(target)
            }

            BackHandler(enabled = browser?.canGoBack() == true) { browser?.goBack() }

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Ink,
                    secondary = Color(0xFF8D969F),
                    background = Color.White,
                    surface = Color.White
                )
            ) {
                Column(Modifier.fillMaxSize().background(Color.White)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Silver).padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("☾", color = Ink, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Moonwalker", color = Ink, style = MaterialTheme.typography.titleLarge)
                            Text("BROWSER", color = Color.DarkGray, style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { isArabic = !isArabic }) {
                            Icon(Icons.Default.Translate, contentDescription = "Language")
                        }
                    }

                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            placeholder = { Text(if (isArabic) "ابحث أو أدخل عنوان موقع" else "Search or enter website") },
                            leadingIcon = { Icon(Icons.Default.Search, null) }
                        )
                        IconButton(onClick = { navigate(input) }) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Go")
                        }
                    }

                    if (progress in 1..99) {
                        LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
                    }

                    AndroidView(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        factory = { context ->
                            WebView(context).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.loadsImagesAutomatically = true
                                settings.mediaPlaybackRequiresUserGesture = true
                                CookieManager.getInstance().setAcceptCookie(true)
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        address = url ?: address
                                        input = url ?: input
                                    }
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        progress = newProgress
                                    }
                                    override fun onReceivedTitle(view: WebView?, title: String?) {
                                        pageTitle = title ?: "Moonwalker Browser"
                                    }
                                }
                                setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                                    enqueueDownload(
                                        context, url, userAgent, contentDisposition, mimeType
                                    )
                                }
                                loadUrl("https://www.google.com")
                                browser = this
                            }
                        },
                        update = { browser = it }
                    )

                    Row(
                        Modifier.fillMaxWidth().background(Silver).padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { browser?.goBack() }) { Icon(Icons.Default.ArrowBack, "Back") }
                        IconButton(onClick = { browser?.goForward() }) { Icon(Icons.Default.ArrowForward, "Forward") }
                        IconButton(onClick = { browser?.loadUrl("https://www.google.com") }) { Icon(Icons.Default.Home, "Home") }
                        IconButton(onClick = { browser?.reload() }) { Icon(Icons.Default.Refresh, "Reload") }
                        IconButton(onClick = {
                            startActivity(android.content.Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
                        }) { Icon(Icons.Default.Download, "Downloads") }
                    }
                }
            }
        }
    }

    private fun enqueueDownload(
        context: Context,
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?
    ) {
        try {
            val request = DownloadManager.Request(Uri.parse(url))
            val filename = URLUtil.guessFileName(url, contentDisposition, mimeType)
            request.setTitle(filename)
            request.setDescription("Moonwalker Browser")
            request.setMimeType(mimeType)
            request.addRequestHeader("User-Agent", userAgent ?: "")
            val cookie = CookieManager.getInstance().getCookie(url)
            if (!cookie.isNullOrBlank()) request.addRequestHeader("Cookie", cookie)
            request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, filename)
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
        } catch (_: Exception) {
            // Download errors are intentionally kept from crashing the browser.
        }
    }

    override fun onDestroy() {
        browser?.destroy()
        browser = null
        super.onDestroy()
    }
}
