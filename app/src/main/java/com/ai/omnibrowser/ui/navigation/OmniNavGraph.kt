package com.ai.omnibrowser.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ai.omnibrowser.ui.screens.BookmarksHistoryScreen
import com.ai.omnibrowser.ui.screens.BrowserScreen
import com.ai.omnibrowser.ui.screens.DownloadsScreen
import com.ai.omnibrowser.ui.screens.SettingsScreen
import com.ai.omnibrowser.ui.screens.TabSwitcherScreen
import com.ai.omnibrowser.ui.viewmodel.BookmarksHistoryViewModel
import com.ai.omnibrowser.ui.viewmodel.BrowserViewModel
import com.ai.omnibrowser.ui.viewmodel.DownloadsViewModel
import com.ai.omnibrowser.ui.viewmodel.SettingsViewModel
import com.ai.omnibrowser.ui.viewmodel.TabSwitcherViewModel

sealed class Screen(val route: String) {
    object Browser : Screen("browser")
    object TabSwitcher : Screen("tab_switcher")
    object BookmarksHistory : Screen("bookmarks_history")
    object Downloads : Screen("downloads")
    object Settings : Screen("settings")
}

@Composable
fun OmniNavGraph() {
    val navController = rememberNavController()
    val browserViewModel: BrowserViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Browser.route) {
        composable(Screen.Browser.route) {
            BrowserScreen(
                viewModel = browserViewModel,
                onNavigateToTabs = { navController.navigate(Screen.TabSwitcher.route) },
                onNavigateToBookmarks = { navController.navigate(Screen.BookmarksHistory.route) },
                onNavigateToDownloads = { navController.navigate(Screen.Downloads.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.TabSwitcher.route) {
            val tabVm: TabSwitcherViewModel = viewModel()
            TabSwitcherScreen(
                viewModel = tabVm,
                onNavigateBack = { navController.popBackStack() },
                onTabSelected = { navController.popBackStack() }
            )
        }
        composable(Screen.BookmarksHistory.route) {
            val bhVm: BookmarksHistoryViewModel = viewModel()
            BookmarksHistoryScreen(
                viewModel = bhVm,
                onNavigateBack = { navController.popBackStack() },
                onUrlSelected = { url ->
                    browserViewModel.loadUrl(url)
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Downloads.route) {
            val dlVm: DownloadsViewModel = viewModel()
            DownloadsScreen(
                viewModel = dlVm,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            val stVm: SettingsViewModel = viewModel()
            SettingsScreen(
                viewModel = stVm,
                browserViewModel = browserViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
