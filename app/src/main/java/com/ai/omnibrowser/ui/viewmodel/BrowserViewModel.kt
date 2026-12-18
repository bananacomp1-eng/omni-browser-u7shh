package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.model.BookmarkEntity
import com.ai.omnibrowser.data.model.DownloadEntity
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

    val tabs: StateFlow<List<TabEntity>> = repository.allTabs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val history: StateFlow<List<HistoryEntity>> = repository.allHistory.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val downloads: StateFlow<List<DownloadEntity>> = repository.allDownloads.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _currentTabId = MutableStateFlow<Long?>(null)
    val currentTabId: StateFlow<Long?> = _currentTabId.asStateFlow()

    private val _currentUrl = MutableStateFlow("https://www.google.com")
    val currentUrl: StateFlow<String> = _currentUrl.asStateFlow()

    private val _currentTitle = MutableStateFlow("Google")
    val currentTitle: StateFlow<String> = _currentTitle.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _progress = MutableStateFlow(0)
    val progress: StateFlow<Int> = _progress.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private val _canGoForward = MutableStateFlow(false)
    val canGoForward: StateFlow<Boolean> = _canGoForward.asStateFlow()

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked.asStateFlow()

    val searchEngine = repository.searchEngineFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "https://www.google.com/search?q=")
    val adBlock = repository.adBlockFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val desktopMode = repository.desktopModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val darkTheme = repository.darkThemeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        viewModelScope.launch {
            repository.allTabs.collect { list ->
                if (list.isEmpty()) {
                    createNewTab("https://www.google.com", false)
                } else if (_currentTabId.value == null) {
                    val first = list.last()
                    _currentTabId.value = first.id
                    _currentUrl.value = first.url
                    _currentTitle.value = first.title
                }
            }
        }
    }

    fun createNewTab(url: String = "https://www.google.com", isIncognito: Boolean = false) {
        viewModelScope.launch {
            val id = repository.insertTab(
                TabEntity(
                    url = url,
                    title = if (isIncognito) "Incognito Tab" else "New Tab",
                    favicon = "",
                    isIncognito = isIncognito,
                    lastActive = System.currentTimeMillis()
                )
            )
            _currentTabId.value = id
            _currentUrl.value = url
            _currentTitle.value = if (isIncognito) "Incognito Tab" else "New Tab"
            checkBookmarkStatus(url)
        }
    }

    fun selectTab(tabId: Long) {
        viewModelScope.launch {
            tabs.value.find { it.id == tabId }?.let { tab ->
                _currentTabId.value = tab.id
                _currentUrl.value = tab.url
                _currentTitle.value = tab.title
                checkBookmarkStatus(tab.url)
            }
        }
    }

    fun closeTab(tabId: Long) {
        viewModelScope.launch {
            val currentList = tabs.value
            val tab = currentList.find { it.id == tabId }
            if (tab != null) {
                repository.deleteTab(tab)
                if (_currentTabId.value == tabId) {
                    val remaining = currentList.filter { it.id != tabId }
                    if (remaining.isNotEmpty()) {
                        val next = remaining.last()
                        _currentTabId.value = next.id
                        _currentUrl.value = next.url
                        _currentTitle.value = next.title
                        checkBookmarkStatus(next.url)
                    } else {
                        createNewTab()
                    }
                }
            }
        }
    }

    fun loadUrl(url: String) {
        var formattedUrl = url.trim()
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            if (formattedUrl.contains(".") && !formattedUrl.contains(" ")) {
                formattedUrl = "https://$formattedUrl"
            } else {
                formattedUrl = searchEngine.value + android.net.Uri.encode(formattedUrl)
            }
        }
        _currentUrl.value = formattedUrl
        checkBookmarkStatus(formattedUrl)

        viewModelScope.launch {
            repository.insertHistory(
                HistoryEntity(title = _currentTitle.value, url = formattedUrl, visitedTime = System.currentTimeMillis())
            )
            _currentTabId.value?.let { id ->
                tabs.value.find { it.id == id }?.let { tab ->
                    repository.updateTab(tab.copy(url = formattedUrl, lastActive = System.currentTimeMillis()))
                }
            }
        }
    }

    fun updatePageState(url: String, title: String, canBack: Boolean, canForward: Boolean) {
        _currentUrl.value = url
        _currentTitle.value = title.ifEmpty { url }
        _canGoBack.value = canBack
        _canGoForward.value = canForward
        checkBookmarkStatus(url)

        viewModelScope.launch {
            _currentTabId.value?.let { id ->
                tabs.value.find { it.id == id }?.let { tab ->
                    repository.updateTab(tab.copy(url = url, title = title.ifEmpty { url }))
                }
            }
        }
    }

    fun setProgress(newProgress: Int) {
        _progress.value = newProgress
        _isLoading.value = newProgress < 100
    }

    fun toggleBookmark() {
        viewModelScope.launch {
            val url = _currentUrl.value
            val title = _currentTitle.value
            if (_isBookmarked.value) {
                bookmarks.value.find { it.url == url }?.let {
                    repository.deleteBookmark(it)
                }
                _isBookmarked.value = false
            } else {
                repository.insertBookmark(BookmarkEntity(title = title, url = url, timestamp = System.currentTimeMillis()))
                _isBookmarked.value = true
            }
        }
    }

    private fun checkBookmarkStatus(url: String) {
        viewModelScope.launch {
            _isBookmarked.value = repository.isBookmarked(url)
        }
    }

    fun toggleDesktopMode() {
        viewModelScope.launch {
            repository.setDesktopMode(!desktopMode.value)
        }
    }

    fun toggleAdBlock() {
        viewModelScope.launch {
            repository.setAdBlock(!adBlock.value)
        }
    }
}
