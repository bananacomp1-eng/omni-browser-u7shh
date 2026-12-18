package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.repository.BrowserRepository
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)

    fun clearBrowsingData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearHistory()
            repository.clearAllTabs()
            onComplete()
        }
    }
}
