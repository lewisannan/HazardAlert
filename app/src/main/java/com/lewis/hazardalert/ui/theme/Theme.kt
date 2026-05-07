package com.lewis.hazardalert.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Brand colour palette ─────────────────────────────────────────────────────
val HazardRed      = Color(0xFFF30707)
val HazardRedDark  = Color(0xFFAA0000)
val BgDark         = Color(0xFF0A0A0A)
val BgMid          = Color(0xFF1C1C1C)
val SurfaceCard    = Color(0x0DFFFFFF)
val TextPrimary    = Color.White
val TextSecondary  = Color(0x99FFFFFF)

private val DarkColorScheme = darkColorScheme(
    primary          = HazardRed,
    onPrimary        = Color.White,
    primaryContainer = HazardRedDark,
    secondary        = Color(0xFFFF6F00),
    background       = BgDark,
    surface          = BgMid,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    error            = Color(0xFFCF6679)
)

@Composable
fun HazardAlertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
