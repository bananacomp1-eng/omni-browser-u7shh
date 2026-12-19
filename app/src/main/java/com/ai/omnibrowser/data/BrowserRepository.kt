package com.ai.omnibrowser.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mr_rr_browser_prefs")

class BrowserRepository(private val context: Context) {
    private val gson = Gson()

    private object Keys {
        val BOOKMARKS = stringPreferencesKey("bookmarks_list")
        val HISTORY = stringPreferencesKey("history_list")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val DESKTOP_MODE = stringPreferencesKey("desktop_mode")
        val AD_BLOCK = stringPreferencesKey("ad_block")
    }

    val searchEngineFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SEARCH_ENGINE] ?: "Google"
    }

    suspend fun setSearchEngine(engine: String) {
        context.dataStore.edit { prefs -> prefs[Keys.SEARCH_ENGINE] = engine }
    }

    val desktopModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DESKTOP_MODE]?.toBoolean() ?: false
    }

    suspend fun setDesktopMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.DESKTOP_MODE] = enabled.toString() }
    }

    val adBlockFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AD_BLOCK]?.toBoolean() ?: true
    }

    suspend fun setAdBlock(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AD_BLOCK] = enabled.toString() }
    }

    val bookmarksFlow: Flow<List<BookmarkItem>> = context.dataStore.data.map { prefs ->
        val json = prefs[Keys.BOOKMARKS]
        if (json.isNullOrEmpty()) {
            listOf(
                BookmarkItem(title = "Google", url = "https://www.google.com"),
                BookmarkItem(title = "GitHub", url = "https://www.github.com"),
                BookmarkItem(title = "Wikipedia", url = "https://www.wikipedia.org")
            )
        } else {
            val type = object : TypeToken<List<BookmarkItem>>() {}.type
            gson.fromJson(json, type)
        }
    }

    suspend fun addBookmark(bookmark: BookmarkItem) {
        context.dataStore.edit { prefs ->
            val json = prefs[Keys.BOOKMARKS]
            val type = object : TypeToken<MutableList<BookmarkItem>>() {}.type
            val list: MutableList<BookmarkItem> = if (json.isNullOrEmpty()) {
                mutableListOf(
                    BookmarkItem(title = "Google", url = "https://www.google.com"),
                    BookmarkItem(title = "GitHub", url = "https://www.github.com"),
                    BookmarkItem(title = "Wikipedia", url = "https://www.wikipedia.org")
                )
            } else {
                gson.fromJson(json, type)
            }
            list.add(0, bookmark)
            prefs[Keys.BOOKMARKS] = gson.toJson(list)
        }
    }

    suspend fun removeBookmark(id: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[Keys.BOOKMARKS]
            if (!json.isNullOrEmpty()) {
                val type = object : TypeToken<MutableList<BookmarkItem>>() {}.type
                val list: MutableList<BookmarkItem> = gson.fromJson(json, type)
                list.removeAll { it.id == id }
                prefs[Keys.BOOKMARKS] = gson.toJson(list)
            }
        }
    }

    val historyFlow: Flow<List<HistoryItem>> = context.dataStore.data.map { prefs ->
        val json = prefs[Keys.HISTORY]
        if (json.isNullOrEmpty()) {
            listOf(
                HistoryItem(title = "Mr.RR Browser Welcome", url = "https://www.google.com")
            )
        } else {
            val type = object : TypeToken<List<HistoryItem>>() {}.type
            gson.fromJson(json, type)
        }
    }

    suspend fun addHistory(history: HistoryItem) {
        context.dataStore.edit { prefs ->
            val json = prefs[Keys.HISTORY]
            val type = object : TypeToken<MutableList<HistoryItem>>() {}.type
            val list: MutableList<HistoryItem> = if (json.isNullOrEmpty()) {
                mutableListOf()
            } else {
                gson.fromJson(json, type)
            }
            list.removeAll { it.url == history.url }
            list.add(0, history)
            if (list.size > 100) list.removeAt(list.size - 1)
            prefs[Keys.HISTORY] = gson.toJson(list)
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.HISTORY)
        }
    }
}
