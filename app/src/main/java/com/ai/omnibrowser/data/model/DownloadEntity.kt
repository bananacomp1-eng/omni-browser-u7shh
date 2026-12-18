package com.ai.omnibrowser.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fileName: String,
    val fileUrl: String,
    val filePath: String,
    val progress: Int = 0,
    val status: String = "PENDING", // PENDING, DOWNLOADING, COMPLETED, FAILED
    val mimeType: String = "*/*",
    val timestamp: Long = System.currentTimeMillis()
)
