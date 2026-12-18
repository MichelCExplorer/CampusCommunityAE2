package service

import model.CommunityEvent
import model.EventStatus
import model.ReservationStatus
import repository.EventRepository
import repository.ReservationRepository
import java.time.LocalDateTime

class AdminEventService(
    private val eventRepository: EventRepository,
    private val reservationRepository: ReservationRepository
) {
    fun addNewEvent(event: CommunityEvent): Boolean {
        if (!isValidEvent(event) || eventRepository.findEventById(event.eventId) != null) return false
        eventRepository.addEvent(event.copy(status = EventStatus.UPCOMING))
        return true
    }

    fun modifyEvent(event: CommunityEvent): Boolean {
        val existing = eventRepository.findEventById(event.eventId) ?: return false
        if (existing.status != EventStatus.UPCOMING || !isValidEvent(event)) return false
        if (event.maximumCapacity < reservationRepository.countActiveReservationsForEvent(event.eventId)) return false
        eventRepository.updateEvent(event.copy(status = existing.status))
        return true
    }

    fun cancelEvent(eventId: String): Boolean {
        val event = eventRepository.findEventById(eventId) ?: return false
        if (event.status != EventStatus.UPCOMING) return false
        eventRepository.updateEvent(event.copy(status = EventStatus.CANCELLED))
        reservationRepository.cancelActiveReservationsForEvent(eventId)
        return true
    }

    fun completePastEvents(now: LocalDateTime = LocalDateTime.now()) {
        eventRepository.findAllEvents()
            .filter { it.status == EventStatus.UPCOMING && !it.date.atTime(it.time).isAfter(now) }
            .forEach { event ->
                eventRepository.updateEvent(event.copy(status = EventStatus.COMPLETED))
                reservationRepository.updateActiveReservationsStatusForEvent(
                    event.eventId,
                    ReservationStatus.COMPLETED
                )
            }
    }

    private fun isValidEvent(event: CommunityEvent): Boolean =
        event.eventId.isNotBlank() &&
                event.title.isNotBlank() &&
                event.category.isNotBlank() &&
                event.organiser.isNotBlank() &&
                event.location.isNotBlank() &&
                event.maximumCapacity > 0 &&
                event.date.atTime(event.time).isAfter(LocalDateTime.now())
}
