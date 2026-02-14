package com.tarun.eventfinder.domain.model

import com.tarun.eventfinder.data.model.TmEvent
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Domain representation of an event for list/result views.
// Only contains fields needed for summary cards and favorites list.
// More detailed fields will live in an EventDetails model later.
data class EventSummary(
    val id: String,
    val name: String,
    val venue: String,
    val date: String,   // e.g. Aug 03, 2025
    val time: String,   // e.g. 5:30 PM
    val imageUrl: String,
    val segment: String
)

private val inputDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val outputDateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
private val inputTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
private val outputTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")

fun TmEvent.toEventSummary(): EventSummary {
    val idSafe = id ?: ""
    val nameSafe = name ?: "Unknown Event"
    val venueName = embedded?.venues?.firstOrNull()?.name ?: "Unknown Venue"
    val segmentName = classifications?.firstOrNull()?.segment?.name ?: "Unknown"

    val rawDate = dates?.start?.localDate
    val formattedDate = try {
        if (rawDate != null) LocalDate.parse(rawDate, inputDateFormatter).format(outputDateFormatter) else "Unknown Date"
    } catch (_: Exception) { "Unknown Date" }

    val rawTime = dates?.start?.localTime
    val formattedTime = try {
        if (rawTime != null) LocalTime.parse(rawTime).format(outputTimeFormatter) else ""
    } catch (_: Exception) { "" }

    val image = images?.firstOrNull()?.url ?: ""

    return EventSummary(
        id = idSafe,
        name = nameSafe,
        venue = venueName,
        date = formattedDate,
        time = formattedTime,
        imageUrl = image,
        segment = segmentName
    )
}
