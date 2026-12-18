package com.ai.omnibrowser.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabs")
data class TabEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val url: String,
    val isIncognito: Boolean = false,
    val lastAccessed: Long = System.currentTimeMillis()
)
