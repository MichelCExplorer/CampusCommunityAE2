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
import model.CommunityEvent

@Composable
fun StudentPortalScreen(
    onViewAllEvents: () -> Unit,
    onSearchEvents: () -> Unit,
    onMakeReservation: () -> Unit,
    onViewMyReservations: () -> Unit,
    onCancelReservation: () -> Unit,
    onLogout: () -> Unit,
    featuredEvent: CommunityEvent? = null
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
            CampusPortalHeader("STUDENT PORTAL", onLogout)
            Text("ALL EVENTS", style = MaterialTheme.typography.h6, color = CampusNavy, fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, CampusBorder, RoundedCornerShape(6.dp)),
                backgroundColor = Color(0xFFF4F8FC), elevation = 0.dp,
                shape = RoundedCornerShape(6.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (featuredEvent == null) {
                        Text("No upcoming events yet", fontWeight = FontWeight.Bold, color = CampusText)
                        Text("New community events will appear here.", color = CampusMuted)
                    } else {
                        Text("${shortEventId(featuredEvent.eventId)}  ${featuredEvent.title}", fontWeight = FontWeight.Bold, color = CampusText)
                        Text("Category: ${featuredEvent.category}", color = CampusMuted)
                        Text("Date: ${featuredEvent.date}  •  ${featuredEvent.time}", color = CampusMuted)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampusSecondaryButton("VIEW ALL", onViewAllEvents, Modifier.weight(1f))
                CampusSecondaryButton("SEARCH", onSearchEvents, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampusPrimaryButton("MAKE RESERVATION", onMakeReservation, Modifier.weight(1f))
                CampusSecondaryButton("VIEW MY RESERVATIONS", onViewMyReservations, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                CampusSecondaryButton("CANCEL RESERVATION", onCancelReservation, Modifier.widthIn(min = 260.dp))
            }
        }
    }
}

private fun shortEventId(id: String): String {
    if (id.length <= 18) return id
    val parts = id.split('-')
    return if (parts.size > 2) {
        "${parts[0]}-${parts[1]}-${parts[2].take(4)}…"
    } else {
        "${id.take(14)}…"
    }
}
