package com.ai.omnibrowser.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ai.omnibrowser.data.repository.BrowserRepository

class ViewModelFactory(
    private val repository: BrowserRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BrowserViewModel::class.java) -> {
                BrowserViewModel(repository, context) as T
            }
            modelClass.isAssignableFrom(TabSwitcherViewModel::class.java) -> {
                TabSwitcherViewModel(repository) as T
            }
            modelClass.isAssignableFrom(BookmarksHistoryViewModel::class.java) -> {
                BookmarksHistoryViewModel(repository) as T
            }
            modelClass.isAssignableFrom(DownloadsViewModel::class.java) -> {
                DownloadsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
