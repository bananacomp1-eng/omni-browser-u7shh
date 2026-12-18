package com.ai.omnibrowser.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ai.omnibrowser.data.local.OmniDatabase
import com.ai.omnibrowser.data.model.BookmarkEntity
import com.ai.omnibrowser.data.model.DownloadEntity
import com.ai.omnibrowser.data.model.HistoryEntity
import com.ai.omnibrowser.data.model.TabEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "omni_settings")

class BrowserRepository(private val database: OmniDatabase, private val context: Context) {
    private val tabDao = database.tabDao()
    private val bookmarkDao = database.bookmarkDao()
    private val historyDao = database.historyDao()
    private val downloadDao = database.downloadDao()

    val allTabs: Flow<List<TabEntity>> = tabDao.getAllTabs()
    suspend fun insertTab(tab: TabEntity): Long = tabDao.insertTab(tab)
    suspend fun updateTab(tab: TabEntity) = tabDao.updateTab(tab)
    suspend fun deleteTab(tab: TabEntity) = tabDao.deleteTab(tab)
    suspend fun deleteTabById(tabId: String) = tabDao.deleteTabById(tabId)
    suspend fun deleteAllTabs() = tabDao.deleteAllTabs()
    suspend fun getTabById(tabId: String): TabEntity? = tabDao.getTabById(tabId)

    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long = bookmarkDao.insertBookmark(bookmark)
    suspend fun deleteBookmark(bookmark: BookmarkEntity) = bookmarkDao.deleteBookmark(bookmark)
    suspend fun deleteBookmarkByUrl(url: String) = bookmarkDao.deleteBookmarkByUrl(url)
    suspend fun isBookmarked(url: String): Boolean = bookmarkDao.getBookmarkByUrl(url) != null
    fun searchBookmarks(query: String): Flow<List<BookmarkEntity>> = bookmarkDao.searchBookmarks(query)

    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()
    suspend fun insertHistory(history: HistoryEntity): Long = historyDao.insertHistory(history)
    suspend fun deleteHistory(history: HistoryEntity) = historyDao.deleteHistory(history)
    suspend fun clearHistory() = historyDao.clearHistory()
    fun searchHistory(query: String): Flow<List<HistoryEntity>> = historyDao.searchHistory(query)

    val allDownloads: Flow<List<DownloadEntity>> = downloadDao.getAllDownloads()
    suspend fun insertDownload(download: DownloadEntity): Long = downloadDao.insertDownload(download)
    suspend fun updateDownload(download: DownloadEntity) = downloadDao.updateDownload(download)
    suspend fun deleteDownload(download: DownloadEntity) = downloadDao.deleteDownload(download)
    suspend fun clearDownloads() = downloadDao.clearDownloads()

    object PreferencesKeys {
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val AD_BLOCK = booleanPreferencesKey("ad_block")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SAFE_BROWSING = booleanPreferencesKey("safe_browsing")
        val JAVASCRIPT_ENABLED = booleanPreferencesKey("javascript_enabled")
        val HOMEPAGE_URL = stringPreferencesKey("homepage_url")
        val RESTORE_TABS_ON_START = booleanPreferencesKey("restore_tabs_on_start")
    }

    val searchEngineFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.SEARCH_ENGINE] ?: "Google"
    }

    val adBlockFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.AD_BLOCK] ?: true
    }

    val desktopModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.DESKTOP_MODE] ?: false
    }

    val themeModeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.THEME_MODE] ?: "System"
    }

    val safeBrowsingFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.SAFE_BROWSING] ?: true
    }

    val javascriptEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.JAVASCRIPT_ENABLED] ?: true
    }

    val homepageUrlFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.HOMEPAGE_URL] ?: "https://www.google.com"
    }

    val restoreTabsOnStartFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.RESTORE_TABS_ON_START] ?: true
    }

    suspend fun setSearchEngine(engine: String) {
        context.dataStore.edit { it[PreferencesKeys.SEARCH_ENGINE] = engine }
    }

    suspend fun setAdBlock(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.AD_BLOCK] = enabled }
    }

    suspend fun setDesktopMode(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.DESKTOP_MODE] = enabled }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[PreferencesKeys.THEME_MODE] = mode }
    }

    suspend fun setSafeBrowsing(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SAFE_BROWSING] = enabled }
    }

    suspend fun setJavascriptEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.JAVASCRIPT_ENABLED] = enabled }
    }

    suspend fun setHomepageUrl(url: String) {
        context.dataStore.edit { it[PreferencesKeys.HOMEPAGE_URL] = url }
    }

    suspend fun setRestoreTabsOnStart(restore: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.RESTORE_TABS_ON_START] = restore }
    }
}
