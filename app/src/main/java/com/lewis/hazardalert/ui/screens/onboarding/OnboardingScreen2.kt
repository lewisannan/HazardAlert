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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.lewis.hazardalert.ui.navigation.ROUT_ONBOARDING3
import com.lewis.hazardalert.ui.theme.HazardAlertTheme

private val BgDark  = Color(0xFF0A0A0A)
private val BgMid   = Color(0xFF1C1C1C)
private val AccentR = Color(0xFFF30707)

@Composable
fun OnboardingScreen2(navController: NavController) {
    OnboardingContent2(
        onBackClick = { navController.popBackStack() },
        onNextClick = { navController.navigate(ROUT_ONBOARDING3) }
    )
}

@Composable
fun OnboardingContent2(onBackClick: () -> Unit, onNextClick: () -> Unit) {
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
                Dot(false); Dot(true); Dot(false)
            }

            Spacer(Modifier.height(40.dp))

            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(Color(0x26F30707))
                    .border(2.dp, Color(0x55F30707), CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("💥", fontSize = 56.sp) }

            Spacer(Modifier.height(36.dp))

            Text(
                "Automatic Crash Detection",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "The accelerometer constantly watches for sudden impacts. When a crash is detected, a 30-second countdown begins — cancel if you're fine, or it auto-alerts your contacts.",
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
                    onClick = onNextClick,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentR)
                ) { Text("Next →", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreen2Preview() {
    HazardAlertTheme {
        OnboardingContent2(
            onBackClick = {},
            onNextClick = {}
        )
    }
}
