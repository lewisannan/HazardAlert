package com.lewis.hazardalert.ui.screens.sos

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Bundle
import android.os.CountDownTimer
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lewis.hazardalert.models.AlertType
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import com.lewis.hazardalert.utils.AlertManager
import com.lewis.hazardalert.utils.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SOSActivity : ComponentActivity() {

    private var ringtone: android.media.Ringtone? = null
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen on and show above lock screen
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        val impactForce  = intent.getFloatExtra("impact_force", 0f)
        val latitude     = intent.getDoubleExtra("latitude", 0.0)
        val longitude    = intent.getDoubleExtra("longitude", 0.0)
        val address      = intent.getStringExtra("address") ?: ""
        val triggerType  = intent.getStringExtra("trigger_type") ?: "ACCIDENT_AUTO"
        val prefs        = PreferencesManager(this)
        val totalSecs    = prefs.countdownSeconds

        playAlarm()

        setContent {
            HazardAlertTheme {
                SOSCountdownScreen(
                    totalSeconds = totalSecs,
                    impactForce  = impactForce,
                    address      = address,
                    latitude     = latitude,
                    longitude    = longitude,
                    alertType    = try { AlertType.valueOf(triggerType) } catch (e: Exception) { AlertType.ACCIDENT_AUTO },
                    onCancel     = { stopAlarm(); finish() },
                    onSendNow    = { stopAlarm() }
                )
            }
        }
    }

    private fun playAlarm() {
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
            ringtone = RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            ringtone?.play()
        } catch (_: Exception) {}
    }

    private fun stopAlarm() {
        try { ringtone?.stop() } catch (_: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
        timer?.cancel()
    }

    @SuppressLint("MissingSuperCall")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { /* Block back press on SOS screen */ }
}

@Composable
fun SOSCountdownScreen(
    totalSeconds: Int,
    impactForce: Float,
    address: String,
    latitude: Double,
    longitude: Double,
    alertType: AlertType,
    onCancel: () -> Unit,
    onSendNow: () -> Unit
) {
    val context = LocalContext.current
    var secsLeft by remember { mutableIntStateOf(totalSeconds) }
    var phase    by remember { mutableStateOf<SOSPhase>(SOSPhase.Countdown) }
    var statusMsg by remember { mutableStateOf("") }

    // Countdown ticker
    LaunchedEffect(Unit) {
        while (secsLeft > 0 && phase == SOSPhase.Countdown) {
            kotlinx.coroutines.delay(1000)
            secsLeft--
        }
        if (phase == SOSPhase.Countdown) fireAlert(context, latitude, longitude, address, alertType, impactForce) {
            statusMsg = it; phase = SOSPhase.Done
        }
    }

    val countdownColor by animateColorAsState(
        when {
            secsLeft > totalSeconds * 0.6f -> Color(0xFF4CAF50)
            secsLeft > totalSeconds * 0.3f -> Color(0xFFFF9800)
            else                           -> Color(0xFFF30707)
        }, label = "color"
    )

    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        0.96f, 1.04f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            // Title
            Text("⚠️ ACCIDENT DETECTED", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(address.ifBlank { "${"%.5f".format(latitude)}, ${"%.5f".format(longitude)}" },
                fontSize = 13.sp, color = Color(0x99FFFFFF), textAlign = TextAlign.Center)
            if (impactForce > 0)
                Text("Impact: ${"%.1f".format(impactForce)} m/s²", fontSize = 12.sp, color = Color(0x66FFFFFF))

            Spacer(Modifier.height(40.dp))

            // Countdown circle
            if (phase == SOSPhase.Countdown) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(Color(0x22F30707))
                        .border(3.dp, countdownColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$secsLeft", fontSize = 64.sp, fontWeight = FontWeight.ExtraBold,
                            color = countdownColor)
                        Text("seconds", fontSize = 13.sp, color = Color(0x80FFFFFF))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Alert sending in $secsLeft seconds…", fontSize = 14.sp, color = Color(0x99FFFFFF))
            } else {
                Text(statusMsg, fontSize = 16.sp, color = Color.White, textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(48.dp))

            // Cancel button (large, prominent)
            if (phase == SOSPhase.Countdown) {
                Button(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A6B1A))
                ) {
                    Text("✅  I'M OK — CANCEL", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        phase = SOSPhase.Sending
                        fireAlert(context, latitude, longitude, address, alertType, impactForce) {
                            statusMsg = it; phase = SOSPhase.Done
                            onSendNow()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF30707)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFF30707))
                ) {
                    Text("🆘  SEND ALERT NOW", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (phase == SOSPhase.Done) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A))
                ) { Text("Close", fontSize = 16.sp) }
            }
        }
    }
}

private fun fireAlert(
    context: Context,
    lat: Double, lng: Double,
    address: String,
    alertType: AlertType,
    impactForce: Float,
    onResult: (String) -> Unit
) {
    CoroutineScope(Dispatchers.IO).launch {
        val result = AlertManager.dispatchAlert(
            context = context,
            latitude = lat,
            longitude = lng,
            address = address,
            alertType = alertType,
            impactForce = impactForce
        )
        val msg = if (result.success)
            "✅ Alert sent to ${result.smsSent} contacts"
        else
            "⚠️ Alert attempted — check network"
        kotlinx.coroutines.withContext(Dispatchers.Main) { onResult(msg) }
    }
}

sealed class SOSPhase {
    object Countdown : SOSPhase()
    object Sending   : SOSPhase()
    object Done      : SOSPhase()
}

@Preview(showBackground = true)
@Composable
fun SOSCountdownScreenPreview() {
    HazardAlertTheme {
        SOSCountdownScreen(
            totalSeconds = 10,
            impactForce = 12.5f,
            address = "1600 Amphitheatre Pkwy, Mountain View, CA",
            latitude = 37.421998,
            longitude = -122.084,
            alertType = AlertType.ACCIDENT_AUTO,
            onCancel = {},
            onSendNow = {}
        )
    }
}
