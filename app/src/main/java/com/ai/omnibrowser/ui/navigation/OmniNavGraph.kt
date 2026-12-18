package com.ai.omnibrowser.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ai.omnibrowser.ui.screens.BookmarksHistoryScreen
import com.ai.omnibrowser.ui.screens.BrowserScreen
import com.ai.omnibrowser.ui.screens.DownloadsScreen
import com.ai.omnibrowser.ui.screens.SettingsScreen
import com.ai.omnibrowser.ui.screens.TabSwitcherScreen

sealed class Screen(val route: String) {
    object Browser : Screen("browser?url={url}") {
        fun createRoute(url: String = "") = "browser?url=${java.net.URLEncoder.encode(url, "UTF-8")}"
    }
    object TabSwitcher : Screen("tab_switcher")
    object BookmarksHistory : Screen("bookmarks_history")
    object Downloads : Screen("downloads")
    object Settings : Screen("settings")
}

@Composable
fun OmniNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Browser.route
    ) {
        composable(
            route = Screen.Browser.route,
            arguments = listOf(navArgument("url") { type = NavType.StringType; nullable = true; defaultValue = "" })
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
            val url = if (encodedUrl.isNotEmpty()) java.net.URLDecoder.decode(encodedUrl, "UTF-8") else ""
            BrowserScreen(navController = navController, initialUrl = url)
        }
        composable(Screen.TabSwitcher.route) {
            TabSwitcherScreen(navController = navController)
        }
        composable(Screen.BookmarksHistory.route) {
            BookmarksHistoryScreen(navController = navController)
        }
        composable(Screen.Downloads.route) {
            DownloadsScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}
