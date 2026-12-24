package com.airremote.app.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AirRemoteColors.PrimaryPurple,
    secondary = AirRemoteColors.AccentPurple,
    background = AirRemoteColors.BackgroundDeepPurple,
    surface = AirRemoteColors.SurfaceDark,
    onPrimary = AirRemoteColors.TextPrimary,
    onSecondary = AirRemoteColors.TextPrimary,
    onBackground = AirRemoteColors.TextPrimary,
    onSurface = AirRemoteColors.TextPrimary,
    error = AirRemoteColors.ErrorRed
)

@Composable
fun AirRemoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = AirRemoteTypography,
        content = content
    )
}
