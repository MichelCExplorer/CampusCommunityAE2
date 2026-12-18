package ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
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
fun EventListScreen(
    events: List<CommunityEvent>,
    remainingCapacity: (CommunityEvent) -> Int,
    onReserve: (CommunityEvent) -> String,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var eventAwaitingConfirmation by remember { mutableStateOf<CommunityEvent?>(null) }
    val terms = query.trim().lowercase()
    val filtered = events.filter { event ->
        terms.isBlank() || listOf(event.title, event.category, event.organiser, event.date.toString())
            .any { it.lowercase().contains(terms) }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("COMMUNITY EVENTS", style = MaterialTheme.typography.h5)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search title, category, organiser, or date") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onBack) { Text("BACK TO STUDENT PORTAL") }

        if (filtered.isEmpty()) {
            Text(if (events.isEmpty()) "No events are available yet. Ask an administrator to add an event." else "No events match your search.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.eventId }) { event ->
                    val remaining = remainingCapacity(event)
                    Card(elevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("${event.title} (${event.eventId})", style = MaterialTheme.typography.h6)
                            Text("Category: ${event.category}  •  Organiser: ${event.organiser}")
                            Text("Date: ${event.date}  •  Time: ${event.time}")
                            Text("Location: ${event.location}")
                            Text("Capacity: ${event.maximumCapacity}  •  Remaining: $remaining  •  Status: ${event.status}")
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Button(
                                    enabled = event.status == EventStatus.UPCOMING && remaining > 0,
                                    onClick = { eventAwaitingConfirmation = event }
                                ) { Text("MAKE RESERVATION") }
                            }
                        }
                    }
                }
            }
        }
    }

    message?.let { result ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Reservation") },
            text = { Text(result) },
            confirmButton = { TextButton(onClick = { message = null }) { Text("OK") } }
        )
    }

    eventAwaitingConfirmation?.let { event ->
        AlertDialog(
            onDismissRequest = { eventAwaitingConfirmation = null },
            title = { Text("Confirm reservation") },
            text = {
                Text("Reserve a place at ${event.title}?\n\nDate: ${event.date}\nTime: ${event.time}\nLocation: ${event.location}\nPlaces remaining: ${remainingCapacity(event)}")
            },
            confirmButton = {
                TextButton(onClick = {
                    eventAwaitingConfirmation = null
                    message = onReserve(event)
                }) { Text("CONFIRM") }
            },
            dismissButton = {
                TextButton(onClick = { eventAwaitingConfirmation = null }) { Text("GO BACK") }
            }
        )
    }
}
