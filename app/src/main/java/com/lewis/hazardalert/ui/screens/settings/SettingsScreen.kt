package com.lewis.hazardalert.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.lewis.hazardalert.ui.navigation.ROUT_LOGIN
import com.lewis.hazardalert.utils.Constants
import com.lewis.hazardalert.utils.PreferencesManager

private val AccentR = Color(0xFFF30707)
private val BgDark  = Color(0xFF0A0A0A)
private val CardBg  = Color(0xFF1A1A1A)

@Composable
fun SettingsScreen(rootNav: NavController) {
    val context = LocalContext.current
    val prefs   = PreferencesManager(context)
    val auth    = FirebaseAuth.getInstance()

    var userName      by remember { mutableStateOf(prefs.userName) }
    var userPhone     by remember { mutableStateOf(prefs.userPhone) }
    var sensitivity   by remember { mutableStateOf(prefs.sensitivity) }
    var countdown     by remember { mutableStateOf(prefs.countdownSeconds) }
    var autoCall      by remember { mutableStateOf(prefs.autoCallEnabled) }
    var saved         by remember { mutableStateOf(false) }

    SettingsContent(
        userEmail = auth.currentUser?.email,
        userName = userName,
        onUserNameChange = { userName = it },
        userPhone = userPhone,
        onUserPhoneChange = { userPhone = it },
        sensitivity = sensitivity,
        onSensitivityChange = { sensitivity = it },
        countdown = countdown,
        onCountdownChange = { countdown = it },
        autoCall = autoCall,
        onAutoCallChange = { autoCall = it },
        saved = saved,
        onSaveClick = {
            prefs.userName        = userName
            prefs.userPhone       = userPhone
            prefs.sensitivity     = sensitivity
            prefs.countdownSeconds = countdown
            prefs.autoCallEnabled  = autoCall
            saved = true
        },
        onSignOutClick = {
            auth.signOut()
            prefs.onboardingDone = false
            rootNav.navigate(ROUT_LOGIN) { popUpTo(0) { inclusive = true } }
        }
    )
}

@Composable
fun SettingsContent(
    userEmail: String?,
    userName: String,
    onUserNameChange: (String) -> Unit,
    userPhone: String,
    onUserPhoneChange: (String) -> Unit,
    sensitivity: String,
    onSensitivityChange: (String) -> Unit,
    countdown: Int,
    onCountdownChange: (Int) -> Unit,
    autoCall: Boolean,
    onAutoCallChange: (Boolean) -> Unit,
    saved: Boolean,
    onSaveClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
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
                Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(userEmail ?: "Not signed in", fontSize = 13.sp, color = Color(0x80FFFFFF))
            }
        }

        // ── Profile Section ──────────────────────────────────────────────────
        SectionHeader("👤  Profile")
        SettingsCard {
            OutlinedTextField(
                value = userName,
                onValueChange = onUserNameChange,
                label = { Text("Your Name") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = AccentR) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = settingsFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = userPhone,
                onValueChange = onUserPhoneChange,
                label = { Text("Your Phone Number") },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = AccentR) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = settingsFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )
        }

        // ── Crash Detection ──────────────────────────────────────────────────
        SectionHeader("💥  Crash Detection")
        SettingsCard {
            Text("Sensitivity", fontSize = 13.sp, color = Color(0x99FFFFFF))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("low", "medium", "high").forEach { s ->
                    FilterChip(
                        selected = sensitivity == s,
                        onClick  = { onSensitivityChange(s) },
                        label    = { Text(s.replaceFirstChar { it.uppercase() }, fontSize = 13.sp) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0x33F30707),
                            selectedLabelColor = AccentR,
                            containerColor = Color(0x11FFFFFF),
                            labelColor = Color(0x80FFFFFF)
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("SOS Countdown: ${countdown}s", fontSize = 13.sp, color = Color(0x99FFFFFF))
            Slider(
                value = countdown.toFloat(),
                onValueChange = { onCountdownChange(it.toInt()) },
                valueRange = 10f..60f,
                steps = 9,
                colors = SliderDefaults.colors(thumbColor = AccentR, activeTrackColor = AccentR),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Lower = faster alert. Higher = more time to cancel.",
                fontSize = 11.sp, color = Color(0x55FFFFFF)
            )
        }

        // ── Alert Behaviour ──────────────────────────────────────────────────
        SectionHeader("🔔  Alert Behaviour")
        SettingsCard {
            SwitchRow(
                label = "Auto-call primary contact",
                sub   = "Automatically dials your primary contact when alert fires",
                icon  = Icons.Default.Call,
                checked = autoCall,
                onToggle = onAutoCallChange
            )
        }

        // ── Save ─────────────────────────────────────────────────────────────
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onSaveClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentR)
        ) { Text("Save Settings", fontWeight = FontWeight.SemiBold, fontSize = 16.sp) }

        if (saved) {
            Spacer(Modifier.height(8.dp))
            Text("✅ Settings saved", color = Color(0xFF4CAF50),
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        // ── Logout ───────────────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onSignOutClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentR),
            border = androidx.compose.foundation.BorderStroke(1.dp, AccentR)
        ) {
            Icon(Icons.Default.Logout, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(32.dp))

        // App version
        Text(
            "HazardAlert v1.0.0",
            fontSize = 12.sp,
            color = Color(0x44FFFFFF),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(16.dp))
    }
}


@Composable
fun SectionHeader(title: String) {
    Text(
        title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0x80FFFFFF),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
    )
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
fun SwitchRow(label: String, sub: String, icon: ImageVector, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFFF30707), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(label, color = Color.White, fontSize = 14.sp)
                Text(sub, color = Color(0x66FFFFFF), fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFF30707))
        )
    }
}

@Composable
fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = Color(0xFFF30707),
    unfocusedBorderColor = Color(0x33FFFFFF),
    focusedLabelColor    = Color(0xFFF30707),
    unfocusedLabelColor  = Color(0x66FFFFFF),
    focusedTextColor     = Color.White,
    unfocusedTextColor   = Color.White,
    cursorColor          = Color(0xFFF30707)
)

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    com.lewis.hazardalert.ui.theme.HazardAlertTheme {
        SettingsContent(
            userEmail = "user@example.com",
            userName = "John Doe",
            onUserNameChange = {},
            userPhone = "0712345678",
            onUserPhoneChange = {},
            sensitivity = "medium",
            onSensitivityChange = {},
            countdown = 30,
            onCountdownChange = {},
            autoCall = true,
            onAutoCallChange = {},
            saved = false,
            onSaveClick = {},
            onSignOutClick = {}
        )
    }
}

