package com.tarun.eventfinder.ui.theme

import androidx.compose.ui.graphics.Color

// App brand palette (from UI specs) - Light Mode
val BluePrimary = Color(0xFF3B57A6)   // Home title & accents
val HeaderBlue = Color(0xFFE3ECFF)    // Top surfaces background (light mode)
val StripBlueGray = Color(0xFFF3F5FF) // Section strip background (light mode)
val TextGrayBlue = Color(0xFF2C3E7A)  // Tabs, placeholders, labels - darker blue shade
val TextBlueDark = Color(0xFF1E3A5F)  // Darker blue for text

// Dark Mode Colors
val HeaderBlueDark = Color(0xFF1A237E)    // Dark blue for headers in dark mode
val StripBlueGrayDark = Color(0xFF283593) // Dark blue-gray for strips in dark mode
val CardDark = Color(0xFF2C2C2C)          // Dark gray for cards in dark mode
val BackgroundDark = Color(0xFF121212)     // Dark background

// Fallback M3 roles when dynamic color is unavailable
val PrimaryLight = BluePrimary
val SecondaryLight = TextBlueDark
val TertiaryLight = Color(0xFF7D90D9)

val PrimaryDark = Color(0xFFB8C5F0)
val SecondaryDark = Color(0xFFB0B4BA)
val TertiaryDark = Color(0xFFAEC1FF)
