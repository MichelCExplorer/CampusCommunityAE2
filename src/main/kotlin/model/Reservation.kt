package model

data class Reservation(
    val reservationId: String,
    val student: Student,
    val event: CommunityEvent,
    val status: ReservationStatus
)
