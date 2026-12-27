package com.nithyan.giggletown

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.nithyan.giggletown.audio.rememberAudioEngine
import com.nithyan.giggletown.data.rememberToddlerSettings
import com.nithyan.giggletown.navigation.GiggleTownNavHost
import com.nithyan.giggletown.ui.theme.GiggleTownTheme

/**
 * Main Activity for GiggleTown ABCs & 1-100.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GiggleTownTheme {
                val audioEngine = rememberAudioEngine()
                val toddlerSettings = rememberToddlerSettings()

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    GiggleTownNavHost(
                        audioEngine = audioEngine,
                        toddlerSettings = toddlerSettings
                    )
                }
            }
        }
    }
}