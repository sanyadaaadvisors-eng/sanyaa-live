package com.sanyaa.live

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sanyaa.live.ui.navigation.SanyaaNavGraph
import com.sanyaa.live.ui.theme.SanyaaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SanyaaTheme {
                SanyaaNavGraph()
            }
        }
    }
}
