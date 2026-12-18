package com.ai.omnibrowser.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val fileUrl: String,
    val filePath: String,
    val status: String, // COMPLETED, DOWNLOADING, FAILED
    val timestamp: Long = System.currentTimeMillis()
)
