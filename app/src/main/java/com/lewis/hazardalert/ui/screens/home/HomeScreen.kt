package com.lewis.hazardalert.ui.screens.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.*
import androidx.compose.ui.tooling.preview.Preview
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import com.lewis.hazardalert.services.AccidentDetectionService

import com.lewis.hazardalert.services.LocationTrackingService
import com.lewis.hazardalert.ui.navigation.ROUT_SOS
import com.lewis.hazardalert.ui.screens.sos.SOSActivity
import com.lewis.hazardalert.utils.PreferencesManager

private val AccentR   = Color(0xFFF30707)
private val BgDark    = Color(0xFF0A0A0A)
private val CardBg    = Color(0xFF1A1A1A)
private val GreenOk   = Color(0xFF4CAF50)

@Composable
fun HomeScreen(rootNav: NavController) {
    val context = LocalContext.current
    val prefs   = PreferencesManager(context)

    var trackingOn  by remember { mutableStateOf(LocationTrackingService.isRunning) }
    var showSosDialog by remember { mutableStateOf(false) }
    var address by remember { mutableStateOf(LocationTrackingService.currentAddress) }
    var speed   by remember { mutableStateOf(LocationTrackingService.currentSpeed) }
    var lat     by remember { mutableStateOf(LocationTrackingService.currentLatitude) }
    var lng     by remember { mutableStateOf(LocationTrackingService.currentLongitude) }
    var accuracy by remember { mutableStateOf(LocationTrackingService.currentAccuracy) }

    // Poll location every second for live UI updates
    LaunchedEffect(trackingOn) {
        while (trackingOn) {
            address = LocationTrackingService.currentAddress
            speed   = LocationTrackingService.currentSpeed
            lat     = LocationTrackingService.currentLatitude
            lng     = LocationTrackingService.currentLongitude
            accuracy = LocationTrackingService.currentAccuracy
            kotlinx.coroutines.delay(1000)
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) startServices(context)
        else trackingOn = false
    }

    if (showSosDialog) {
        AlertDialog(
            onDismissRequest = { showSosDialog = false },
            containerColor = CardBg,
            title = { Text("⚠️ Send Emergency Alert?", color = Color.White, fontWeight = FontWeight.Bold) },
            text  = { Text("Your current location will be sent to all emergency contacts immediately.", color = Color(0x99FFFFFF)) },
            confirmButton = {
                Button(
                    onClick = {
                        showSosDialog = false
                        context.startActivity(Intent(context, SOSActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            putExtra("trigger_type", "MANUAL_SOS")
                            putExtra("latitude", lat)
                            putExtra("longitude", lng)
                            putExtra("address", address)
                            putExtra("impact_force", 0f)
                        })
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentR)
                ) { Text("Send Alert") }
            },
            dismissButton = {
                TextButton(onClick = { showSosDialog = false }) {
                    Text("Cancel", color = Color(0x80FFFFFF))
                }
            }
        )
    }

    HomeContent(
        trackingOn = trackingOn,
        address = address,
        speed = speed,
        lat = lat,
        lng = lng,
        accuracy = accuracy,
        onTrackingToggle = { checked ->
            if (checked) requestPermissionsAndStart(context, permLauncher) { trackingOn = true }
            else { stopServices(context); trackingOn = false }
            prefs.trackingEnabled = checked
        },
        onSosClick = { showSosDialog = true }
    )
}

@Composable
fun HomeContent(
    trackingOn: Boolean,
    address: String,
    speed: Float,
    lat: Double,
    lng: Double,
    accuracy: Float,
    onTrackingToggle: (Boolean) -> Unit,
    onSosClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ──────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1A0000), BgDark)))
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column {
                Text("HazardAlert 🚨", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(
                    if (trackingOn) "🟢 Monitoring Active" else "⚫ Monitoring Inactive",
                    fontSize = 13.sp,
                    color = if (trackingOn) GreenOk else Color(0x80FFFFFF)
                )
            }
        }

        // ── Live Map ────────────────────────────────────────────────────────
        val mapPosition = remember(lat, lng) {
            CameraPosition.fromLatLngZoom(
                LatLng(if (lat == 0.0) -1.2921 else lat, if (lng == 0.0) 36.8219 else lng), 15f
            )
        }
        val cameraState = rememberCameraPositionState { position = mapPosition }
        LaunchedEffect(mapPosition) { cameraState.position = mapPosition }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraState,
                properties = MapProperties(mapStyleOptions = darkMapStyle()),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
            ) {
                if (lat != 0.0) {
                    Marker(
                        state = MarkerState(LatLng(lat, lng)),
                        title = "You are here"
                    )
                }
            }
        }

        // ── Status Card ─────────────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Location Tracking", fontWeight = FontWeight.SemiBold, color = Color.White)
                    Switch(
                        checked = trackingOn,
                        onCheckedChange = onTrackingToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentR)
                    )
                }
                Spacer(Modifier.height(8.dp))
                InfoRow(icon = "📍", label = address.ifBlank { "Waiting for GPS…" })
                InfoRow(icon = "🚗", label = "Speed: ${"%.1f".format(speed * 3.6)} km/h")
                if (lat != 0.0)
                    InfoRow(icon = "🌐", label = "${"%.5f".format(lat)}, ${"%.5f".format(lng)}")
            }
        }

        // ── SOS Button ──────────────────────────────────────────────────────
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFF30707), Color(0xFFAA0000))))
                    .border(3.dp, Color(0xFFFF6666), CircleShape)
                    .clickable { onSosClick() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🆘", fontSize = 40.sp)
                    Text("SOS", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("Hold to Send", fontSize = 10.sp, color = Color(0xCCFFFFFF))
                }
            }
        }
        Spacer(Modifier.height(24.dp))

        // ── Quick Info Cards ─────────────────────────────────────────────────
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickCard(modifier = Modifier.weight(1f), emoji = "🛡️", title = "Protected",
                subtitle = if (trackingOn) "Active" else "Off")
            QuickCard(modifier = Modifier.weight(1f), emoji = "📡", title = "Accuracy",
                subtitle = "${"%.0f".format(accuracy)} m")
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun InfoRow(icon: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Text(icon, fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 13.sp, color = Color(0x99FFFFFF))
    }
}

@Composable
fun QuickCard(modifier: Modifier, emoji: String, title: String, subtitle: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(title, fontSize = 13.sp, color = Color(0x80FFFFFF))
            Text(subtitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

private fun darkMapStyle() = MapStyleOptions("""
[{"elementType":"geometry","stylers":[{"color":"#1d2c4d"}]},
 {"elementType":"labels.text.fill","stylers":[{"color":"#8ec3b9"}]},
 {"featureType":"road","elementType":"geometry","stylers":[{"color":"#304a7d"}]},
 {"featureType":"water","elementType":"geometry","stylers":[{"color":"#0e1626"}]}]
""".trimIndent())

private fun startServices(context: Context) {
    ContextCompat.startForegroundService(context, Intent(context, LocationTrackingService::class.java))
    ContextCompat.startForegroundService(context, Intent(context, AccidentDetectionService::class.java))
}

private fun stopServices(context: Context) {
    context.stopService(Intent(context, LocationTrackingService::class.java))
    context.stopService(Intent(context, AccidentDetectionService::class.java))
}

private fun requestPermissionsAndStart(
    context: Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Array<String>>,
    onGranted: () -> Unit
) {
    val perms = mutableListOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.SEND_SMS
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        perms.add(Manifest.permission.POST_NOTIFICATIONS)

    val missing = perms.filter {
        ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
    }
    if (missing.isEmpty()) { startServices(context); onGranted() }
    else launcher.launch(missing.toTypedArray())
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HazardAlertTheme {
        HomeContent(
            trackingOn = true,
            address = "Nairobi, Kenya",
            speed = 15.5f,
            lat = -1.2921,
            lng = 36.8219,
            accuracy = 5f,
            onTrackingToggle = {},
            onSosClick = {}
        )
    }
}
