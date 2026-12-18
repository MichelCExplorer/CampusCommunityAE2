package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AdminPortalScreen(
    totalEvents: Int,
    upcomingEvents: Int,
    completedEvents: Int,
    cancelledEvents: Int,
    onViewAllEvents: () -> Unit,
    onAddNewEvent: () -> Unit,
    onModifyEvent: () -> Unit,
    onCancelEvent: () -> Unit,
    onViewAnalytics: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(CampusBackground).padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 940.dp)
                .border(1.dp, CampusBorder, RoundedCornerShape(7.dp))
                .background(Color.White, RoundedCornerShape(7.dp)).padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CampusPortalHeader("ADMINISTRATOR PORTAL", onLogout)
            Text("EVENT ANALYTICS", style = MaterialTheme.typography.h6, color = CampusNavy, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsCountCard("TOTAL EVENTS", totalEvents, Color(0xFFEDF4FB), CampusNavy, Modifier.weight(1f))
                AnalyticsCountCard("UPCOMING", upcomingEvents, Color(0xFFEDF7EF), CampusGreen, Modifier.weight(1f))
                AnalyticsCountCard("COMPLETED", completedEvents, Color(0xFFFFF7E9), CampusAmber, Modifier.weight(1f))
            }
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFFFB3B3), RoundedCornerShape(6.dp)),
                backgroundColor = CampusPaleRed, elevation = 0.dp, shape = RoundedCornerShape(6.dp)
            ) {
                Text("CANCELLED: $cancelledEvents", modifier = Modifier.padding(12.dp), color = CampusRed, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampusSecondaryButton("VIEW EVENTS", onViewAllEvents, Modifier.weight(1f))
                CampusPrimaryButton("ADD NEW EVENT", onAddNewEvent, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampusSecondaryButton("MODIFY EVENT", onModifyEvent, Modifier.weight(1f))
                CampusDangerButton("CANCEL EVENT", onCancelEvent, Modifier.weight(1f))
            }
            CampusSecondaryButton("VIEW EVENT ANALYTICS", onViewAnalytics, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun AnalyticsCountCard(label: String, count: Int, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.border(1.dp, CampusBorder, RoundedCornerShape(6.dp)),
        backgroundColor = background,
        elevation = 0.dp,
        shape = RoundedCornerShape(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, color = foreground, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.caption)
            Text(count.toString(), color = foreground, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.h5)
        }
    }
}
