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

    val tabs: StateFlow<List<TabEntity>> = repository.allTabs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun closeTab(tab: TabEntity) {
        viewModelScope.launch {
            repository.deleteTab(tab)
        }
    }

    fun closeAllTabs() {
        viewModelScope.launch {
            repository.deleteAllTabs()
        }
    }

    fun addNewTab(isIncognito: Boolean = false) {
        viewModelScope.launch {
            repository.insertTab(
                TabEntity(
                    url = "https://www.google.com",
                    title = if (isIncognito) "Incognito Tab" else "New Tab",
                    favicon = "",
                    isIncognito = isIncognito,
                    lastActive = System.currentTimeMillis()
                )
            )
        }
    }
}
