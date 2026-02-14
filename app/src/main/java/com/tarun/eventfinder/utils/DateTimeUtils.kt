package com.tarun.eventfinder.utils



import java.time.LocalDate
import java.time.LocalTime
import java.time.Year
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

fun formatDate(date: String?): String {
    if (date.isNullOrEmpty()) return "Date TBA"

    return try {
        val d = LocalDate.parse(date)
        d.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    } catch (e: DateTimeParseException) {
        "Date TBA"
    }
}

fun formatTime(time: String?): String {
    if (time.isNullOrEmpty()) return "Time TBA"

    return try {
        val t = LocalTime.parse(time)
        t.format(DateTimeFormatter.ofPattern("h:mm a"))
    } catch (e: DateTimeParseException) {
        "Time TBA"
    }
}

fun formatDateTime(date: String?, time: String?): String {
    return "${formatDate(date)} • ${formatTime(time)}"
}

// Formats like:
// - if year is current: "Dec 3, 5:00 PM" or "Dec 3" (when time missing)
// - if year is different: "Jan 1, 2026, 3:00 PM" or "Jan 1, 2026"
fun formatSmartDateTime(date: String?, time: String?): String {
    if (date.isNullOrBlank()) return "Date TBA"
    val todayYear = Year.now().value
    return try {
        val d = LocalDate.parse(date)
        val datePart = if (d.year == todayYear) {
            d.format(DateTimeFormatter.ofPattern("MMM d"))
        } else {
            d.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
        }
        if (time.isNullOrBlank()) {
            datePart
        } else {
            val t = try { LocalTime.parse(time).format(DateTimeFormatter.ofPattern("h:mm a")) } catch (_: Exception) { null }
            if (t.isNullOrBlank()) datePart else "$datePart, $t"
        }
    } catch (_: Exception) {
        // Fallback to simple formatters
        if (time.isNullOrBlank()) formatDate(date) else "${formatDate(date)}, ${formatTime(time)}"
    }
}

fun formatPrice(min: Double?, max: Double?, currency: String?): String {
    if (min == null || max == null || currency == null) return "Price TBA"
    val m = "%.2f".format(min)
    val x = "%.2f".format(max)
    return "$$m - $$x $currency"
}

fun formatStatus(status: String?): String {
    return when (status?.lowercase()) {
        "onsale" -> "On Sale"
        "offsale" -> "Off Sale"
        "canceled" -> "Canceled"
        "rescheduled" -> "Rescheduled"
        "postponed" -> "Postponed"
        else -> "Status TBA"
    }
}

// Followers formatter: 122989098 -> 122.99M, 9876 -> 9.88K
fun formatFollowers(count: Int?): String {
    if (count == null) return "N/A"
    val c = count.toLong()
    return when {
        c >= 1_000_000 -> trimZeros("%.2fM".format(c / 1_000_000.0))
        c >= 1_000 -> trimZeros("%.2fK".format(c / 1_000.0))
        else -> c.toString()
    }
}

private fun trimZeros(s: String): String = s.replace(Regex("\\.?0+$"), "")
