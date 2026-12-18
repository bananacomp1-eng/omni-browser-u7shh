package com.ai.omnibrowser.data.repository

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ai.omnibrowser.data.local.BookmarkDao
import com.ai.omnibrowser.data.local.DownloadDao
import com.ai.omnibrowser.data.local.HistoryDao
import com.ai.omnibrowser.data.local.OmniDatabase
import com.ai.omnibrowser.data.local.TabDao
import com.ai.omnibrowser.data.model.BookmarkEntity
import com.ai.omnibrowser.data.model.DownloadEntity
import com.ai.omnibrowser.data.model.HistoryEntity
import com.ai.omnibrowser.data.model.TabEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "omni_settings")

class BrowserRepository(private val application: Application) {
    private val database = OmniDatabase.getDatabase(application)
    private val tabDao: TabDao = database.tabDao()
    private val bookmarkDao: BookmarkDao = database.bookmarkDao()
    private val historyDao: HistoryDao = database.historyDao()
    private val downloadDao: DownloadDao = database.downloadDao()

    // Tabs
    val allTabs: Flow<List<TabEntity>> = tabDao.getAllTabs()
    suspend fun insertTab(tab: TabEntity): Long = tabDao.insertTab(tab)
    suspend fun updateTab(tab: TabEntity) = tabDao.updateTab(tab)
    suspend fun deleteTab(tab: TabEntity) = tabDao.deleteTab(tab)
    suspend fun deleteAllTabs() = tabDao.deleteAllTabs()

    // Bookmarks
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
    suspend fun insertBookmark(bookmark: BookmarkEntity) = bookmarkDao.insertBookmark(bookmark)
    suspend fun deleteBookmark(bookmark: BookmarkEntity) = bookmarkDao.deleteBookmark(bookmark)
    suspend fun isBookmarked(url: String): Boolean = bookmarkDao.getBookmarkByUrl(url) != null

    // History
    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()
    suspend fun insertHistory(history: HistoryEntity) = historyDao.insertHistory(history)
    suspend fun deleteHistory(history: HistoryEntity) = historyDao.deleteHistory(history)
    suspend fun clearHistory() = historyDao.clearHistory()

    // Downloads
    val allDownloads: Flow<List<DownloadEntity>> = downloadDao.getAllDownloads()
    suspend fun insertDownload(download: DownloadEntity): Long = downloadDao.insertDownload(download)
    suspend fun updateDownload(download: DownloadEntity) = downloadDao.updateDownload(download)
    suspend fun deleteDownload(download: DownloadEntity) = downloadDao.deleteDownload(download)

    // Settings DataStore
    object PreferencesKeys {
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val AD_BLOCK = booleanPreferencesKey("ad_block")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val searchEngineFlow: Flow<String> = application.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.SEARCH_ENGINE] ?: "https://www.google.com/search?q="
    }

    val adBlockFlow: Flow<Boolean> = application.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.AD_BLOCK] ?: true
    }

    val desktopModeFlow: Flow<Boolean> = application.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.DESKTOP_MODE] ?: false
    }

    val darkThemeFlow: Flow<Boolean> = application.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.DARK_THEME] ?: true
    }

    suspend fun setSearchEngine(engine: String) {
        application.dataStore.edit { it[PreferencesKeys.SEARCH_ENGINE] = engine }
    }

    suspend fun setAdBlock(enabled: Boolean) {
        application.dataStore.edit { it[PreferencesKeys.AD_BLOCK] = enabled }
    }

    suspend fun setDesktopMode(enabled: Boolean) {
        application.dataStore.edit { it[PreferencesKeys.DESKTOP_MODE] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        application.dataStore.edit { it[PreferencesKeys.DARK_THEME] = enabled }
    }
}
