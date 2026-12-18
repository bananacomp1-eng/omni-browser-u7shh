package com.ai.omnibrowser.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "omni_settings")

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = application.dataStore

    object PreferencesKeys {
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val AD_BLOCK = booleanPreferencesKey("ad_block")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
        val SAFE_BROWSING = booleanPreferencesKey("safe_browsing")
    }

    val searchEngine: StateFlow<String> = dataStore.data
        .map { prefs -> prefs[PreferencesKeys.SEARCH_ENGINE] ?: "https://www.google.com/search?q=" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "https://www.google.com/search?q=")

    val adBlockEnabled: StateFlow<Boolean> = dataStore.data
        .map { prefs -> prefs[PreferencesKeys.AD_BLOCK] ?: true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val desktopModeEnabled: StateFlow<Boolean> = dataStore.data
        .map { prefs -> prefs[PreferencesKeys.DESKTOP_MODE] ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val safeBrowsingEnabled: StateFlow<Boolean> = dataStore.data
        .map { prefs -> prefs[PreferencesKeys.SAFE_BROWSING] ?: true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setSearchEngine(url: String) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[PreferencesKeys.SEARCH_ENGINE] = url
            }
        }
    }

    fun setAdBlock(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[PreferencesKeys.AD_BLOCK] = enabled
            }
        }
    }

    fun setDesktopMode(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[PreferencesKeys.DESKTOP_MODE] = enabled
            }
        }
    }

    fun setSafeBrowsing(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[PreferencesKeys.SAFE_BROWSING] = enabled
            }
        }
    }
}
