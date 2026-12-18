package com.ai.mrrbrowser.ui.screens

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

data class TabState(
    val id: String,
    var title: String,
    var url: String,
    val isIncognito: Boolean,
    val webView: WebView
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen() {
    val context = LocalContext.mainExecutor // or context
    val actualContext = LocalContext.current
    
    val tabs = remember { mutableStateListOf<TabState>() }
    var activeTabId by remember { mutableStateOf("") }
    
    // Initialize first tab if empty
    if (tabs.isEmpty()) {
        val initialWebView = WebView(actualContext).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
        }
        val firstTab = TabState(
            id = System.currentTimeMillis().toString(),
            title = "New Tab",
            url = "https://www.google.com",
            isIncognito = false,
            webView = initialWebView
        )
        tabs.add(firstTab)
        activeTabId = firstTab.id
        initialWebView.loadUrl(firstTab.url)
    }

    val currentTab = tabs.find { it.id == activeTabId } ?: tabs.first()

    var urlInput by remember(currentTab.url) { mutableStateOf(currentTab.url) }
    var progress by remember { mutableStateOf(0) }
    var isMenuExpanded by remember { mutableStateOf(false) }
    var isTabSwitcherOpen by remember { mutableStateOf(false) }
    var isSearchFocused by remember { mutableStateOf(false) }

    // Dummy search suggestions
    val suggestions = listOf(
        "https://www.google.com",
        "https://www.github.com",
        "https://www.wikipedia.org",
        "https://www.stackoverflow.com",
        "https://news.ycombinator.com"
    ).filter { it.contains(urlInput, ignoreCase = true) && urlInput.isNotBlank() && urlInput != currentTab.url }

    BackHandler(enabled = currentTab.webView.canGoBack()) {
        currentTab.webView.goBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Top Omnibox / Toolbar
        Surface(
            tonalElevation = 3.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentTab.isIncognito) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Incognito",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp).size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Secure",
                            tint = Color(0xFF34A853),
                            modifier = Modifier.padding(end = 8.dp).size(20.dp)
                        )
                    }

                    TextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        placeholder = { Text("Search or type URL") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        trailingIcon = {
                            if (urlInput.isNotEmpty()) {
                                IconButton(onClick = { urlInput = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                val formattedUrl = if (URLUtil.isValidUrl(urlInput)) {
                                    urlInput
                                } else if (urlInput.contains(".") && !urlInput.contains(" ")) {
                                    "https://$urlInput"
                                } else {
                                    "https://www.google.com/search?q=${Uri.encode(urlInput)}"
                                }
                                currentTab.url = formattedUrl
                                currentTab.webView.loadUrl(formattedUrl)
                                isSearchFocused = false
                            }
                        )
                    )

                    // Tab Switcher Button
                    Box(modifier = Modifier.padding(start = 4.dp)) {
                        IconButton(onClick = { isTabSwitcherOpen = true }) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabs.size.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Menu Button
                    IconButton(onClick = { isMenuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("New Tab") },
                            onClick = {
                                isMenuExpanded = false
                                val newWebView = WebView(actualContext).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                }
                                val newTab = TabState(
                                    id = System.currentTimeMillis().toString(),
                                    title = "New Tab",
                                    url = "https://www.google.com",
                                    isIncognito = false,
                                    webView = newWebView
                                )
                                tabs.add(newTab)
                                activeTabId = newTab.id
                                newWebView.loadUrl(newTab.url)
                            },
                            leadingIcon = { Icon(Icons.Default.Add, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("New Incognito Tab") },
                            onClick = {
                                isMenuExpanded = false
                                val newWebView = WebView(actualContext).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                }
                                val newTab = TabState(
                                    id = System.currentTimeMillis().toString(),
                                    title = "Incognito Tab",
                                    url = "https://www.google.com",
                                    isIncognito = true,
                                    webView = newWebView
                                )
                                tabs.add(newTab)
                                activeTabId = newTab.id
                                newWebView.loadUrl(newTab.url)
                            },
                            leadingIcon = { Icon(Icons.Default.Lock, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Bookmarks") },
                            onClick = {
                                isMenuExpanded = false
                                Toast.makeText(actualContext, "Saved to Bookmarks", Toast.LENGTH_SHORT).show()
                            },
                            leadingIcon = { Icon(Icons.Default.Bookmark, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Downloads") },
                            onClick = {
                                isMenuExpanded = false
                                Toast.makeText(actualContext, "No active downloads", Toast.LENGTH_SHORT).show()
                            },
                            leadingIcon = { Icon(Icons.Default.Download, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Settings") },
                            onClick = {
                                isMenuExpanded = false
                                Toast.makeText(actualContext, "Settings opened", Toast.LENGTH_SHORT).show()
                            },
                            leadingIcon = { Icon(Icons.Default.Settings, null) }
                        )
                    }
                }

                if (progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Main Content Area
        Box(modifier = Modifier.weight(1f)) {
            if (isTabSwitcherOpen) {
                // Tab Switcher Overlay
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Open Tabs (${tabs.size})",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                val newWebView = WebView(actualContext).apply {
                                    settings.javaScriptEnabled = true
                                }
                                val newTab = TabState(
                                    id = System.currentTimeMillis().toString(),
                                    title = "New Tab",
                                    url = "https://www.google.com",
                                    isIncognito = false,
                                    webView = newWebView
                                )
                                tabs.add(newTab)
                                activeTabId = newTab.id
                                newWebView.loadUrl(newTab.url)
                            }) {
                                Icon(Icons.Default.Add, contentDescription = "Add Tab")
                            }
                            IconButton(onClick = { isTabSwitcherOpen = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close Switcher")
                            }
                        }

                        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 16.dp)) {
                            items(tabs, key = { it.id }) { tab ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable {
                                            activeTabId = tab.id
                                            isTabSwitcherOpen = false
                                            urlInput = tab.url
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    tonalElevation = if (tab.id == activeTabId) 6.dp else 2.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tab.title.ifEmpty { "New Tab" },
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = tab.url,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (tabs.size > 1) {
                                            IconButton(onClick = {
                                                if (tabs.size > 1) {
                                                    val index = tabs.indexOf(tab)
                                                    tabs.remove(tab)
                                                    if (activeTabId == tab.id) {
                                                        activeTabId = tabs.maxOf { it.id } // switch to another
                                                    }
                                                }
                                            }) {
                                                Icon(Icons.Default.Close, contentDescription = "Close Tab")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // WebView Container
                AndroidView(
                    factory = { currentTab.webView },
                    modifier = Modifier.fillMaxSize(),
                    update = { webView ->
                        currentTab.webView.webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                url?.let {
                                    currentTab.url = it
                                    urlInput = it
                                }
                                view?.title?.let {
                                    currentTab.title = it
                                }
                            }
                        }
                        currentTab.webView.webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }
                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                super.onReceivedTitle(view, title)
                                title?.let { currentTab.title = it }
                            }
                        }
                        currentTab.webView.setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
                            try {
                                val request = DownloadManager.Request(Uri.parse(url)).apply {
                                    setMimeType(mimetype)
                                    addRequestHeader("User-Agent", userAgent)
                                    setDescription("Downloading file...")
                                    setTitle(URLUtil.guessFileName(url, contentDisposition, mimetype))
                                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, contentDisposition, mimetype))
                                }
                                val dm = actualContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                dm.enqueue(request)
                                Toast.makeText(actualContext, "Downloading...", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(actualContext, "Download failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )

                // Search Suggestions Overlay dropdown
                AnimatedVisibility(
                    visible = suggestions.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        tonalElevation = 8.dp,
                        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                    ) {
                        LazyColumn {
                            items(suggestions) { suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            urlInput = suggestion
                                            currentTab.url = suggestion
                                            currentTab.webView.loadUrl(suggestion)
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 16.dp)
                                    )
                                    Text(text = suggestion, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Navigation Bar (Chrome Mobile style)
        Surface(
            tonalElevation = 3.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (currentTab.webView.canGoBack()) currentTab.webView.goBack() },
                    enabled = currentTab.webView.canGoBack(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }

                IconButton(
                    onClick = { if (currentTab.webView.canGoForward()) currentTab.webView.goForward() },
                    enabled = currentTab.webView.canGoForward(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Forward")
                }

                IconButton(
                    onClick = { currentTab.webView.reload() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reload")
                }

                IconButton(
                    onClick = {
                        val homeUrl = "https://www.google.com"
                        currentTab.url = homeUrl
                        urlInput = homeUrl
                        currentTab.webView.loadUrl(homeUrl)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Home, contentDescription = "Home")
                }

                IconButton(
                    onClick = { isTabSwitcherOpen = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Tab, contentDescription = "Tabs")
                }
            }
        }
    }
}
