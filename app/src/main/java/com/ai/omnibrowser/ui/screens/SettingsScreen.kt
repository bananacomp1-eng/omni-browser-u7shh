package com.ai.omnibrowser.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: BrowserViewModel,
    onBack: () -> Unit
) {
    val searchEngine by viewModel.searchEngine.collectAsState()
    val desktopMode by viewModel.desktopMode.collectAsState()
    val adBlock by viewModel.adBlock.collectAsState()

    var showSearchEngineDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mr.RR Browser Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                ListItem(
                    headlineContent = { Text("Default Search Engine") },
                    supportingContent = { Text(searchEngine) },
                    modifier = Modifier.clickable { showSearchEngineDialog = true }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("Desktop Site Mode") },
                    supportingContent = { Text("Request desktop version of websites") },
                    trailingContent = {
                        Switch(
                            checked = desktopMode,
                            onCheckedChange = { viewModel.setDesktopMode(it) }
                        )
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("Ad Blocker") },
                    supportingContent = { Text("Block intrusive ads and trackers") },
                    trailingContent = {
                        Switch(
                            checked = adBlock,
                            onCheckedChange = { viewModel.setAdBlock(it) }
                        )
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("About Mr.RR Browser") },
                    supportingContent = { Text("Version 1.0.0 — Chrome-styled Mobile Experience") },
                    leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) }
                )
            }
        }

        if (showSearchEngineDialog) {
            AlertDialog(
                onDismissRequest = { showSearchEngineDialog = false },
                title = { Text("Choose Search Engine") },
                text = {
                    Column {
                        listOf("Google", "DuckDuckGo", "Bing").forEach { engine ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setSearchEngine(engine)
                                        showSearchEngineDialog = false
                                    }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(engine)
                                if (searchEngine == engine) {
                                    RadioButton(selected = true, onClick = null)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSearchEngineDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
