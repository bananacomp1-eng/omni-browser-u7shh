package com.ai.omnibrowser.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val url: String,
    val visitedTime: Long = System.currentTimeMillis()
)
