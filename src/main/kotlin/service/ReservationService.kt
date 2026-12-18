package service

import model.EventStatus
import model.Reservation
import model.ReservationStatus
import repository.EventRepository
import repository.ReservationRepository
import java.time.LocalDateTime

class ReservationService(
    private val reservationRepository: ReservationRepository,
    private val eventRepository: EventRepository
) {
    fun createReservation(reservation: Reservation): Boolean {
        val event = eventRepository.findEventById(reservation.event.eventId) ?: return false
        if (event.status != EventStatus.UPCOMING || !event.date.atTime(event.time).isAfter(LocalDateTime.now())) {
            return false
        }

        val alreadyReserved = reservationRepository
            .findAllReservationsForStudent(reservation.student.studentId)
            .any { it.event.eventId == event.eventId && it.status == ReservationStatus.ACTIVE }
        if (alreadyReserved) return false

        if (remainingCapacity(event.eventId) <= 0) return false

        reservationRepository.addReservation(reservation.copy(event = event))
        return true
    }

    fun remainingCapacity(eventId: String): Int {
        val event = eventRepository.findEventById(eventId) ?: return 0
        val activeReservations = reservationRepository.countActiveReservationsForEvent(eventId)
        return (event.maximumCapacity - activeReservations).coerceAtLeast(0)
    }

    fun cancelStudentReservation(reservationId: String, studentId: String): Boolean {
        val reservation = reservationRepository.findReservationById(reservationId) ?: return false
        if (reservation.student.studentId != studentId || reservation.status != ReservationStatus.ACTIVE) return false

        val event = eventRepository.findEventById(reservation.event.eventId) ?: return false
        if (event.status != EventStatus.UPCOMING || !event.date.atTime(event.time).isAfter(LocalDateTime.now())) {
            return false
        }

        reservationRepository.updateReservationStatus(reservationId, ReservationStatus.USER_CANCELLED)
        return true
    }

    fun reservationsForStudent(studentId: String): List<Reservation> =
        reservationRepository.findAllReservationsForStudent(studentId)
}
