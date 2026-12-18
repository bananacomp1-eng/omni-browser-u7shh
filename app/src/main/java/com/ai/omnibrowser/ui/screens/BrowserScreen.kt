package com.ai.omnibrowser.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.ai.omnibrowser.ui.theme.DarkBackground
import com.ai.omnibrowser.ui.theme.DarkCard
import com.ai.omnibrowser.ui.theme.DarkCardElevated
import com.ai.omnibrowser.ui.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    onNavigateTabSwitcher: () -> Unit,
    onNavigateBookmarks: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateDownloads: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    val currentUrl by viewModel.currentUrl.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val isBookmarked by viewModel.isBookmarked.collectAsState()

    var searchQuery by remember(currentUrl) { mutableStateOf(currentUrl) }
    var showMenu by remember { mutableStateOf(false) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    val isHome = currentUrl == "https://www.google.com"

    BackHandler(enabled = canGoBack) {
        webViewInstance?.goBack()
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            Column(modifier = Modifier.background(DarkBackground)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { viewModel.loadUrl("https://www.google.com") }) {
                        Icon(Icons.Rounded.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.onBackground)
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = DarkCardElevated,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .padding(horizontal = 4.dp),
                        onClick = { }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { viewModel.loadUrl(searchQuery) }),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.toggleBookmark() }, modifier = Modifier.size(24.dp)) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            onClick = onNavigateTabSwitcher,
                            shape = RoundedCornerShape(8.dp),
                            color = DarkCardElevated,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = tabs.size.toString(),
                                    style = MaterialTheme.colorScheme.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onBackground)
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(DarkCard)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New tab") },
                                    onClick = {
                                        showMenu = false
                                        viewModel.createNewTab()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("New Incognito tab") },
                                    onClick = {
                                        showMenu = false
                                        viewModel.createNewTab(incognito = true)
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Bookmarks") },
                                    onClick = {
                                        showMenu = false
                                        onNavigateBookmarks()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("History") },
                                    onClick = {
                                        showMenu = false
                                        onNavigateHistory()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Downloads") },
                                    onClick = {
                                        showMenu = false
                                        onNavigateDownloads()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    onClick = {
                                        showMenu = false
                                        onNavigateSettings()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) }
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = DarkCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { webViewInstance?.goBack() }, enabled = canGoBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = if (canGoBack) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { webViewInstance?.goForward() }, enabled = canGoForward) {
                        Icon(Icons.Rounded.ArrowForward, contentDescription = "Forward", tint = if (canGoForward) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { webViewInstance?.reload() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = onNavigateTabSwitcher) {
                        Icon(Icons.Rounded.Tab, contentDescription = "Tabs", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isHome) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                        Text(
                            text = "Omni",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Surface(
                            shape = RoundedCornerShape(32.dp),
                            color = DarkCardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                TextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search Google or type URL") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { viewModel.loadUrl(searchQuery) }),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        disabledContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val shortcuts = listOf("Google", "YouTube", "GitHub", "Reddit", "Wikipedia", "Twitter")
                            shortcuts.forEach { site ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(64.dp)
                                        .clickable {
                                            viewModel.loadUrl("https://www.${site.lowercase()}.com")
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(DarkCard),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(site.take(1), style = MaterialTheme.colorScheme.titleLarge, color = Color.White)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(site, style = MaterialTheme.colorScheme.bodyMedium, maxLines = 1, color = Color.White)
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Discover Feed", style = MaterialTheme.colorScheme.titleLarge, color = Color.White)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Welcome to Omni Browser, your ultra-fast, feature-rich privacy browser powered by Android Chromium WebView.", style = MaterialTheme.colorScheme.bodyMedium, color = TextSecondaryDark)
                            }
                        }
                    }
                }
            } else {
                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    url?.let {
                                        searchQuery = it
                                        viewModel.updatePageState(it, title ?: it, canGoBack(), canGoForward())
                                    }
                                    canGoBack = canGoBack()
                                    canGoForward = canGoForward()
                                }
                            }
                            loadUrl(currentUrl)
                            webViewInstance = this
                        }
                    },
                    update = { view ->
                        if (view.url != currentUrl) {
                            view.loadUrl(currentUrl)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
