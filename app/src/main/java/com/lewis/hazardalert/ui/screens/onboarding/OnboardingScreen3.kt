package com.lewis.hazardalert.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.lewis.hazardalert.ui.navigation.ROUT_LOGIN
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import com.lewis.hazardalert.utils.PreferencesManager

private val BgDark  = Color(0xFF0A0A0A)
private val BgMid   = Color(0xFF1C1C1C)
private val AccentR = Color(0xFFF30707)

@Composable
fun OnboardingScreen3(navController: NavController) {
    val context = LocalContext.current
    val prefs = PreferencesManager(context)

    OnboardingContent3(
        onBackClick = { navController.popBackStack() },
        onGetStartedClick = {
            prefs.onboardingDone = true
            navController.navigate(ROUT_LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    )
}

@Composable
fun OnboardingContent3(
    onBackClick: () -> Unit,
    onGetStartedClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDark, BgMid))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Dot(false); Dot(false); Dot(true)
            }

            Spacer(Modifier.height(40.dp))

            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(Color(0x26F30707))
                    .border(2.dp, Color(0x55F30707), CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("📲", fontSize = 56.sp) }

            Spacer(Modifier.height(36.dp))

            Text(
                "Instant Multi-Channel Alerts",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "Your emergency contacts receive an SMS with your precise location and a Google Maps link — instantly. Alerts also go via our backend for sms delivery and redundancy.",
                fontSize = 15.sp,
                color = Color(0x99FFFFFF),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(56.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) { Text("← Back") }

                Button(
                    onClick = onGetStartedClick,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentR)
                ) {
                    Text("Get Started", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreen3Preview() {
    HazardAlertTheme {
        OnboardingContent3(
            onBackClick = {},
            onGetStartedClick = {}
        )
    }
}
