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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import service.EventAnalytics
import service.EventPopularity

@Composable
fun AdminAnalyticsScreen(analytics: EventAnalytics, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("COMMUNITY EVENT ANALYTICS", style = MaterialTheme.typography.h5)
        Button(onClick = onBack) { Text("BACK TO ADMIN PORTAL") }
        Text("Cancelled events: ${analytics.cancelledEventCount}")
        Text("Reservations affected by event cancellations: ${analytics.reservationsAffectedByCancellations}")
        Text("Most popular completed event: ${analytics.mostPopularCompleted?.let { "${it.event.title} (${it.reservations})" } ?: "None yet"}")
        Text("Least popular completed event: ${analytics.leastPopularCompleted?.let { "${it.event.title} (${it.reservations})" } ?: "None yet"}")
        Text("Most popular upcoming event: ${analytics.mostPopularUpcoming?.let { "${it.event.title} (${it.reservations})" } ?: "None yet"}")

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Text("COMPLETED EVENTS", style = MaterialTheme.typography.h6) }
            if (analytics.completedEvents.isEmpty()) item { Text("No completed events.") }
            items(analytics.completedEvents, key = { "completed-${it.event.eventId}" }) { metric ->
                MetricCard(metric, "Reservations: ${metric.reservations} • Capacity used: ${metric.capacityUsedPercent}%")
            }
            item { Text("UPCOMING EVENTS", style = MaterialTheme.typography.h6) }
            if (analytics.upcomingEvents.isEmpty()) item { Text("No upcoming events.") }
            items(analytics.upcomingEvents, key = { "upcoming-${it.event.eventId}" }) { metric ->
                MetricCard(metric, "Current reservations: ${metric.reservations} • Remaining: ${metric.remainingCapacity} • Reserved: ${metric.capacityUsedPercent}%")
            }
        }
    }
}

@Composable
private fun MetricCard(metric: EventPopularity, details: String) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(metric.event.title, style = MaterialTheme.typography.subtitle1)
            Text(details)
        }
    }
}
