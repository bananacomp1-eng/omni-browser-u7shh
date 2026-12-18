package com.ai.omnibrowser.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabs")
data class TabEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val title: String,
    val isIncognito: Boolean,
    val lastAccessed: Long = System.currentTimeMillis()
)
