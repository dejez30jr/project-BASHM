package com.hanz.management

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Environment
import android.util.Base64
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class WebViewManager(private val context: Context, private val webView: WebView) {

    private val downloadHandler = DownloadHandler(context)
    private var hasLoadedOnce = false
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var onPageLoadComplete: (() -> Unit)? = null

    fun setOnPageLoadComplete(callback: () -> Unit) {
        onPageLoadComplete = callback
    }

    inner class WebAppInterface {
        @JavascriptInterface
        fun saveBlob(dataUrl: String, filename: String) {
            try {
                val parts = dataUrl.split(",")
                if (parts.size < 2) return
                val base64Data = parts[1]
                val bytes = Base64.decode(base64Data, Base64.DEFAULT)

                val safeName = filename.substringBefore("?").substringBefore("#").ifBlank { "download" }
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(downloadsDir, safeName)

                var finalFile = file
                var counter = 1
                while (finalFile.exists()) {
                    val name = safeName.substringBeforeLast(".")
                    val ext = safeName.substringAfterLast(".", "")
                    finalFile = if (ext.isNotEmpty()) {
                        File(downloadsDir, "${name}_($counter).$ext")
                    } else {
                        File(downloadsDir, "${name}_($counter)")
                    }
                    counter++
                }

                FileOutputStream(finalFile).use { it.write(bytes) }

                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    Toast.makeText(context, "Downloaded: ${finalFile.name}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    Toast.makeText(context, "Download failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        @JavascriptInterface
        fun downloadFailed() {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                Toast.makeText(context, "Download failed", Toast.LENGTH_LONG).show()
            }
        }

        @JavascriptInterface
        fun fetchImageToBase64(url: String) {
            Thread {
                try {
                    val conn = URL(url).openConnection() as HttpURLConnection
                    conn.connectTimeout = 10000
                    conn.readTimeout = 10000
                    conn.instanceFollowRedirects = true
                    conn.requestMethod = "GET"
                    conn.setRequestProperty("Accept", "image/webp,image/png,image/*")
                    conn.setRequestProperty("User-Agent", Config.USER_AGENT)
                    conn.connect()

                    if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                        conn.disconnect()
                        return@Thread
                    }

                    val bytes = conn.inputStream.readBytes()
                    conn.disconnect()

                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    val outputStream = java.io.ByteArrayOutputStream()

                    if (bitmap != null) {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                        bitmap.recycle()
                    } else {
                        outputStream.write(bytes)
                    }

                    val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                    val mimeType = conn.contentType ?: "image/png"

                    val js = "window.hanzLoadImage('$base64', '$mimeType', '$url');"
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        webView.evaluateJavascript(js, null)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()
        }
    }

    private fun loadErrorPage() {
        try {
            val inputStream = context.assets.open("error.html")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val html = reader.readText()
            reader.close()
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            webView.loadDataWithBaseURL(null, "<html><body><h1>Tidak Ada Koneksi Internet</h1></body></html>", "text/html", "UTF-8", null)
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun startNetworkMonitor() {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    val currentUrl = webView.url ?: ""
                    if (currentUrl.startsWith("file://") || currentUrl.startsWith("data:")) {
                        webView.loadUrl(Config.BASE_URL)
                    }
                }
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, networkCallback!!)
    }

    fun loadUrl(url: String) {
        if (isNetworkAvailable()) {
            webView.loadUrl(url)
        } else {
            loadErrorPage()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun setup() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true

            cacheMode = WebSettings.LOAD_NO_CACHE

            setSupportMultipleWindows(false)
            loadsImagesAutomatically = true

            databaseEnabled = true
            domStorageEnabled = true

            setRenderPriority(WebSettings.RenderPriority.HIGH)
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            userAgentString = Config.USER_AGENT

            setGeolocationEnabled(true)

            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = true
            allowContentAccess = true
            blockNetworkImage = false
            blockNetworkLoads = false
        }

        webView.clearCache(true)
        webView.clearHistory()

        WebView.setWebContentsDebuggingEnabled(false)

        webView.addJavascriptInterface(WebAppInterface(), "AndroidBridge")

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        cookieManager.flush()

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
                injectCss(view)
                injectJs(view)
                injectImageHandler(view)
                hasLoadedOnce = true
                onPageLoadComplete?.invoke()
            }

            override fun onReceivedError(
                view: WebView,
                errorCode: Int,
                description: String,
                failingUrl: String
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                if (!isNetworkAvailable()) {
                    loadErrorPage()
                }
            }

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val url = request.url.toString()

                if (url.contains("hm-logo") || url.contains("hanzmanagement.com/images")) {
                    return try {
                        val conn = URL(url).openConnection() as HttpURLConnection
                        conn.connectTimeout = 10000
                        conn.readTimeout = 10000
                        conn.instanceFollowRedirects = true
                        conn.requestMethod = "GET"
                        conn.setRequestProperty("Accept", "image/webp,image/png,image/*,*/*;q=0.8")
                        conn.setRequestProperty("User-Agent", Config.USER_AGENT)
                        conn.connect()

                        if (conn.responseCode != HttpURLConnection.HTTP_OK) return null

                        val bytes = conn.inputStream.readBytes()
                        conn.disconnect()

                        var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        if (bitmap == null) {
                            return WebResourceResponse("image/webp", "", ByteArrayInputStream(bytes))
                        }

                        if (bitmap.config == null) {
                            bitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false)
                        }

                        val outputStream = java.io.ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                        val pngBytes = outputStream.toByteArray()
                        bitmap.recycle()

                        WebResourceResponse(
                            "image/png",
                            "",
                            ByteArrayInputStream(pngBytes)
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }

                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val url = request.url.toString()

                if (url.startsWith("intent://")) {
                    try {
                        val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                        if (intent != null) {
                            val info = context.packageManager.resolveActivity(intent, 0)
                            if (info != null) {
                                context.startActivity(intent)
                            } else {
                                val fallbackUrl = intent.getStringExtra("browser_fallback_url")
                                if (fallbackUrl != null) {
                                    view.loadUrl(fallbackUrl)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    return true
                }

                if (url.startsWith(Config.APP_SCHEME)) {
                    val webUrl = url.replace(Config.APP_SCHEME, Config.BASE_URL)
                    view.loadUrl(webUrl)
                    return true
                }

                if (Config.EXTERNAL_DOMAINS.any { url.contains(it) }) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                        return true
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                return false
            }
        }

        webView.setDownloadListener(downloadHandler)

        startNetworkMonitor()
    }

    private fun injectCss(view: WebView) {
        try {
            val inputStream = context.assets.open("inject.css")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val cssContent = reader.readText()
            reader.close()

            if (cssContent.isNotBlank()) {
                val encodedCss = Base64.encodeToString(cssContent.toByteArray(), Base64.NO_WRAP)
                val js = """
                    (function() {
                        var style = document.createElement('style');
                        style.type = 'text/css';
                        style.innerHTML = window.atob('$encodedCss');
                        document.head.appendChild(style);
                    })();
                """.trimIndent()
                view.evaluateJavascript(js, null)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun injectJs(view: WebView) {
        try {
            val inputStream = context.assets.open("inject.js")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsContent = reader.readText()
            reader.close()

            if (jsContent.isNotBlank()) {
                view.evaluateJavascript(jsContent, null)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun injectImageHandler(view: WebView) {
        try {
            val inputStream = context.assets.open("image-handler.js")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsContent = reader.readText()
            reader.close()

            if (jsContent.isNotBlank()) {
                view.evaluateJavascript(jsContent, null)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
