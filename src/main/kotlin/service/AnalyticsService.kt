package service

import model.CommunityEvent
import model.EventStatus
import model.ReservationStatus
import repository.EventRepository
import repository.ReservationRepository

data class EventPopularity(
    val event: CommunityEvent,
    val reservations: Int,
    val capacityUsedPercent: Int,
    val remainingCapacity: Int
)

data class EventAnalytics(
    val completedEvents: List<EventPopularity>,
    val upcomingEvents: List<EventPopularity>,
    val cancelledEventCount: Int,
    val reservationsAffectedByCancellations: Int,
    val mostPopularCompleted: EventPopularity?,
    val leastPopularCompleted: EventPopularity?,
    val mostPopularUpcoming: EventPopularity?
)

class AnalyticsService(
    private val eventRepository: EventRepository,
    private val reservationRepository: ReservationRepository
) {
    fun getTotalEvents(): Int = eventRepository.findAllEvents().size

    fun getUpcomingEventCount(): Int = eventRepository.findAllEvents().count { it.status == EventStatus.UPCOMING }

    fun getCompletedEventCount(): Int = eventRepository.findAllEvents().count { it.status == EventStatus.COMPLETED }

    fun getCancelledEventCount(): Int = eventRepository.findAllEvents().count { it.status == EventStatus.CANCELLED }

    fun getAnalytics(): EventAnalytics {
        val events = eventRepository.findAllEvents()
        fun metric(event: CommunityEvent, activeOnly: Boolean): EventPopularity {
            val count = if (activeOnly) {
                reservationRepository.countActiveReservationsForEvent(event.eventId)
            } else if (event.status == EventStatus.COMPLETED) {
                reservationRepository.countReservationsForEvent(event.eventId, ReservationStatus.COMPLETED)
            } else {
                reservationRepository.countReservationsForEvent(event.eventId)
            }
            val percent = if (event.maximumCapacity <= 0) 0
            else ((count * 100.0) / event.maximumCapacity).toInt().coerceAtMost(100)
            return EventPopularity(
                event = event,
                reservations = count,
                capacityUsedPercent = percent,
                remainingCapacity = (event.maximumCapacity - count).coerceAtLeast(0)
            )
        }

        val completed = events.filter { it.status == EventStatus.COMPLETED }.map { metric(it, false) }
        val upcoming = events.filter { it.status == EventStatus.UPCOMING }.map { metric(it, true) }
        return EventAnalytics(
            completedEvents = completed,
            upcomingEvents = upcoming,
            cancelledEventCount = events.count { it.status == EventStatus.CANCELLED },
            reservationsAffectedByCancellations = reservationRepository.countEventCancelledReservations(),
            mostPopularCompleted = completed.maxByOrNull { it.reservations },
            leastPopularCompleted = completed.minByOrNull { it.reservations },
            mostPopularUpcoming = upcoming.maxByOrNull { it.reservations }
        )
    }
}
