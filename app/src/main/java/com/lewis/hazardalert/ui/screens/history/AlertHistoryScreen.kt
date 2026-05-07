package com.lewis.hazardalert.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.lewis.hazardalert.database.AppDatabase
import com.lewis.hazardalert.models.Alert
import com.lewis.hazardalert.models.AlertType
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import java.text.SimpleDateFormat
import java.util.*

private val BgDark = Color(0xFF0A0A0A)
private val CardBg = Color(0xFF1A1A1A)

@Composable
fun AlertHistoryScreen() {
    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    var alerts by remember { mutableStateOf(listOf<Alert>()) }

    LaunchedEffect(Unit) {
        db.alertDao().getAllAlerts().collect { alerts = it }
    }

    AlertHistoryContent(alerts = alerts)
}

@Composable
fun AlertHistoryContent(alerts: List<Alert>) {
    Column(modifier = Modifier.fillMaxSize().background(BgDark)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1A0000), BgDark)))
                .padding(20.dp)
        ) {
            Column {
                Text("Alert History", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("${alerts.size} alerts recorded", fontSize = 13.sp, color = Color(0x80FFFFFF))
            }
        }

        if (alerts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛡️", fontSize = 52.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("No alerts yet", color = Color(0x80FFFFFF), fontSize = 16.sp)
                    Text("All your emergency alerts will appear here",
                        color = Color(0x55FFFFFF), fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(alerts, key = { it.id }) { alert ->
                    AlertHistoryCard(alert)
                }
            }
        }
    }
}

@Composable
fun AlertHistoryCard(alert: Alert) {
    val fmt = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
    val isCancelled = alert.wasCancelled

    val typeEmoji = when (alert.type) {
        AlertType.ACCIDENT_AUTO  -> "💥"
        AlertType.MANUAL_SOS    -> "🆘"
        AlertType.FALL_DETECTED -> "🤸"
        AlertType.CUSTOM        -> "⚙️"
    }
    val typeLabel = when (alert.type) {
        AlertType.ACCIDENT_AUTO  -> "Auto-detected Crash"
        AlertType.MANUAL_SOS    -> "Manual SOS"
        AlertType.FALL_DETECTED -> "Fall Detected"
        AlertType.CUSTOM        -> "Custom Alert"
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(typeEmoji, fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(typeLabel, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                }
                Icon(
                    if (isCancelled) Icons.Default.CheckCircle else Icons.Default.Warning,
                    null,
                    tint = if (isCancelled) Color(0xFF4CAF50) else Color(0xFFF30707),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            Divider(color = Color(0x22FFFFFF))
            Spacer(Modifier.height(8.dp))

            InfoLine("📍", alert.address.ifBlank { "${"%.5f".format(alert.latitude)}, ${"%.5f".format(alert.longitude)}" })
            InfoLine("⏰", fmt.format(Date(alert.triggeredAt)))
            if (!isCancelled) {
                InfoLine("📱", "${alert.contactsNotified} contacts notified")
                if (alert.impactForce > 0)
                    InfoLine("💢", "Impact: ${"%.1f".format(alert.impactForce)} m/s²")
            }

            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .background(
                        if (isCancelled) Color(0x1A4CAF50) else Color(0x1AF30707),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    if (isCancelled) "✅ Cancelled by user" else "🚨 Alert Dispatched",
                    fontSize = 12.sp,
                    color = if (isCancelled) Color(0xFF4CAF50) else Color(0xFFF30707)
                )
            }
        }
    }
}

@Composable
fun InfoLine(icon: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Text(icon, fontSize = 13.sp)
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 13.sp, color = Color(0x99FFFFFF))
    }
}

@Preview(showBackground = true)
@Composable
fun AlertHistoryScreenPreview() {
    val sampleAlerts = listOf(
        Alert(
            id = 1,
            type = AlertType.ACCIDENT_AUTO,
            latitude = 37.421998,
            longitude = -122.084,
            address = "1600 Amphitheatre Pkwy, Mountain View, CA",
            triggeredAt = System.currentTimeMillis() - 3600000,
            contactsNotified = 3,
            impactForce = 12.5f
        ),
        Alert(
            id = 2,
            type = AlertType.MANUAL_SOS,
            latitude = 37.421998,
            longitude = -122.084,
            address = "Golden Gate Bridge, San Francisco, CA",
            triggeredAt = System.currentTimeMillis() - 86400000,
            wasCancelled = true
        )
    )
    HazardAlertTheme {
        AlertHistoryContent(alerts = sampleAlerts)
    }
}
