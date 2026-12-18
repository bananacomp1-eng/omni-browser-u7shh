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
    private val tabDao = db.tabDao()
    private val bookmarkDao = db.bookmarkDao()
    private val historyDao = db.historyDao()
    private val downloadDao = db.downloadDao()

    val allTabs: Flow<List<TabEntity>> = tabDao.getAllTabs()
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()
    val allDownloads: Flow<List<DownloadEntity>> = downloadDao.getAllDownloads()

    suspend fun insertTab(tab: TabEntity): Long = tabDao.insertTab(tab)
    suspend fun deleteTab(tab: TabEntity) = tabDao.deleteTab(tab)
    suspend fun clearAllTabs() = tabDao.clearAllTabs()

    suspend fun insertBookmark(bookmark: BookmarkEntity) = bookmarkDao.insertBookmark(bookmark)
    suspend fun deleteBookmark(bookmark: BookmarkEntity) = bookmarkDao.deleteBookmark(bookmark)

    suspend fun insertHistory(history: HistoryEntity) = historyDao.insertHistory(history)
    suspend fun deleteHistory(history: HistoryEntity) = historyDao.deleteHistory(history)
    suspend fun clearHistory() = historyDao.clearHistory()

    suspend fun insertDownload(download: DownloadEntity): Long = downloadDao.insertDownload(download)
    suspend fun updateDownloadStatus(id: Long, status: String, progress: Int) = downloadDao.updateDownloadStatus(id, status, progress)
    suspend fun deleteDownload(download: DownloadEntity) = downloadDao.deleteDownload(download)
}
