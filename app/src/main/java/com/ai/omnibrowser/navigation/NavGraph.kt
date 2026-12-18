package com.ai.omnibrowser.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ai.omnibrowser.ui.screens.*
import com.ai.omnibrowser.ui.viewmodel.*

sealed class Screen(val route: String) {
    object Browser : Screen("browser")
    object TabSwitcher : Screen("tab_switcher")
    object BookmarksHistory : Screen("bookmarks_history")
    object Downloads : Screen("downloads")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Browser.route
    ) {
        composable(Screen.Browser.route) {
            val viewModel: BrowserViewModel = viewModel()
            BrowserScreen(
                viewModel = viewModel,
                onNavigateTabSwitcher = { navController.navigate(Screen.TabSwitcher.route) },
                onNavigateBookmarks = { navController.navigate(Screen.BookmarksHistory.route) },
                onNavigateHistory = { navController.navigate(Screen.BookmarksHistory.route) },
                onNavigateDownloads = { navController.navigate(Screen.Downloads.route) },
                onNavigateSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.TabSwitcher.route) {
            val viewModel: TabSwitcherViewModel = viewModel()
            TabSwitcherScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSelectTab = { tab ->
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.BookmarksHistory.route) {
            val viewModel: BookmarksHistoryViewModel = viewModel()
            BookmarksHistoryScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenUrl = { url ->
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Downloads.route) {
            val viewModel: DownloadsViewModel = viewModel()
            DownloadsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            val viewModel: SettingsViewModel = viewModel()
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
