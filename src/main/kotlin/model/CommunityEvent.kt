package model

import java.time.LocalDate
import java.time.LocalTime

data class CommunityEvent(
    val eventId: String,
    val title: String,
    val category: String,
    val organiser: String,
    val date: LocalDate,
    val time: LocalTime,
    val location: String,
    val maximumCapacity: Int,
    val status: EventStatus
)
