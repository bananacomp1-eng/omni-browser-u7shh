package com.ai.mrrbrowser.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ai.mrrbrowser.dataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class BrowserRepository(private val context: Context) {
    private val gson = Gson()

    companion object {
        private val BOOKMARKS_KEY = stringPreferencesKey("bookmarks_json")
        private val HISTORY_KEY = stringPreferencesKey("history_json")
        private val SEARCH_ENGINE_KEY = stringPreferencesKey("search_engine")
    }

    val searchEngineFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SEARCH_ENGINE_KEY] ?: "Google"
    }

    suspend fun setSearchEngine(engine: String) {
        context.dataStore.edit { prefs ->
            prefs[SEARCH_ENGINE_KEY] = engine
        }
    }

    val bookmarksFlow: Flow<List<BookmarkItem>> = context.dataStore.data.map { prefs ->
        val json = prefs[BOOKMARKS_KEY]
        if (json.isNullOrEmpty()) {
            listOf(
                BookmarkItem(UUID.randomUUID().toString(), "Google", "https://www.google.com"),
                BookmarkItem(UUID.randomUUID().toString(), "Wikipedia", "https://www.wikipedia.org"),
                BookmarkItem(UUID.randomUUID().toString(), "GitHub", "https://www.github.com")
            )
        } else {
            val type = object : TypeToken<List<BookmarkItem>>() {}.type
            gson.fromJson(json, type)
        }
    }

    suspend fun addBookmark(title: String, url: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[BOOKMARKS_KEY]
            val type = object : TypeToken<MutableList<BookmarkItem>>() {}.type
            val list: MutableList<BookmarkItem> = if (json.isNullOrEmpty()) {
                mutableListOf(
                    BookmarkItem(UUID.randomUUID().toString(), "Google", "https://www.google.com"),
                    BookmarkItem(UUID.randomUUID().toString(), "Wikipedia", "https://www.wikipedia.org"),
                    BookmarkItem(UUID.randomUUID().toString(), "GitHub", "https://www.github.com")
                )
            } else {
                gson.fromJson(json, type)
            }
            if (!list.any { it.url == url }) {
                list.add(0, BookmarkItem(UUID.randomUUID().toString(), title.ifEmpty { url }, url))
                prefs[BOOKMARKS_KEY] = gson.toJson(list)
            }
        }
    }

    suspend fun removeBookmark(id: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[BOOKMARKS_KEY]
            if (!json.isNullOrEmpty()) {
                val type = object : TypeToken<MutableList<BookmarkItem>>() {}.type
                val list: MutableList<BookmarkItem> = gson.fromJson(json, type)
                list.removeAll { it.id == id }
                prefs[BOOKMARKS_KEY] = gson.toJson(list)
            }
        }
    }

    val historyFlow: Flow<List<HistoryItem>> = context.dataStore.data.map { prefs ->
        val json = prefs[HISTORY_KEY]
        if (json.isNullOrEmpty()) {
            emptyList()
        } else {
            val type = object : TypeToken<List<HistoryItem>>() {}.type
            gson.fromJson(json, type)
        }
    }

    suspend fun addHistory(title: String, url: String) {
        if (url.startsWith("chrome://") || url.startsWith("about:")) return
        context.dataStore.edit { prefs ->
            val json = prefs[HISTORY_KEY]
            val type = object : TypeToken<MutableList<HistoryItem>>() {}.type
            val list: MutableList<HistoryItem> = if (json.isNullOrEmpty()) mutableListOf() else gson.fromJson(json, type)
            list.removeAll { it.url == url }
            list.add(0, HistoryItem(UUID.randomUUID().toString(), title.ifEmpty { url }, url))
            if (list.size > 100) list.removeAt(list.size - 1)
            prefs[HISTORY_KEY] = gson.toJson(list)
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { prefs ->
            prefs[HISTORY_KEY] = gson.toJson(emptyList<HistoryItem>())
        }
    }
}
