package service

import model.CommunityEvent
import model.EventStatus
import repository.EventRepository

class EventService(private val eventRepository: EventRepository) {

    fun addNewEvent(event: CommunityEvent) {
        eventRepository.addEvent(event)
    }

    fun getAllEvents(): List<CommunityEvent> {
        return eventRepository.findAllEvents()
    }

    fun updateExistingEvent(event: CommunityEvent) {
        eventRepository.updateEvent(event)
    }

    fun getUpcomingEvents(): List<CommunityEvent> {
        return getAllEvents().filter { it.status == EventStatus.UPCOMING }
    }

    fun getCompletedEvents(): List<CommunityEvent> {
        return getAllEvents().filter { it.status == EventStatus.COMPLETED }
    }

    fun getCancelledEvents(): List<CommunityEvent> {
        return getAllEvents().filter { it.status == EventStatus.CANCELLED }
    }

    fun searchEvents(keyword: String): List<CommunityEvent> {
        val lowerKeyword = keyword.lowercase()
        return getAllEvents().filter {
            it.title.lowercase().contains(lowerKeyword) ||
                    it.category.lowercase().contains(lowerKeyword) ||
                    it.organiser.lowercase().contains(lowerKeyword) ||
                    it.date.toString().contains(keyword)
        }
    }
}
