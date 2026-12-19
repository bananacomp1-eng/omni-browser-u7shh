package com.ai.omnibrowser.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)

    private val _tabs = MutableStateFlow(listOf(BrowserTab()))
    val tabs: StateFlow<List<BrowserTab>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow(_tabs.value.first().id)
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    val activeTab: StateFlow<BrowserTab?> = combine(_tabs, _activeTabId) { tabList, activeId ->
        tabList.find { it.id == activeId } ?: tabList.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Companion.Lazily, _tabs.value.first())

    private val _downloads = MutableStateFlow(
        listOf(
            DownloadItem(fileName = "mr_rr_setup.apk", url = "https://example.com/apk", mimeType = "application/vnd.android.package-archive", progress = 100, status = "Completed"),
            DownloadItem(fileName = "wallpaper_hd.png", url = "https://picsum.photos/800/600", mimeType = "image/png", progress = 100, status = "Completed")
        )
    )
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkItem>> = repository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.Companion.Lazily, emptyList())

    val history: StateFlow<List<HistoryItem>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.Companion.Lazily, emptyList())

    val searchEngine: StateFlow<String> = repository.searchEngineFlow
        .stateIn(viewModelScope, SharingStarted.Companion.Lazily, "Google")

    val desktopMode: StateFlow<Boolean> = repository.desktopModeFlow
        .stateIn(viewModelScope, SharingStarted.Companion.Lazily, false)

    val adBlock: StateFlow<Boolean> = repository.adBlockFlow
        .stateIn(viewModelScope, SharingStarted.Companion.Lazily, true)

    fun openNewTab(isIncognito: Boolean = false, initialUrl: String = "https://www.google.com") {
        val newTab = BrowserTab(url = initialUrl, title = if (isIncognito) "Incognito Tab" else "New Tab", isIncognito = isIncognito)
        _tabs.value = _tabs.value + newTab
        _activeTabId.value = newTab.id
    }

    fun closeTab(tabId: String) {
        val currentTabs = _tabs.value
        if (currentTabs.size <= 1) {
            // Keep at least one tab
            _tabs.value = listOf(BrowserTab())
            _activeTabId.value = _tabs.value.first().id
            return
        }
        val index = currentTabs.indexOfFirst { it.id == tabId }
        val updated = currentTabs.filter { it.id != tabId }
        _tabs.value = updated
        if (_activeTabId.value == tabId) {
            val newActiveIndex = if (index > 0) index - 1 else 0
            _activeTabId.value = updated[newActiveIndex.coerceIn(0, updated.size - 1)].id
        }
    }

    fun selectTab(tabId: String) {
        _activeTabId.value = tabId
    }

    fun updateTabUrl(tabId: String, url: String) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(url = url) else it }
    }

    fun updateTabTitle(tabId: String, title: String) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(title = title) else it }
    }

    fun updateTabProgress(tabId: String, progress: Int) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(progress = progress) else it }
    }

    fun updateTabNavState(tabId: String, canBack: Boolean, canForward: Boolean) {
        _tabs.value = _tabs.value.map { if (it.id == tabId) it.copy(canGoBack = canBack, canGoForward = canForward) else it }
    }

    fun addBookmark(title: String, url: String) {
        viewModelScope.launch {
            repository.addBookmark(BookmarkItem(title = title, url = url))
        }
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch {
            repository.removeBookmark(id)
        }
    }

    fun addHistory(title: String, url: String) {
        viewModelScope.launch {
            repository.addHistory(HistoryItem(title = title, url = url))
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun setSearchEngine(engine: String) {
        viewModelScope.launch { repository.setSearchEngine(engine) }
    }

    fun setDesktopMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDesktopMode(enabled) }
    }

    fun setAdBlock(enabled: Boolean) {
        viewModelScope.launch { repository.setAdBlock(enabled) }
    }

    fun addDownload(fileName: String, url: String, mimeType: String) {
        val item = DownloadItem(fileName = fileName, url = url, mimeType = mimeType, progress = 100, status = "Completed")
        _downloads.value = listOf(item) + _downloads.value
    }
}
