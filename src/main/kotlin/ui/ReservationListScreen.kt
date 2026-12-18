package ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import model.EventStatus
import model.Reservation
import model.ReservationStatus
import java.time.LocalDateTime

@Composable
fun ReservationListScreen(
    reservations: List<Reservation>,
    onCancel: (Reservation) -> Boolean,
    onBack: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("MY RESERVATIONS", style = MaterialTheme.typography.h5)
        Button(onClick = onBack) { Text("BACK TO STUDENT PORTAL") }
        if (message.isNotBlank()) Text(message)

        if (reservations.isEmpty()) {
            Text("You have no reservations yet.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(reservations, key = { it.reservationId }) { reservation ->
                    val eventIsUpcoming = reservation.event.date.atTime(reservation.event.time)
                        .isAfter(LocalDateTime.now())
                    val cancellable = reservation.status == ReservationStatus.ACTIVE &&
                            eventIsUpcoming && reservation.event.status == EventStatus.UPCOMING
                    Card(modifier = Modifier.fillMaxWidth(), elevation = 3.dp) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(reservation.event.title, style = MaterialTheme.typography.h6)
                            Text("Reservation ID: ${reservation.reservationId}")
                            Text("${reservation.event.date} at ${reservation.event.time} • ${reservation.event.location}")
                            Text("Status: ${reservation.status}")
                            if (cancellable) {
                                Button(onClick = {
                                    val cancelled = onCancel(reservation)
                                    message = if (cancelled) "Reservation cancelled." else "This reservation can no longer be cancelled."
                                }) { Text("CANCEL RESERVATION") }
                            }
                        }
                    }
                }
            }
        }
    }
}
