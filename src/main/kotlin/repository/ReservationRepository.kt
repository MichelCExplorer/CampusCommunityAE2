package repository

import database.DatabaseHelper
import model.CommunityEvent
import model.EventStatus
import model.Reservation
import model.ReservationStatus
import model.Student
import java.time.LocalDate
import java.time.LocalTime

class ReservationRepository(private val dbHelper: DatabaseHelper) {
    fun addReservation(reservation: Reservation) {
        dbHelper.getConnection().use { connection ->
            connection.prepareStatement(
                "INSERT INTO reservations (reservationId, studentId, eventId, status) VALUES (?, ?, ?, ?)"
            ).use { statement ->
                statement.setString(1, reservation.reservationId)
                statement.setString(2, reservation.student.studentId)
                statement.setString(3, reservation.event.eventId)
                statement.setString(4, reservation.status.name)
                statement.executeUpdate()
            }
        }
    }

    fun updateReservationStatus(reservationId: String, newStatus: ReservationStatus) {
        dbHelper.getConnection().use { connection ->
            connection.prepareStatement(
                "UPDATE reservations SET status = ? WHERE reservationId = ?"
            ).use { statement ->
                statement.setString(1, newStatus.name)
                statement.setString(2, reservationId)
                statement.executeUpdate()
            }
        }
    }

    fun findAllReservations(): List<Reservation> = queryReservations("1 = 1", null)

    fun findAllReservationsForStudent(studentId: String): List<Reservation> =
        queryReservations("r.studentId = ?", studentId)

    fun findReservationById(reservationId: String): Reservation? =
        queryReservations("r.reservationId = ?", reservationId).firstOrNull()

    fun countActiveReservationsForEvent(eventId: String): Int = countReservations(
        "eventId = ? AND status = ?",
        eventId,
        ReservationStatus.ACTIVE.name
    )

    fun countReservationsForEvent(eventId: String): Int = countReservations(
        "eventId = ?",
        eventId,
        null
    )

    fun countReservationsForEvent(eventId: String, status: ReservationStatus): Int = countReservations(
        "eventId = ? AND status = ?",
        eventId,
        status.name
    )

    fun countEventCancelledReservations(): Int = dbHelper.getConnection().use { connection ->
        connection.prepareStatement("SELECT COUNT(*) FROM reservations WHERE status = ?").use { statement ->
            statement.setString(1, ReservationStatus.EVENT_CANCELLED.name)
            statement.executeQuery().use { result ->
                if (result.next()) result.getInt(1) else 0
            }
        }
    }

    fun cancelActiveReservationsForEvent(eventId: String) {
        updateActiveReservationsStatusForEvent(eventId, ReservationStatus.EVENT_CANCELLED)
    }

    fun updateActiveReservationsStatusForEvent(eventId: String, newStatus: ReservationStatus) {
        dbHelper.getConnection().use { connection ->
            connection.prepareStatement(
                "UPDATE reservations SET status = ? WHERE eventId = ? AND status = ?"
            ).use { statement ->
                statement.setString(1, newStatus.name)
                statement.setString(2, eventId)
                statement.setString(3, ReservationStatus.ACTIVE.name)
                statement.executeUpdate()
            }
        }
    }

    private fun countReservations(where: String, first: String, second: String?): Int =
        dbHelper.getConnection().use { connection ->
            connection.prepareStatement("SELECT COUNT(*) FROM reservations WHERE $where").use { statement ->
                statement.setString(1, first)
                if (second != null) statement.setString(2, second)
                statement.executeQuery().use { result ->
                    if (result.next()) result.getInt(1) else 0
                }
            }
        }

    private fun queryReservations(where: String, parameter: String?): List<Reservation> {
        val reservations = mutableListOf<Reservation>()
        val query = """
            SELECT r.reservationId AS r_id, r.status AS r_status,
                   s.studentId AS s_id, s.fullName AS s_name, s.course AS s_course,
                   s.email AS s_email, s.username AS s_username, s.password AS s_password,
                   e.eventId AS e_id, e.title AS e_title, e.category AS e_category,
                   e.organiser AS e_organiser, e.date AS e_date, e.time AS e_time,
                   e.location AS e_location, e.maximumCapacity AS e_capacity, e.status AS e_status
            FROM reservations r
            JOIN students s ON r.studentId = s.studentId
            JOIN community_events e ON r.eventId = e.eventId
            WHERE $where
            ORDER BY e.date, e.time
        """.trimIndent()
        dbHelper.getConnection().use { connection ->
            connection.prepareStatement(query).use { statement ->
                if (parameter != null) statement.setString(1, parameter)
                statement.executeQuery().use { result ->
                    while (result.next()) {
                        val student = Student(
                            studentId = result.getString("s_id"),
                            fullName = result.getString("s_name"),
                            course = result.getString("s_course"),
                            email = result.getString("s_email"),
                            username = result.getString("s_username"),
                            password = result.getString("s_password")
                        )
                        val event = CommunityEvent(
                            eventId = result.getString("e_id"),
                            title = result.getString("e_title"),
                            category = result.getString("e_category"),
                            organiser = result.getString("e_organiser"),
                            date = LocalDate.parse(result.getString("e_date")),
                            time = LocalTime.parse(result.getString("e_time")),
                            location = result.getString("e_location"),
                            maximumCapacity = result.getInt("e_capacity"),
                            status = EventStatus.valueOf(result.getString("e_status"))
                        )
                        reservations.add(
                            Reservation(
                                reservationId = result.getString("r_id"),
                                student = student,
                                event = event,
                                status = ReservationStatus.valueOf(result.getString("r_status"))
                            )
                        )
                    }
                }
            }
        }
        return reservations
    }
}
