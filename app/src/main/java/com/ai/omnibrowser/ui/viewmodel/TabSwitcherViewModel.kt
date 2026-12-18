package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.model.TabEntity
import com.ai.omnibrowser.data.repository.BrowserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TabSwitcherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)
    val tabs = repository.allTabs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun removeTab(tab: TabEntity) {
        viewModelScope.launch {
            repository.deleteTab(tab)
        }
    }

    fun addNewTab() {
        viewModelScope.launch {
            repository.insertTab(TabEntity(title = "New Tab", url = "https://www.google.com"))
        }
    }
}
