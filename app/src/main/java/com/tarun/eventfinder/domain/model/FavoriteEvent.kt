package com.tarun.eventfinder.domain.model

data class FavoriteEvent(
    val event: EventSummary,
    val addedAt: Long // Unix timestamp in milliseconds
) {
    fun getTimeSinceAdded(): String {
        val now = System.currentTimeMillis()
        val diffMs = now - addedAt
        val diffMinutes = diffMs / (1000 * 60)
        val diffHours = diffMinutes / 60
        val diffDays = diffHours / 24

        return when {
            diffMinutes < 1 -> "Just now"
            diffMinutes < 60 -> "$diffMinutes minute${if (diffMinutes == 1L) "" else "s"} ago"
            diffHours < 24 -> "$diffHours hour${if (diffHours == 1L) "" else "s"} ago"
            diffDays < 30 -> "$diffDays day${if (diffDays == 1L) "" else "s"} ago"
            else -> "${diffDays / 30} month${if (diffDays / 30 == 1L) "" else "s"} ago"
        }
    }
}
