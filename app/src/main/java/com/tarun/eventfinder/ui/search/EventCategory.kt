package com.tarun.eventfinder.ui.search

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class EventCategory(
    val label: String,
    private val segments: Set<String>,
    val accentColor: Color,
    val icon: ImageVector
) {
    All(
        label = "All",
        segments = emptySet(),
        accentColor = Color(0xFF3B57A6),
        icon = Icons.Outlined.Search
    ),
    Music(
        label = "Music",
        segments = setOf("Music"),
        accentColor = Color(0xFF7A3E9D),
        icon = Icons.AutoMirrored.Outlined.QueueMusic
    ),
    Sports(
        label = "Sports",
        segments = setOf("Sports"),
        accentColor = Color(0xFF0B6E4F),
        icon = Icons.Outlined.SportsSoccer
    ),
    Arts(
        label = "Arts & Theatre",
        segments = setOf("Arts & Theatre", "Arts & Theater", "Arts"),
        accentColor = Color(0xFFB15E23),
        icon = Icons.Outlined.TheaterComedy
    ),
    Film(
        label = "Film",
        segments = setOf("Film", "Film & Media"),
        accentColor = Color(0xFF3F5B7F),
        icon = Icons.Outlined.Movie
    ),
    Misc(
        label = "Miscellaneous",
        segments = setOf("Miscellaneous"),
        accentColor = Color(0xFF54626F),
        icon = Icons.Outlined.Category
    ),
    Unknown(
        label = "Unknown",
        segments = setOf("Undefined"),
        accentColor = Color(0xFF9E9E9E),
        icon = Icons.Outlined.Category
    );

    fun matches(segment: String?): Boolean {
        if (this == All) return true
        val normalized = segment?.trim()?.lowercase() ?: return false
        return segments.any { normalized == it.lowercase() }
    }

    companion object {
        val tabs: List<EventCategory> = values().filter { it != Unknown }

        fun fromSegment(segment: String?): EventCategory {
            val normalized = segment?.trim()?.lowercase() ?: return Unknown
            return values().firstOrNull { it != All && it.matches(normalized) } ?: Unknown
        }
    }
}
