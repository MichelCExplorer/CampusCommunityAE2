package ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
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
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@Composable
fun EventFormScreen(
    event: CommunityEvent?,
    onSave: (CommunityEvent) -> Boolean,
    onBack: () -> Unit
) {
    var eventId by remember { mutableStateOf(event?.eventId ?: "E-${UUID.randomUUID().toString().take(8)}") }
    var title by remember { mutableStateOf(event?.title.orEmpty()) }
    var category by remember { mutableStateOf(event?.category.orEmpty()) }
    var organiser by remember { mutableStateOf(event?.organiser.orEmpty()) }
    var date by remember { mutableStateOf(event?.date?.toString().orEmpty()) }
    var time by remember { mutableStateOf(event?.time?.toString().orEmpty()) }
    var location by remember { mutableStateOf(event?.location.orEmpty()) }
    var capacity by remember { mutableStateOf(event?.maximumCapacity?.toString().orEmpty()) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(if (event == null) "ADD COMMUNITY EVENT" else "MODIFY COMMUNITY EVENT", style = MaterialTheme.typography.h5)
        OutlinedTextField(eventId, { eventId = it }, label = { Text("Event ID") }, enabled = event == null, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(category, { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(organiser, { organiser = it }, label = { Text("Organiser") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(time, { time = it }, label = { Text("Time (HH:MM)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(location, { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(capacity, { capacity = it.filter { character -> character.isDigit() } }, label = { Text("Maximum capacity") }, modifier = Modifier.fillMaxWidth())
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colors.error)
        Button(onClick = {
            val parsedDate = runCatching { LocalDate.parse(date.trim()) }.getOrNull()
            val parsedTime = runCatching { LocalTime.parse(time.trim()) }.getOrNull()
            val parsedCapacity = capacity.toIntOrNull()
            if (eventId.isBlank() || title.isBlank() || category.isBlank() || organiser.isBlank() ||
                location.isBlank() || parsedDate == null || parsedTime == null || parsedCapacity == null || parsedCapacity <= 0
            ) {
                message = "Enter all event details. Use date YYYY-MM-DD and time HH:MM."
            } else {
                val candidate = CommunityEvent(
                    eventId = eventId.trim(), title = title.trim(), category = category.trim(),
                    organiser = organiser.trim(), date = parsedDate, time = parsedTime,
                    location = location.trim(), maximumCapacity = parsedCapacity,
                    status = event?.status ?: EventStatus.UPCOMING
                )
                message = if (onSave(candidate)) "Event saved." else "Could not save. Check the event ID and reservation capacity."
            }
        }) { Text("SAVE EVENT") }
        Button(onClick = onBack) { Text("BACK") }
    }
}
