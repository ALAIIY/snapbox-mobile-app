package com.example.snapboxmobileapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable




private val SnapBoxColors = lightColorScheme(
    primary = Accent,
    onPrimary = TextPrimary,
    background = Bg,
    onBackground = TextPrimary,
    surface = SurfaceColor,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextMuted,
    outline = Border,
    error = ErrorColor
)

@Composable
fun SnapBoxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SnapBoxColors,
        typography = Typography,
        content = content
    )
}