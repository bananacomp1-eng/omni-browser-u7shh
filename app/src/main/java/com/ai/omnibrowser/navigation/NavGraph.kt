package com.ai.omnibrowser.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.ai.omnibrowser.data.repository.BrowserRepository
import com.ai.omnibrowser.ui.screens.BrowserScreen

@Composable
fun NavGraph() {
    val context = LocalContext.current
    val repository = remember { BrowserRepository(context) }
    BrowserScreen(repository = repository)
}
