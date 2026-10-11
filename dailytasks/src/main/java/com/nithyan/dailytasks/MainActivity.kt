package com.nithyan.dailytasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nithyan.dailytasks.app.navigation.DailyTasksNavHost
import com.nithyan.dailytasks.ui.theme.JapaCounterTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JapaCounterTheme {
                DailyTasksNavHost()
            }
        }
    }
}
