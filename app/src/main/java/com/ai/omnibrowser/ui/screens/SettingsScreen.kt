package com.ai.omnibrowser.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.ai.omnibrowser.ui.viewmodel.BrowserViewModel
import com.ai.omnibrowser.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    browserViewModel: BrowserViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val searchEngine by browserViewModel.searchEngine.collectAsState()
    val isDesktopMode by browserViewModel.isDesktopMode.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ListItem(
                headlineContent = { Text("Search Engine") },
                supportingContent = { Text(searchEngine) },
                leadingContent = { Icon(Icons.Rounded.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val next = when (searchEngine) {
                            "Google" -> "DuckDuckGo"
                            "DuckDuckGo" -> "Bing"
                            else -> "Google"
                        }
                        browserViewModel.setSearchEngine(next)
                        Toast.makeText(context, "Search engine set to $next", Toast.LENGTH_SHORT).show()
                    }
            )
            ListItem(
                headlineContent = { Text("Desktop Mode") },
                supportingContent = { Text("Request desktop websites by default") },
                leadingContent = { Icon(Icons.Rounded.Computer, contentDescription = null) },
                trailingContent = {
                    Switch(
                        checked = isDesktopMode,
                        onCheckedChange = { browserViewModel.toggleDesktopMode() }
                    )
                }
            )
            ListItem(
                headlineContent = { Text("Clear Browsing Data") },
                supportingContent = { Text("Delete history, cache and tabs") },
                leadingContent = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.clearBrowsingData {
                            Toast.makeText(context, "Browsing data cleared", Toast.LENGTH_SHORT).show()
                        }
                    }
            )
        }
    }
}
