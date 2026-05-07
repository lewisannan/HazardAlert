package com.lewis.hazardalert.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import com.lewis.hazardalert.database.AppDatabase
import com.lewis.hazardalert.models.Alert
import com.lewis.hazardalert.models.AlertType
import java.text.SimpleDateFormat
import java.util.*

private val AccentR = Color(0xFFF30707)
private val BgDark  = Color(0xFF0A0A0A)
private val CardBg  = Color(0xFF1A1A1A)

@Composable
fun ReportsScreen() {
    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    var alerts by remember { mutableStateOf(listOf<Alert>()) }

    LaunchedEffect(Unit) {
        db.alertDao().getAllAlerts().collect { alerts = it }
    }

    ReportsContent(alerts = alerts)
}

@Composable
fun ReportsContent(alerts: List<Alert>) {
    val totalAlerts    = alerts.size
    val autoDetected   = alerts.count { it.type == AlertType.ACCIDENT_AUTO }
    val manualSOS      = alerts.count { it.type == AlertType.MANUAL_SOS }
    val cancelled      = alerts.count { it.wasCancelled }
    val smsSent        = alerts.sumOf { it.contactsNotified }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1A0000), BgDark)))
                .padding(20.dp)
        ) {
            Column {
                Text("Reports & Statistics", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Your HazardAlert activity summary", fontSize = 13.sp, color = Color(0x80FFFFFF))
            }
        }

        Spacer(Modifier.height(8.dp))

        // Summary grid
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), value = "$totalAlerts", label = "Total Alerts", emoji = "🚨")
            StatCard(modifier = Modifier.weight(1f), value = "$smsSent",     label = "SMS Sent",     emoji = "📱")
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), value = "$autoDetected", label = "Auto-Detected", emoji = "💥")
            StatCard(modifier = Modifier.weight(1f), value = "$manualSOS",    label = "Manual SOS",    emoji = "🆘")
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), value = "$cancelled",
                label = "Cancelled", emoji = "✅")
            StatCard(modifier = Modifier.weight(1f),
                value = if (totalAlerts > 0) "${"%.0f".format((1 - cancelled.toFloat()/totalAlerts)*100)}%" else "—",
                label = "Real Alerts", emoji = "📊")
        }

        // Alert type bar chart
        if (totalAlerts > 0) {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Alert Breakdown", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))

                    BarRow("Auto-detected", autoDetected, totalAlerts, Color(0xFFF30707))
                    Spacer(Modifier.height(8.dp))
                    BarRow("Manual SOS",    manualSOS, totalAlerts, Color(0xFFFF6F00))
                    Spacer(Modifier.height(8.dp))
                    BarRow("Cancelled",     cancelled, totalAlerts, Color(0xFF4CAF50))
                }
            }
        }

        // Recent alert list
        if (alerts.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Recent Activity", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    alerts.take(5).forEach { alert ->
                        RecentAlertRow(alert)
                        if (alert != alerts.take(5).last())
                            Divider(color = Color(0x22FFFFFF), modifier = Modifier.padding(vertical = 6.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun StatCard(modifier: Modifier, value: String, label: String, emoji: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(label, fontSize = 12.sp, color = Color(0x80FFFFFF))
        }
    }
}

@Composable
fun BarRow(label: String, value: Int, total: Int, color: Color) {
    val fraction = if (total > 0) value.toFloat() / total else 0f
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 13.sp, color = Color(0x99FFFFFF))
            Text("$value", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth().height(8.dp).background(Color(0x22FFFFFF), RoundedCornerShape(4.dp))) {
            Box(modifier = Modifier.fillMaxWidth(fraction).height(8.dp).background(color, RoundedCornerShape(4.dp)))
        }
    }
}

@Composable
fun RecentAlertRow(alert: Alert) {
    val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val typeLabel = when (alert.type) {
        AlertType.ACCIDENT_AUTO -> "💥 Auto-detected"
        AlertType.MANUAL_SOS   -> "🆘 Manual SOS"
        AlertType.FALL_DETECTED -> "🤸 Fall detected"
        AlertType.CUSTOM        -> "⚙️ Custom"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(typeLabel, fontSize = 14.sp, color = if (alert.wasCancelled) Color(0x80FFFFFF) else Color.White)
            Text(alert.address.ifBlank { "${"%.4f".format(alert.latitude)}, ${"%.4f".format(alert.longitude)}" },
                fontSize = 12.sp, color = Color(0x66FFFFFF), maxLines = 1)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(fmt.format(Date(alert.triggeredAt)), fontSize = 12.sp, color = Color(0x80FFFFFF))
            if (alert.wasCancelled)
                Text("Cancelled", fontSize = 11.sp, color = Color(0x80FFFFFF))
            else
                Text("${alert.contactsNotified} notified", fontSize = 11.sp, color = Color(0xFF4CAF50))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportsScreenPreview() {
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
        ReportsContent(alerts = sampleAlerts)
    }
}
