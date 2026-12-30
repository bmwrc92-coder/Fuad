package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FitPulseColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Color(0xFF0B1426),
    secondary = CyberCyan,
    onSecondary = Color(0xFF0B1426),
    tertiary = ElectricAmber,
    onTertiary = Color.White,
    background = DarkObsidian,
    onBackground = Color.White,
    surface = SlateCard,
    onSurface = Color.White,
    surfaceVariant = SlateBorder,
    onSurfaceVariant = LightSlateText,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun FitPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FitPulseColorScheme,
        typography = Typography,
        content = content
    )
}
