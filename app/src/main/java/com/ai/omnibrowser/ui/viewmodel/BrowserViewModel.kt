package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.model.BookmarkEntity
import com.ai.omnibrowser.data.model.HistoryEntity
import com.ai.omnibrowser.data.model.TabEntity
import com.ai.omnibrowser.data.repository.BrowserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)

    val tabs = repository.allTabs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val bookmarks = repository.allBookmarks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val history = repository.allHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val downloads = repository.allDownloads.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentUrl = MutableStateFlow("https://www.google.com")
    val currentUrl: StateFlow<String> = _currentUrl.asStateFlow()

    private val _currentTitle = MutableStateFlow("Google")
    val currentTitle: StateFlow<String> = _currentTitle.asStateFlow()

    private val _searchEngine = MutableStateFlow("Google")
    val searchEngine: StateFlow<String> = _searchEngine.asStateFlow()

    private val _isDesktopMode = MutableStateFlow(false)
    val isDesktopMode: StateFlow<Boolean> = _isDesktopMode.asStateFlow()

    init {
        viewModelScope.launch {
            val currentTabs = tabs.value
            if (currentTabs.isEmpty()) {
                repository.insertTab(TabEntity(title = "Google", url = "https://www.google.com"))
            }
        }
    }

    fun loadUrl(url: String) {
        val formatted = if (!url.startsWith("http://") && !url.startsWith("https://")) {
            val engine = when (_searchEngine.value) {
                "DuckDuckGo" -> "https://duckduckgo.com/?q="
                "Bing" -> "https://www.bing.com/search?q="
                else -> "https://www.google.com/search?q="
            }
            "$engine$url"
        } else {
            url
        }
        _currentUrl.value = formatted
        addHistory(_currentTitle.value, formatted)
    }

    fun updateTitle(title: String) {
        _currentTitle.value = title
    }

    fun setSearchEngine(engine: String) {
        _searchEngine.value = engine
    }

    fun toggleDesktopMode() {
        _isDesktopMode.value = !_isDesktopMode.value
    }

    fun addBookmark(title: String, url: String) {
        viewModelScope.launch {
            repository.insertBookmark(BookmarkEntity(title = title, url = url))
        }
    }

    fun addHistory(title: String, url: String) {
        viewModelScope.launch {
            repository.insertHistory(HistoryEntity(title = title, url = url))
        }
    }

    fun createNewTab(url: String = "https://www.google.com") {
        viewModelScope.launch {
            repository.insertTab(TabEntity(title = "New Tab", url = url))
            loadUrl(url)
        }
    }

    fun deleteTab(tab: TabEntity) {
        viewModelScope.launch {
            repository.deleteTab(tab)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
