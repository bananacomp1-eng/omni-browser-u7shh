package com.ai.omnibrowser.data.model

import android.webkit.WebView
import java.util.UUID

data class TabItem(
    val id: String = UUID.randomUUID().toString(),
    var url: String = "https://www.google.com",
    var title: String = "New Tab",
    var progress: Int = 0,
    var isIncognito: Boolean = false,
    val webView: WebView? = null
)

data class BookmarkItem(
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)
