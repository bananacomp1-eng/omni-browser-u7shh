package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.repository.BrowserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)

    val searchEngine: StateFlow<String> = repository.searchEngineFlow.stateIn(viewModelScope, SharingStarted.Eagerly, "https://www.google.com/search?q=")
    val adBlock: StateFlow<Boolean> = repository.adBlockFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val desktopMode: StateFlow<Boolean> = repository.desktopModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val darkTheme: StateFlow<Boolean> = repository.darkThemeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun setSearchEngine(engine: String) {
        viewModelScope.launch { repository.setSearchEngine(engine) }
    }

    fun setAdBlock(enabled: Boolean) {
        viewModelScope.launch { repository.setAdBlock(enabled) }
    }

    fun setDesktopMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDesktopMode(enabled) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }
}
