package com.ai.omnibrowser

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.ai.omnibrowser.data.local.OmniDatabase
import com.ai.omnibrowser.data.repository.BrowserRepository
import com.ai.omnibrowser.ui.navigation.OmniNavGraph
import com.ai.omnibrowser.ui.theme.OmniBrowserTheme
import com.ai.omnibrowser.ui.viewmodel.BookmarksHistoryViewModel
import com.ai.omnibrowser.ui.viewmodel.BrowserViewModel
import com.ai.omnibrowser.ui.viewmodel.DownloadsViewModel
import com.ai.omnibrowser.ui.viewmodel.SettingsViewModel
import com.ai.omnibrowser.ui.viewmodel.TabSwitcherViewModel
import com.ai.omnibrowser.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Handle granted / denied permissions if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkAndRequestPermissions()

        val database = OmniDatabase.getInstance(applicationContext)
        val repository = BrowserRepository(database, applicationContext)
        val factory = ViewModelFactory(repository, applicationContext)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            val themeMode by settingsViewModel.themeMode.collectAsState()

            val useDarkTheme = when (themeMode) {
                "Dark" -> true
                "Light" -> false
                else -> isSystemInDarkTheme()
            }

            OmniBrowserTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val browserViewModel: BrowserViewModel = viewModel(factory = factory)
                    val tabSwitcherViewModel: TabSwitcherViewModel = viewModel(factory = factory)
                    val bookmarksHistoryViewModel: BookmarksHistoryViewModel = viewModel(factory = factory)
                    val downloadsViewModel: DownloadsViewModel = viewModel(factory = factory)

                    OmniNavGraph(
                        navController = navController,
                        browserViewModel = browserViewModel,
                        tabSwitcherViewModel = tabSwitcherViewModel,
                        bookmarksHistoryViewModel = bookmarksHistoryViewModel,
                        downloadsViewModel = downloadsViewModel,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}
