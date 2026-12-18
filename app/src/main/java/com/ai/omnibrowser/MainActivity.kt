package com.ai.omnibrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ai.omnibrowser.navigation.NavGraph
import com.ai.omnibrowser.ui.theme.OmniBrowserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OmniBrowserTheme(darkTheme = true) {
                NavGraph()
            }
        }
    }
}
