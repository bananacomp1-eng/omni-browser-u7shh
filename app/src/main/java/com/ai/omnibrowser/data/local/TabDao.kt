package com.ai.omnibrowser.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ai.omnibrowser.data.model.TabEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TabDao {
    @Query("SELECT * FROM tabs ORDER BY lastAccessed DESC")
    fun getAllTabs(): Flow<List<TabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTab(tab: TabEntity): Long

    @Query("DELETE FROM tabs WHERE id = :tabId")
    suspend fun deleteTab(tabId: Long)

    @Query("DELETE FROM tabs")
    suspend fun deleteAllTabs()
}
