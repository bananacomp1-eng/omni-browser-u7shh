package com.ai.omnibrowser.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
    data object Browser : Screen("browser")
    data object TabSwitcher : Screen("tab_switcher")
    data object BookmarksHistory : Screen("bookmarks_history")
    data object Downloads : Screen("downloads")
    data object Settings : Screen("settings")
}

@Composable
fun OmniNavGraph(
    navController: NavHostController,
    browserViewModel: BrowserViewModel,
    tabSwitcherViewModel: TabSwitcherViewModel,
    bookmarksHistoryViewModel: BookmarksHistoryViewModel,
    downloadsViewModel: DownloadsViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Browser.route,
        modifier = modifier
    ) {
        composable(
            route = Screen.Browser.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            BrowserScreen(
                viewModel = browserViewModel,
                onNavigateToTabSwitcher = {
                    navController.navigate(Screen.TabSwitcher.route)
                },
                onNavigateToBookmarks = {
                    bookmarksHistoryViewModel.setSelectedTab(0)
                    navController.navigate(Screen.BookmarksHistory.route)
                },
                onNavigateToHistory = {
                    bookmarksHistoryViewModel.setSelectedTab(1)
                    navController.navigate(Screen.BookmarksHistory.route)
                },
                onNavigateToDownloads = {
                    navController.navigate(Screen.Downloads.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(
            route = Screen.TabSwitcher.route,
            enterTransition = { slideInVertically(initialOffsetY = { it }) + fadeIn() },
            exitTransition = { slideOutVertically(targetOffsetY = { it }) + fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { slideOutVertically(targetOffsetY = { it }) + fadeOut() }
        ) {
            TabSwitcherScreen(
                viewModel = tabSwitcherViewModel,
                onSelectTab = { tabId ->
                    browserViewModel.selectTab(tabId)
                    navController.popBackStack()
                },
                onNewTab = { isIncognito ->
                    browserViewModel.createNewTab(isIncognito = isIncognito)
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.BookmarksHistory.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
        ) {
            BookmarksHistoryScreen(
                viewModel = bookmarksHistoryViewModel,
                onUrlSelected = { url ->
                    browserViewModel.loadUrl(url)
                    navController.popBackStack(Screen.Browser.route, inclusive = false)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Downloads.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
        ) {
            DownloadsScreen(
                viewModel = downloadsViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Settings.route,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
            exitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
        ) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
