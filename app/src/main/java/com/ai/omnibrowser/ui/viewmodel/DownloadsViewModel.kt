package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.omnibrowser.data.model.DownloadEntity
import com.ai.omnibrowser.data.repository.BrowserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DownloadsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)

    val downloads: StateFlow<List<DownloadEntity>> = repository.allDownloads.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )
}
