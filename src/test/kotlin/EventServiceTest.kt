import database.DatabaseHelper
import model.CommunityEvent
import model.EventStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import repository.EventRepository
import service.EventService
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class EventServiceTest {
    private val dbHelper = DatabaseHelper("jdbc:sqlite:build/test-events-${UUID.randomUUID()}.db")
    private val eventRepository = EventRepository(dbHelper)
    private val eventService = EventService(eventRepository)

    @BeforeEach
    fun setupDatabase() {
        dbHelper.createTables()
    }

    @Test
    fun addNewEventSuccessfully() {
        val suffix = UUID.randomUUID().toString()
        val event = CommunityEvent(
            eventId = "E-$suffix",
            title = "Python Coding Workshop",
            category = "Academic",
            organiser = "Helen Moore",
            date = LocalDate.of(2027, 1, 15),
            time = LocalTime.of(14, 0),
            location = "Room 201",
            maximumCapacity = 30,
            status = EventStatus.UPCOMING
        )

        eventService.addNewEvent(event)

        val savedEvent = eventService.getAllEvents()
            .singleOrNull { it.eventId == event.eventId }

        assertEquals(event, savedEvent)
    }

    @Test
    fun filtersUpcomingEvents() {
        val suffix = UUID.randomUUID().toString()
        val upcomingEvent = CommunityEvent(
            eventId = "E-UPCOMING-$suffix",
            title = "Java Seminar",
            category = "Academic",
            organiser = "Mark Smith",
            date = LocalDate.of(2027, 2, 20),
            time = LocalTime.of(10, 0),
            location = "Room 105",
            maximumCapacity = 25,
            status = EventStatus.UPCOMING
        )
        val completedEvent = CommunityEvent(
            eventId = "E-COMPLETED-$suffix",
            title = "C++ Workshop",
            category = "Academic",
            organiser = "Lisa Brown",
            date = LocalDate.of(2026, 10, 5),
            time = LocalTime.of(13, 0),
            location = "Lab 3",
            maximumCapacity = 20,
            status = EventStatus.COMPLETED
        )

        eventService.addNewEvent(upcomingEvent)
        eventService.addNewEvent(completedEvent)

        val upcomingIds = eventService.getUpcomingEvents().map { it.eventId }

        assertTrue(upcomingEvent.eventId in upcomingIds)
        assertFalse(completedEvent.eventId in upcomingIds)
    }
}
