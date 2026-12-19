package com.ai.omnibrowser.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ai.omnibrowser.ui.screens.*

sealed class Screen(val route: String) {
    object Browser : Screen("browser")
    object TabSwitcher : Screen("tab_switcher")
    object BookmarksHistory : Screen("bookmarks_history/{initialTab}") {
        fun createRoute(initialTab: Int) = "bookmarks_history/$initialTab"
    }
    object Downloads : Screen("downloads")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val viewModel: BrowserViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Browser.route
    ) {
        composable(Screen.Browser.route) {
            BrowserScreen(
                viewModel = viewModel,
                onOpenTabs = { navController.navigate(Screen.TabSwitcher.route) },
                onOpenBookmarks = { navController.navigate(Screen.BookmarksHistory.createRoute(0)) },
                onOpenHistory = { navController.navigate(Screen.BookmarksHistory.createRoute(1)) },
                onOpenDownloads = { navController.navigate(Screen.Downloads.route) },
                onOpenSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.TabSwitcher.route) {
            TabSwitcherScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.BookmarksHistory.route) { backStackEntry ->
            val initialTabArg = backStackEntry.arguments?.getString("initialTab")?.toIntOrNull() ?: 0
            BookmarksHistoryScreen(
                viewModel = viewModel,
                initialTab = initialTabArg,
                onBack = { navController.popBackStack() },
                onOpenUrl = { navController.popBackStack() }
            )
        }
        composable(Screen.Downloads.route) {
            DownloadsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
