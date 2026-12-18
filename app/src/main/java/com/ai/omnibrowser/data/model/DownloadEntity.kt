package com.ai.omnibrowser.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fileName: String,
    val url: String,
    val filePath: String,
    val status: String, // "DOWNLOADING", "COMPLETED", "FAILED"
    val progress: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
