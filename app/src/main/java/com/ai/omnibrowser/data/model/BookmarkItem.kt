package com.ai.omnibrowser.data.model

data class BookmarkItem(
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)
