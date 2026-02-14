package com.tarun.eventfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.tarun.eventfinder.navigation.AppNavHost
import com.tarun.eventfinder.ui.theme.EventFinderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EventFinderTheme {
                val navController = rememberNavController()
                AppNavHost(navController)
            }
        }
    }
}
