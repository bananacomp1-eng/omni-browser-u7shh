package com.ai.mrrbrowser.data

data class TabItem(
    val id: String,
    var url: String,
    var title: String,
    var isIncognito: Boolean = false,
    var progress: Int = 0,
    var canGoBack: Boolean = false,
    var canGoForward: Boolean = false
)

data class BookmarkItem(
    val id: String,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class HistoryItem(
    val id: String,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class DownloadItem(
    val id: String,
    val fileName: String,
    val url: String,
    val mimeType: String,
    val status: String, // Downloading, Completed, Failed
    val progress: Int
)
