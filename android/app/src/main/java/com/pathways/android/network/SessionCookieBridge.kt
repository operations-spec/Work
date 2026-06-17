package com.pathways.android.network

import android.webkit.CookieManager
import android.webkit.WebView
import com.pathways.android.config.AppConfig
import java.net.URI

object SessionCookieBridge {
    fun prepareWebView(webView: WebView) {
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
    }

    fun syncToWebView() {
        val androidCookieManager = CookieManager.getInstance()
        val uri = URI(AppConfig.apiBaseUrl)
        val cookies = NetworkClient.cookieManager.cookieStore.get(uri)
        cookies.forEach { cookie ->
            androidCookieManager.setCookie(AppConfig.webBaseUrl, "${cookie.name}=${cookie.value}; path=/")
        }
        androidCookieManager.flush()
    }
}
