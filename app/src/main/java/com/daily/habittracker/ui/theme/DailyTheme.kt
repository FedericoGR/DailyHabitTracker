package com.daily.habittracker.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object DailyColors {
    val Background = Color(0xFF050607)
    val Surface = Color(0xFF15181B)
    val SurfaceHigh = Color(0xFF1C2026)
    val SurfaceMuted = Color(0xFF252931)
    val Primary = Color(0xFF66D79A)
    val PrimarySoft = Color(0xFF8BE4B4)
    val TextPrimary = Color(0xFFF2F4F6)
    val TextSecondary = Color(0xFF7B838F)
    val TextTertiary = Color(0xFF4F5662)
    val Border = Color(0xFF242932)
    val Missed = Color(0xFF4A2025)
    val MissedBorder = Color(0xFF8B4048)
    val MissedText = Color(0xFFD77B82)
    val Disabled = Color(0xFF2A2E34)
}

private val DailyDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DailyColors.Primary,
    onPrimary = Color(0xFF06130D),
    background = DailyColors.Background,
    onBackground = DailyColors.TextPrimary,
    surface = DailyColors.Surface,
    onSurface = DailyColors.TextPrimary,
    surfaceVariant = DailyColors.SurfaceHigh,
    onSurfaceVariant = DailyColors.TextSecondary,
    outline = DailyColors.Border,
    error = DailyColors.MissedText,
)

@Composable
fun DailyTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DailyDarkColorScheme,
        typography = MaterialTheme.typography,
        content = content,
    )
}
