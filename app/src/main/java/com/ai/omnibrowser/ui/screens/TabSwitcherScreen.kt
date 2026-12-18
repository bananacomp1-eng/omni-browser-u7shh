package com.ai.omnibrowser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ai.omnibrowser.data.model.TabEntity
import com.ai.omnibrowser.ui.theme.DarkBackground
import com.ai.omnibrowser.ui.theme.DarkCard
import com.ai.omnibrowser.ui.viewmodel.TabSwitcherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabSwitcherScreen(
    viewModel: TabSwitcherViewModel,
    onNavigateBack: () -> Unit,
    onSelectTab: (TabEntity) -> Unit
) {
    val tabs by viewModel.tabs.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Open Tabs (${tabs.size})", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.addNewTab() }) {
                        Icon(Icons.Rounded.Add, contentDescription = "New Tab", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.addNewTab() }) {
                Icon(Icons.Rounded.Add, contentDescription = "New Tab")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tabs) { tab ->
                Card(
                    onClick = { onSelectTab(tab) },
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    modifier = Modifier.height(180.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.colorScheme.labelLarge,
                                maxLines = 1,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.deleteTab(tab) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close Tab", modifier = Modifier.size(16.dp), tint = Color.White)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(DarkBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.url,
                                style = MaterialTheme.colorScheme.bodyMedium,
                                maxLines = 2,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}
