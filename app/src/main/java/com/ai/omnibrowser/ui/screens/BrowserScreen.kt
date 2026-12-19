package com.ai.omnibrowser.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.ai.omnibrowser.data.BrowserTab
import kotlinx.coroutines.delay

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    onOpenTabs: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val desktopMode by viewModel.desktopMode.collectAsState()
    val searchEngine by viewModel.searchEngine.collectAsState()

    var urlInput by remember { mutableStateOf(activeTab?.url ?: "") }
    var showMenu by remember { mutableStateOf(false) }
    var showFindDialog by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }

    val keyboardController = LocalSoftwareKeyboardController.current

    // Keep urlInput in sync with activeTab URL when it changes externally
    LaunchedEffect(activeTab?.url) {
        activeTab?.url?.let {
            if (it != urlInput) urlInput = it
        }
    }

    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = activeTab?.canGoBack == true) {
        webViewRef.value?.goBack()
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Top Omnibox Bar
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    title = {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (activeTab?.isIncognito == true) Icons.Rounded.Security else Icons.Rounded.Lock,
                                    contentDescription = "Security",
                                    tint = if (activeTab?.isIncognito == true) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TextField(
                                    value = urlInput,
                                    onValueChange = { urlInput = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                    keyboardActions = KeyboardActions(
                                        onGo = {
                                            keyboardController?.hide()
                                            val finalUrl = formatUrl(urlInput, searchEngine)
                                            activeTab?.let { tab ->
                                                viewModel.updateTabUrl(tab.id, finalUrl)
                                                webViewRef.value?.loadUrl(finalUrl)
                                            }
                                        }
                                    ),
                                    textStyle = MaterialTheme.typography.bodyMedium
                                )
                                if (urlInput.isNotEmpty()) {
                                    IconButton(
                                        onClick = { urlInput = "" },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    },
                    actions = {
                        // Tab switcher button
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onOpenTabs() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabs.size.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Overflow Menu
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Menu")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New Tab") },
                                    onClick = {
                                        showMenu = false
                                        viewModel.openNewTab(isIncognito = false)
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("New Incognito Tab") },
                                    onClick = {
                                        showMenu = false
                                        viewModel.openNewTab(isIncognito = true)
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Security, contentDescription = null) }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Bookmarks") },
                                    onClick = {
                                        showMenu = false
                                        onOpenBookmarks()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("History") },
                                    onClick = {
                                        showMenu = false
                                        onOpenHistory()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Downloads") },
                                    onClick = {
                                        showMenu = false
                                        onOpenDownloads()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Find in page") },
                                    onClick = {
                                        showMenu = false
                                        showFindDialog = true
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Add Bookmark") },
                                    onClick = {
                                        showMenu = false
                                        activeTab?.let { viewModel.addBookmark(it.title, it.url) }
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    onClick = {
                                        showMenu = false
                                        onOpenSettings()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) }
                                )
                            }
                        }
                    }
                )

                // Progress Bar
                if ((activeTab?.progress ?: 100) < 100) {
                    LinearProgressIndicator(
                        progress = { (activeTab?.progress ?: 0) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { webViewRef.value?.goBack() },
                        enabled = activeTab?.canGoBack == true
                    ) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    IconButton(
                        onClick = { webViewRef.value?.goForward() },
                        enabled = activeTab?.canGoForward == true
                    ) {
                        Icon(Icons.Rounded.ArrowForward, contentDescription = "Forward")
                    }
                    IconButton(
                        onClick = {
                            val current = activeTab?.url ?: "https://www.google.com"
                            webViewRef.value?.loadUrl(current)
                        }
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reload")
                    }
                    IconButton(
                        onClick = {
                            viewModel.openNewTab(isIncognito = false, initialUrl = "https://www.google.com")
                        }
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = "Home")
                    }
                    IconButton(
                        onClick = { onOpenTabs() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .border(2.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabs.size.toString(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            activeTab?.let { currentTab ->
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false

                            if (desktopMode) {
                                settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    url?.let {
                                        viewModel.updateTabUrl(currentTab.id, it)
                                        urlInput = it
                                    }
                                    viewModel.updateTabNavState(currentTab.id, canGoBack(), canGoForward())
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    url?.let {
                                        viewModel.updateTabUrl(currentTab.id, it)
                                        viewModel.addHistory(view?.title ?: it, it)
                                    }
                                    view?.title?.let { viewModel.updateTabTitle(currentTab.id, it) }
                                    viewModel.updateTabNavState(currentTab.id, canGoBack(), canGoForward())
                                    viewModel.updateTabProgress(currentTab.id, 100)
                                }
                            }

                            webChromeClient = object : android.webkit.WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    viewModel.updateTabProgress(currentTab.id, newProgress)
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    super.onReceivedTitle(view, title)
                                    title?.let { viewModel.updateTabTitle(currentTab.id, it) }
                                }
                            }

                            loadUrl(currentTab.url)
                            webViewRef.value = this
                        }
                    },
                    update = { view ->
                        if (view.url != currentTab.url) {
                            view.loadUrl(currentTab.url)
                        }
                    }
                )
            }

            if (showFindDialog) {
                AlertDialog(
                    onDismissRequest = { showFindDialog = false },
                    title = { Text("Find in page") },
                    text = {
                        OutlinedTextField(
                            value = findQuery,
                            onValueChange = {
                                findQuery = it
                                webViewRef.value?.findAllAsync(it)
                            },
                            singleLine = true,
                            label = { Text("Search text") }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            webViewRef.value?.findNext(true)
                        }) {
                            Text("Next")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            webViewRef.value?.clearMatches()
                            showFindDialog = false
                        }) {
                            Text("Close")
                        }
                    }
                )
            }
        }
    }
}

private fun formatUrl(input: String, searchEngine: String): String {
    val trimmed = input.trim()
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        return trimmed
    }
    if (trimmed.contains(".") && !trimmed.contains(" ")) {
        return "https://$trimmed"
    }
    val encoded = android.net.Uri.encode(trimmed)
    return when (searchEngine) {
        "DuckDuckGo" -> "https://duckduckgo.com/?q=$encoded"
        "Bing" -> "https://www.bing.com/search?q=$encoded"
        else -> "https://www.google.com/search?q=$encoded"
    }
}
