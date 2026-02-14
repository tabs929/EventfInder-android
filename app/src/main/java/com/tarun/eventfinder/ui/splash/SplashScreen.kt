package com.tarun.eventfinder.ui.splash

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.navigation.NavController
import com.tarun.eventfinder.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val isDarkMode = isSystemInDarkTheme()

    // On Android 12+ (API 31+), system splash screen handles it, so skip delay
    // On older versions, show splash for 1.5s
    LaunchedEffect(true) {
        val delayTime = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            0L // Android 12+ uses system splash screen
        } else {
            1500L // Older versions need app splash screen
        }
        delay(delayTime)
        navController.navigate("home") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        // Use the launcher foreground icon for splash screen
        Image(
            painter = painterResource(id = R.mipmap.ic_launcher_foreground),
            contentDescription = "Event Finder Logo",
            modifier = Modifier.size(200.dp)
        )
    }
}
