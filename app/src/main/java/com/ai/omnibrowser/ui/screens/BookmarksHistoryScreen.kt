package com.ai.omnibrowser.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksHistoryScreen(
    viewModel: BrowserViewModel,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    val bookmarks by viewModel.bookmarks.collectAsState()
    val history by viewModel.history.collectAsState()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(if (selectedTab == 0) "Bookmarks" else "History") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (selectedTab == 1) {
                            IconButton(onClick = { viewModel.clearHistory() }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Clear History")
                            }
                        }
                    }
                )
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Bookmarks") },
                        icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("History") },
                        icon = { Icon(Icons.Rounded.History, contentDescription = null) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (selectedTab == 0) {
                if (bookmarks.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No bookmarks saved yet", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingVertical16()
                    ) {
                        items(bookmarks) { item ->
                            ListItem(
                                headlineContent = { Text(item.title) },
                                supportingContent = { Text(item.url) },
                                leadingContent = { Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                trailingContent = {
                                    IconButton(onClick = { viewModel.removeBookmark(item.id) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove")
                                    }
                                },
                                modifier = Modifier.clickable {
                                    viewModel.openNewTab(initialUrl = item.url)
                                    onOpenUrl(item.url)
                                }
                            )
                        }
                    }
                }
            } else {
                if (history.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No browsing history", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingVertical16()
                    ) {
                        items(history) { item ->
                            ListItem(
                                headlineContent = { Text(item.title) },
                                supportingContent = { Text(item.url) },
                                leadingContent = { Icon(Icons.Rounded.History, contentDescription = null) },
                                modifier = Modifier.clickable {
                                    viewModel.openNewTab(initialUrl = item.url)
                                    onOpenUrl(item.url)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaddingVertical16() = PaddingValues(vertical = 16.dp)
