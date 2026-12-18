package com.ai.omnibrowser.data.model

data class BookmarkEntity(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)
