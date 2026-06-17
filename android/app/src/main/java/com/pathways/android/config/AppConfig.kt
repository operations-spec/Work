package com.pathways.android.config

import com.pathways.android.BuildConfig

object AppConfig {
    val apiBaseUrl: String = BuildConfig.API_BASE_URL
    val webBaseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/')
}
