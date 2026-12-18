package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal val CampusNavy = Color(0xFF193653)
internal val CampusBlue = Color(0xFF2076CE)
internal val CampusBackground = Color(0xFFEEF4F9)
internal val CampusPaleBlue = Color(0xFFEAF1F8)
internal val CampusBorder = Color(0xFFB7C9DE)
internal val CampusText = Color(0xFF263F59)
internal val CampusMuted = Color(0xFF60758A)
internal val CampusGreen = Color(0xFF2F7046)
internal val CampusAmber = Color(0xFF8B5A0A)
internal val CampusRed = Color(0xFFAA3434)
internal val CampusPaleRed = Color(0xFFFFF0F0)

@Composable
internal fun CampusBrandHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().height(52.dp)
            .background(CampusNavy, RoundedCornerShape(6.dp)).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text("CAMPUS COMMUNITY SYSTEM", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun CampusPortalHeader(title: String, onLogout: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp)
            .background(CampusNavy, RoundedCornerShape(6.dp)).padding(start = 18.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        TextButton(onClick = onLogout) {
            Text("LOGOUT", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun CampusPrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(backgroundColor = CampusBlue, contentColor = Color.White)
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
internal fun CampusSecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(backgroundColor = CampusPaleBlue, contentColor = CampusNavy)
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
internal fun CampusDangerButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(backgroundColor = CampusPaleRed, contentColor = CampusRed)
    ) { Text(text, fontWeight = FontWeight.Bold) }
}
