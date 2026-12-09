package com.finis.zenith.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BgObsidian = Color(0xFF07090F)
val CardSurface = Color(0xFF111622)
val CardSurfaceAlt = Color(0xFF171E2E)
val CardBorder = Color(0x26FFFFFF)
val AccentIndigo = Color(0xFF6366F1)
val AccentCyan = Color(0xFF22D3EE)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val ErrorRed = Color(0xFFEF4444)
val SuccessGreen = Color(0xFF10B981)

val AccentGradient = Brush.horizontalGradient(listOf(AccentIndigo, AccentCyan))
val UserBubbleGradient = Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF0891B2)))

private val ZenithColorScheme = darkColorScheme(
    primary = AccentIndigo,
    secondary = AccentCyan,
    background = BgObsidian,
    surface = CardSurface,
    onPrimary = Color.White,
    onSecondary = BgObsidian,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = ErrorRed
)

@Composable
fun ZenithTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ZenithColorScheme,
        content = content
    )
}
