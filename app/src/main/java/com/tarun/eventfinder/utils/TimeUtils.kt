package com.tarun.eventfinder.utils

fun getTimeElapsed(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    val seconds = kotlin.math.max(0, diff / 1000)
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    
    return when {
        // Live counter for first 60 seconds - shows "1 second ago", "9 seconds ago", etc.
        seconds < 60 -> "$seconds ${if (seconds == 1L) "second" else "seconds"} ago"
        // After 60 seconds, switch to standard format
        minutes < 60 -> "$minutes ${if (minutes == 1L) "minute" else "minutes"} ago"
        hours < 24 -> "$hours ${if (hours == 1L) "hour" else "hours"} ago"
        days < 7 -> "$days ${if (days == 1L) "day" else "days"} ago"
        else -> "${days / 7} ${if (days / 7 == 1L) "week" else "weeks"} ago"
    }
}
