package com.ai.omnibrowser.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ai.omnibrowser.data.repository.BrowserRepository
import com.ai.omnibrowser.ui.screens.BrowserScreen
import com.ai.omnibrowser.ui.screens.TabSwitcherScreen

sealed class Screen(val route: String) {
    object Browser : Screen("browser")
    object TabSwitcher : Screen("tab_switcher")
}

@Composable
fun NavGraph() {
    val context = LocalContext.current
    val repository = remember { BrowserRepository(context) }
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Browser.route
    ) {
        composable(Screen.Browser.route) {
            BrowserScreen(
                repository = repository,
                onOpenTabSwitcher = { navController.navigate(Screen.TabSwitcher.route) }
            )
        }
        composable(Screen.TabSwitcher.route) {
            TabSwitcherScreen(
                repository = repository,
                onSelectTab = { navController.popBackStack() },
                onDismiss = { navController.popBackStack() }
            )
        }
    }
}
