package com.ai.omnibrowser.data.repository

import android.content.Context
import com.ai.omnibrowser.data.model.BookmarkItem
import com.ai.omnibrowser.data.model.TabItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class BrowserRepository(context: Context) {
    private val prefs = context.getSharedPreferences("omni_browser_prefs", Context.MODE_PRIVATE)

    private val _tabs = MutableStateFlow(
        listOf(TabItem(url = "https://www.google.com", title = "Google"))
    )
    val tabs: StateFlow<List<TabItem>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow(_tabs.value.first().id)
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    private val _bookmarks = MutableStateFlow(
        listOf(
            BookmarkItem("Google", "https://www.google.com"),
            BookmarkItem("Wikipedia", "https://www.wikipedia.org"),
            BookmarkItem("GitHub", "https://github.com"),
            BookmarkItem("Reddit", "https://www.reddit.com")
        )
    )
    val bookmarks: StateFlow<List<BookmarkItem>> = _bookmarks.asStateFlow()

    private val _history = MutableStateFlow(
        listOf(
            BookmarkItem("Google Home", "https://www.google.com"),
            BookmarkItem("Wikipedia Main", "https://www.wikipedia.org")
        )
    )
    val history: StateFlow<List<BookmarkItem>> = _history.asStateFlow()

    fun addTab(isIncognito: Boolean = false) {
        val newTab = TabItem(
            url = "https://www.google.com",
            title = if (isIncognito) "Incognito Tab" else "New Tab",
            isIncognito = isIncognito
        )
        _tabs.value = _tabs.value + newTab
        _activeTabId.value = newTab.id
    }

    fun closeTab(tabId: String) {
        val currentTabs = _tabs.value
        if (currentTabs.size <= 1) {
            _tabs.value = listOf(TabItem(url = "https://www.google.com", title = "Google"))
            _activeTabId.value = _tabs.value.first().id
            return
        }
        val index = currentTabs.indexOfFirst { it.id == tabId }
        val updated = currentTabs.filter { it.id != tabId }
        _tabs.value = updated
        if (_activeTabId.value == tabId) {
            val newIndex = if (index > 0) index - 1 else 0
            _activeTabId.value = updated[newIndex].id
        }
    }

    fun switchTab(tabId: String) {
        _activeTabId.value = tabId
    }

    fun updateTabInfo(tabId: String, newUrl: String, newTitle: String, newProgress: Int) {
        _tabs.value = _tabs.value.map { tab ->
            if (tab.id == tabId) {
                tab.copy(url = newUrl, title = newTitle, progress = newProgress)
            } else tab
        }
        if (newUrl.isNotBlank() && newUrl != "about:blank") {
            val item = BookmarkItem(title = if (newTitle.isBlank()) newUrl else newTitle, url = newUrl)
            if (_history.value.none { it.url == newUrl }) {
                _history.value = listOf(item) + _history.value
            }
        }
    }

    fun addBookmark(title: String, url: String) {
        if (_bookmarks.value.none { it.url == url }) {
            _bookmarks.value = listOf(BookmarkItem(title, url)) + _bookmarks.value
        }
    }

    fun removeBookmark(url: String) {
        _bookmarks.value = _bookmarks.value.filter { it.url != url }
    }
}
