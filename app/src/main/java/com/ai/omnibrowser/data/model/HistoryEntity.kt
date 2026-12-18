package com.ai.omnibrowser.data.model

data class HistoryEntity(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val url: String,
    val visitedTime: Long = System.currentTimeMillis()
)
