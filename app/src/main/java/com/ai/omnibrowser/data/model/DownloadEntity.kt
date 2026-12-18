package com.ai.omnibrowser.data.model

data class DownloadEntity(
    val id: Long = System.currentTimeMillis(),
    val fileName: String,
    val url: String,
    val progress: Int = 0,
    val status: String = "Completed",
    val filePath: String = ""
)
