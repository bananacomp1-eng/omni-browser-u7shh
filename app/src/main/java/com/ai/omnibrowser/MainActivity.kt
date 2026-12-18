package com.ai.omnibrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ai.omnibrowser.ui.navigation.OmniNavGraph
import com.ai.omnibrowser.ui.theme.OmniBrowserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OmniBrowserTheme {
                OmniNavGraph()
            }
        }
    }
}
