package com.ai.omnibrowser.ui.screens

import android.graphics.Bitmap
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.ai.omnibrowser.data.model.TabItem
import com.ai.omnibrowser.data.repository.BrowserRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(repository: BrowserRepository) {
    val context = LocalContext.current
    val tabs by repository.tabs.collectAsState()
    val activeTabId by repository.activeTabId.collectAsState()
    val bookmarks by repository.bookmarks.collectAsState()
    val history by repository.history.collectAsState()

    val activeTab = tabs.find { it.id == activeTabId } ?: tabs.first()

    var urlInput by remember(activeTab.id, activeTab.url) { mutableStateOf(activeTab.url) }
    var isEditingUrl by remember { mutableStateOf(false) }
    var showTabSwitcher by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var desktopMode by remember { mutableStateOf(false) }
    var adBlockEnabled by remember { mutableStateOf(true) }

    val webViewMap = remember { mutableMapOf<String, WebView>() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val currentWebView = webViewMap.getOrPut(activeTab.id) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    repository.updateTabInfo(activeTab.id, view?.url ?: activeTab.url, view?.title ?: activeTab.title, newProgress)
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    url?.let {
                        urlInput = it
                        repository.updateTabInfo(activeTab.id, it, view?.title ?: "Loading...", 10)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    url?.let {
                        repository.updateTabInfo(activeTab.id, it, view?.title ?: "Omni Browser", 100)
                    }
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url?.toString() ?: return false
                    if (adBlockEnabled && (url.contains("ads") || url.contains("doubleclick") || url.contains("analytics"))) {
                        return true
                    }
                    return false
                }
            }
            loadUrl(activeTab.url)
        }
    }

    LaunchedEffect(desktopMode) {
        val uaDesktop = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        val uaMobile = "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        currentWebView.settings.userAgentString = if (desktopMode) uaDesktop else uaMobile
        currentWebView.reload()
    }

    if (showTabSwitcher) {
        TabSwitcherScreen(
            tabs = tabs,
            activeTabId = activeTabId,
            onSelectTab = {
                repository.switchTab(it)
                showTabSwitcher = false
            },
            onCloseTab = { repository.closeTab(it) },
            onNewTab = {
                repository.addTab(isIncognito = false)
                showTabSwitcher = false
            },
            onNewIncognitoTab = {
                repository.addTab(isIncognito = true)
                showTabSwitcher = false
            },
            onDismiss = { showTabSwitcher = false }
        )
        return
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .fillMaxWidth()
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = if (activeTab.isIncognito) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth(0.885f)
                                .height(44.dp)
                                .clickable { isEditingUrl = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (activeTab.isIncognito) Icons.Outlined.VisibilityOff else Icons.Outlined.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (activeTab.isIncognito) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                }

                                if (isEditingUrl) {
                                    TextField(
                                        value = urlInput,
                                        onValueChange = { urlInput = it },
                                        modifier = Modifier.fillMaxWidth(),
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
                                                isEditingUrl = false
                                                keyboardController?.hide()
                                                val formattedUrl = if (URLUtil.isValidUrl(urlInput)) {
                                                    urlInput
                                                } else if (urlInput.contains(".") && !urlInput.contains(" ")) {
                                                    "https://$urlInput"
                                                } else {
                                                    "https://www.google.com/search?q=${java.net.URLEncoder.encode(urlInput, "UTF-8")}"
                                                }
                                                currentWebView.loadUrl(formattedUrl)
                                            }
                                        )
                                    )
                                } else {
                                    Text(
                                        text = activeTab.url,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New Tab") },
                                    onClick = {
                                        showMenu = false
                                        repository.addTab(false)
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.Add, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("New Incognito Tab") },
                                    onClick = {
                                        showMenu = false
                                        repository.addTab(true)
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.VisibilityOff, null) }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Bookmarks") },
                                    onClick = {
                                        showMenu = false
                                        showBookmarksDialog = true
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.Bookmark, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("History") },
                                    onClick = {
                                        showMenu = false
                                        showHistoryDialog = true
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.History, null) }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(if (desktopMode) "Mobile Site" else "Desktop Site") },
                                    onClick = {
                                        showMenu = false
                                        desktopMode = !desktopMode
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.Computer, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (adBlockEnabled) "Disable Ad-Block" else "Enable Ad-Block") },
                                    onClick = {
                                        showMenu = false
                                        adBlockEnabled = !adBlockEnabled
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.Shield, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    onClick = {
                                        showMenu = false
                                        showSettingsDialog = true
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.Settings, null) }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = if (activeTab.isIncognito) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    )
                )

                if (activeTab.progress > 0 && activeTab.progress < 100) {
                    LinearProgressIndicator(
                        progress = { activeTab.progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = Color.Transparent
                    )
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                color = if (activeTab.isIncognito) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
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
                        onClick = { if (currentWebView.canGoBack()) currentWebView.goBack() },
                        enabled = currentWebView.canGoBack()
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }

                    IconButton(
                        onClick = { if (currentWebView.canGoForward()) currentWebView.goForward() },
                        enabled = currentWebView.canGoForward()
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Forward")
                    }

                    IconButton(onClick = { currentWebView.reload() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }

                    IconButton(
                        onClick = {
                            repository.addBookmark(currentWebView.title ?: activeTab.url, currentWebView.url ?: activeTab.url)
                        }
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Add Bookmark")
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { showTabSwitcher = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${tabs.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                factory = { currentWebView },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    if (showBookmarksDialog) {
        AlertDialog(
            onDismissRequest = { showBookmarksDialog = false },
            title = { Text("Bookmarks") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(bookmarks) { b ->
                        ListItem(
                            headlineContent = { Text(b.title, fontWeight = FontWeight.Bold) },
                            supportingContent = { Text(b.url, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentWebView.loadUrl(b.url)
                                    showBookmarksDialog = false
                                },
                            trailingContent = {
                                IconButton(onClick = { repository.removeBookmark(b.url) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Remove")
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBookmarksDialog = false }) { Text("Close") }
            }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Browsing History") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(history) { h ->
                        ListItem(
                            headlineContent = { Text(h.title, fontWeight = FontWeight.Bold) },
                            supportingContent = { Text(h.url, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentWebView.loadUrl(h.url)
                                    showHistoryDialog = false
                                }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) { Text("Close") }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Omni Settings") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text("Search Engine") },
                        supportingContent = { Text("Google (Default)") }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Ad Protection") },
                        supportingContent = { Text(if (adBlockEnabled) "Active" else "Disabled") }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Clear Browsing Data") },
                        supportingContent = { Text("Cache, Cookies, and History") },
                        modifier = Modifier.clickable {
                            currentWebView.clearCache(true)
                            currentWebView.clearHistory()
                            showSettingsDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text("Done") }
            }
        )
    }
}
