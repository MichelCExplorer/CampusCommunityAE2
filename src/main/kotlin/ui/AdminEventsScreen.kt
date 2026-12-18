package ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import model.CommunityEvent
import model.EventStatus

@Composable
fun AdminEventsScreen(
    events: List<CommunityEvent>,
    reservationCount: (CommunityEvent) -> Int,
    onAdd: () -> Unit,
    onEdit: (CommunityEvent) -> Unit,
    onCancel: (CommunityEvent) -> Boolean,
    onBack: () -> Unit
) {
    var filter by remember { mutableStateOf<EventStatus?>(null) }
    var message by remember { mutableStateOf("") }
    val visibleEvents = events.filter { filter == null || it.status == filter }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("EVENT MANAGEMENT", style = MaterialTheme.typography.h5)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAdd) { Text("ADD NEW EVENT") }
            Button(onClick = onBack) { Text("BACK TO ADMIN PORTAL") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { filter = null }) { Text("ALL") }
            EventStatus.values().forEach { status ->
                Button(onClick = { filter = status }) { Text(status.name) }
            }
        }
        if (message.isNotBlank()) Text(message)
        if (visibleEvents.isEmpty()) {
            Text("No events in this category.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visibleEvents, key = { it.eventId }) { event ->
                    val reservations = reservationCount(event)
                    val remaining = (event.maximumCapacity - reservations).coerceAtLeast(0)
                    Card(modifier = Modifier.fillMaxWidth(), elevation = 3.dp) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${event.title} (${event.eventId})", style = MaterialTheme.typography.h6)
                            Text("${event.category} • Organiser: ${event.organiser}")
                            Text("${event.date} at ${event.time} • ${event.location}")
                            Text("Capacity: ${event.maximumCapacity} • Reservations: $reservations • Remaining: $remaining • ${event.status}")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (event.status == EventStatus.UPCOMING) {
                                    Button(onClick = { onEdit(event) }) { Text("MODIFY") }
                                    Button(onClick = {
                                        message = if (onCancel(event)) "${event.title} cancelled." else "Could not cancel this event."
                                    }) { Text("CANCEL EVENT") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
