package com.ai.omnibrowser.data.model

data class TabEntity(
    val id: Long = System.currentTimeMillis(),
    val url: String,
    val title: String,
    val favicon: String = "",
    val isIncognito: Boolean = false,
    val lastActive: Long = System.currentTimeMillis()
)
