package com.pathways.android.ui.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.pathways.android.R
import com.pathways.android.config.AppConfig
import com.pathways.android.network.SessionCookieBridge

class RouteWebViewActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var progress: LinearProgressIndicator
    private lateinit var route: String
    private lateinit var pageTitle: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_webview)

        route = intent.getStringExtra(EXTRA_ROUTE).orEmpty()
        pageTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty()

        val toolbar = findViewById<MaterialToolbar>(R.id.webToolbar)
        progress = findViewById(R.id.webProgress)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        webView = findViewById(R.id.featureWebView)

        toolbar.title = pageTitle
        toolbar.setNavigationOnClickListener { handleBack() }

        configureWebView()
        SessionCookieBridge.prepareWebView(webView)
        SessionCookieBridge.syncToWebView()

        swipeRefresh.setOnRefreshListener { webView.reload() }
        onBackPressedDispatcher.addCallback(this) { handleBack() }

        webView.loadUrl(fullUrl())
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.webview_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_refresh -> {
                webView.reload()
                true
            }

            R.id.action_open_browser -> {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl())))
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun configureWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                progress.progress = newProgress
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                swipeRefresh.isRefreshing = false
                SessionCookieBridge.syncToWebView()
            }
        }
    }

    private fun handleBack() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            finish()
        }
    }

    private fun fullUrl(): String = AppConfig.webBaseUrl + route

    companion object {
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_ROUTE = "extra_route"

        fun intent(context: Context, title: String, route: String): Intent {
            return Intent(context, RouteWebViewActivity::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_ROUTE, route)
            }
        }
    }
}
