import database.DatabaseHelper
import model.CommunityEvent
import model.EventStatus
import model.Reservation
import model.ReservationStatus
import model.Student
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import repository.EventRepository
import repository.ReservationRepository
import repository.StudentRepository
import service.EventService
import service.ReservationService
import service.StudentService
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class ReservationServiceTest {
    private val dbHelper = DatabaseHelper("jdbc:sqlite:build/test-reservations-${UUID.randomUUID()}.db")

    private val studentRepository = StudentRepository(dbHelper)
    private val eventRepository = EventRepository(dbHelper)
    private val reservationRepository = ReservationRepository(dbHelper)

    private val studentService = StudentService(studentRepository)
    private val eventService = EventService(eventRepository)
    private val reservationService = ReservationService(reservationRepository, eventRepository)

    @BeforeEach
    fun setupDatabase() {
        dbHelper.createTables()
    }

    @Test
    fun createsReservationSuccessfully() {
        val id = UUID.randomUUID().toString()
        val student = createStudent("S-$id")
        val event = createEvent("E-$id")

        assertTrue(studentService.registerNewStudent(student))
        eventService.addNewEvent(event)

        val reservation = Reservation(
            reservationId = "R-$id",
            student = student,
            event = event,
            status = ReservationStatus.ACTIVE
        )

        assertTrue(reservationService.createReservation(reservation))
    }

    @Test
    fun preventsDuplicateActiveReservationForSameEvent() {
        val id = UUID.randomUUID().toString()
        val student = createStudent("S-$id")
        val event = createEvent("E-$id")

        assertTrue(studentService.registerNewStudent(student))
        eventService.addNewEvent(event)

        val firstReservation = Reservation(
            reservationId = "R1-$id",
            student = student,
            event = event,
            status = ReservationStatus.ACTIVE
        )
        val duplicateReservation = Reservation(
            reservationId = "R2-$id",
            student = student,
            event = event,
            status = ReservationStatus.ACTIVE
        )

        assertTrue(reservationService.createReservation(firstReservation))
        assertFalse(reservationService.createReservation(duplicateReservation))
    }

    private fun createStudent(id: String) = Student(
        studentId = id,
        fullName = "Test Student",
        course = "Computer Science",
        email = "$id@uni.ac.uk",
        username = id,
        password = "test-password"
    )

    private fun createEvent(id: String) = CommunityEvent(
        eventId = id,
        title = "Python Workshop",
        category = "Academic",
        organiser = "Test Organiser",
        date = LocalDate.of(2027, 1, 15),
        time = LocalTime.of(14, 0),
        location = "Room 201",
        maximumCapacity = 30,
        status = EventStatus.UPCOMING
    )
}
