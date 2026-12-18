package com.ai.omnibrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ai.omnibrowser.ui.navigation.OmniNavGraph
import com.ai.omnibrowser.ui.theme.OmniBrowserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OmniBrowserTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    OmniNavGraph()
                }
            }
        }
    }
}
