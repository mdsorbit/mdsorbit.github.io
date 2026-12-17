package com.mdsorbit.privacybrowser

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import android.graphics.Color
import android.view.inputmethod.EditorInfo
import android.view.KeyEvent
import java.net.URI

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private val blockedHosts = setOf("doubleclick.net", "googlesyndication.com", "google-analytics.com", "googletagmanager.com", "connect.facebook.net", "hotjar.com")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CookieManager.getInstance().setAcceptCookie(true)
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 8)
            setBackgroundColor(Color.rgb(12, 18, 32))
        }
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        address = EditText(this).apply {
            hint = "Enter website address"
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(Color.rgb(30, 41, 59))
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, action, event ->
                if (action == EditorInfo.IME_ACTION_GO || event?.keyCode == KeyEvent.KEYCODE_ENTER) { loadAddress(); true } else false
            }
        }
        bar.addView(address, LinearLayout.LayoutParams(0, 48, 1f))
        bar.addView(Button(this).apply { text = "Go"; setOnClickListener { loadAddress() } })
        bar.addView(Button(this).apply { text = "Clear"; setOnClickListener { clearSiteData() } })
        root.addView(bar)
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    return uri.scheme?.lowercase() !in listOf("https", "http")
                }
                override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): android.webkit.WebResourceResponse? {
                    val host = request?.url?.host?.lowercase() ?: return null
                    if (blockedHosts.any { host == it || host.endsWith("." + it) }) {
                        return android.webkit.WebResourceResponse("text/plain", "UTF-8", 204, "Blocked", emptyMap(), java.io.ByteArrayInputStream(ByteArray(0)))
                    }
                    return null
                }
            }
        }
        root.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun loadAddress() {
        var value = address.text.toString().trim()
        if (value.isBlank()) return
        if (!value.contains("://")) value = "https://$value"
        val uri = runCatching { URI(value) }.getOrNull()
        if (uri == null || uri.scheme !in listOf("https", "http") || uri.host.isNullOrBlank()) {
            Toast.makeText(this, "Please enter a valid website", Toast.LENGTH_SHORT).show()
            return
        }
        web.loadUrl(value)
    }

    private fun clearSiteData() {
        web.stopLoading()
        web.loadUrl("about:blank")
        web.clearHistory()
        web.clearCache(true)
        web.clearFormData()
        web.clearSslPreferences()
        CookieManager.getInstance().removeAllCookies {
            CookieManager.getInstance().flush()
            web.evaluateJavascript("try { localStorage.clear(); sessionStorage.clear(); } catch(e) {}", null)
            Toast.makeText(this, "Browser cookies and local cache cleared", Toast.LENGTH_LONG).show()
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}
