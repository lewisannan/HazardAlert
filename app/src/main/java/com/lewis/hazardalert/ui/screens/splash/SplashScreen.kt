package com.lewis.hazardalert.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.lewis.hazardalert.ui.navigation.ROUT_ONBOARDING1
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import kotlinx.coroutines.delay

private val BgTop    = Color(0xFF0A0A0A)
private val BgMid    = Color(0xFFF30707)
private val BgBottom = Color(0xFF1C1C1C)
private val AccentRed = Color(0xFFF30707)

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        delay(2400)
        navController.navigate(ROUT_ONBOARDING1) {
            popUpTo(0) { inclusive = true }
        }
    }
    SplashContent()
}

@Composable
fun SplashContent() {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.92f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ), label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgMid, BgBottom))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Pulsing shield icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(Color(0x26F30707))
                    .border(2.dp, Color(0x66F30707), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🚨", fontSize = 52.sp)
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "HAZARD ALERT",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Stay Safe. Stay Alert.",
                fontSize = 13.sp,
                color = Color(0x80FFFFFF),
                letterSpacing = 1.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    HazardAlertTheme {
        SplashContent()
    }
}
