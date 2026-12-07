package com.Bohkoxu0.Nitlas.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VelvetColorScheme = darkColorScheme(
    primary = VelvetPalette.Primary,
    onPrimary = VelvetPalette.BackgroundNear,
    primaryContainer = VelvetPalette.PrimaryBright,
    onPrimaryContainer = VelvetPalette.BackgroundDeepest,
    secondary = VelvetPalette.Secondary,
    onSecondary = VelvetPalette.BackgroundDeepest,
    secondaryContainer = VelvetPalette.SurfaceHighest,
    onSecondaryContainer = VelvetPalette.TextSecondary,
    tertiary = VelvetPalette.AccentMint,
    onTertiary = VelvetPalette.BackgroundDeepest,
    background = VelvetPalette.BackgroundBase,
    onBackground = VelvetPalette.TextPrimary,
    surface = VelvetPalette.SurfaceSheet,
    onSurface = VelvetPalette.TextPrimary,
    surfaceVariant = VelvetPalette.SurfaceRaised,
    onSurfaceVariant = VelvetPalette.TextMuted,
    outline = VelvetPalette.Hairline,
    outlineVariant = VelvetPalette.Peg,
    error = VelvetPalette.AccentAmber,
    onError = VelvetPalette.BackgroundDeepest
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VelvetColorScheme,
        typography = AppTypography,
        content = content
    )
}
