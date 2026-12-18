package com.ai.omnibrowser.data.repository

import android.content.Context
import com.ai.omnibrowser.data.local.OmniDatabase
import com.ai.omnibrowser.data.model.BookmarkEntity
import com.ai.omnibrowser.data.model.DownloadEntity
import com.ai.omnibrowser.data.model.HistoryEntity
import com.ai.omnibrowser.data.model.TabEntity
import kotlinx.coroutines.flow.Flow

class BrowserRepository(context: Context) {
    private val db = OmniDatabase.getDatabase(context)
    val tabs: Flow<List<TabEntity>> = db.tabDao().getAllTabs()
    val bookmarks: Flow<List<BookmarkEntity>> = db.bookmarkDao().getAllBookmarks()
    val history: Flow<List<HistoryEntity>> = db.historyDao().getAllHistory()
    val downloads: Flow<List<DownloadEntity>> = db.downloadDao().getAllDownloads()

    suspend fun insertTab(tab: TabEntity): Long = db.tabDao().insertTab(tab)
    suspend fun deleteTab(id: Long) = db.tabDao().deleteTab(id)
    suspend fun deleteAllTabs() = db.tabDao().deleteAllTabs()

    suspend fun addBookmark(url: String, title: String) {
        db.bookmarkDao().insertBookmark(BookmarkEntity(url = url, title = title))
    }
    suspend fun deleteBookmark(id: Long) = db.bookmarkDao().deleteBookmark(id)

    suspend fun addHistory(url: String, title: String) {
        db.historyDao().insertHistory(HistoryEntity(url = url, title = title))
    }
    suspend fun deleteHistory(id: Long) = db.historyDao().deleteHistory(id)
    suspend fun clearHistory() = db.historyDao().clearHistory()

    suspend fun addDownload(fileName: String, fileUrl: String, filePath: String, status: String): Long {
        return db.downloadDao().insertDownload(DownloadEntity(fileName = fileName, fileUrl = fileUrl, filePath = filePath, status = status))
    }
    suspend fun deleteDownload(id: Long) = db.downloadDao().deleteDownload(id)
}
