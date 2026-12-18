package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.model.TabEntity
import com.ai.omnibrowser.data.repository.BrowserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TabSwitcherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)

    val tabs: StateFlow<List<TabEntity>> = repository.tabs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun createTab(url: String = "https://www.google.com", title: String = "New Tab", isIncognito: Boolean = false) {
        viewModelScope.launch {
            repository.insertTab(TabEntity(url = url, title = title, isIncognito = isIncognito))
        }
    }

    fun deleteTab(id: Long) {
        viewModelScope.launch {
            repository.deleteTab(id)
        }
    }

    fun deleteAllTabs() {
        viewModelScope.launch {
            repository.deleteAllTabs()
        }
    }
}
