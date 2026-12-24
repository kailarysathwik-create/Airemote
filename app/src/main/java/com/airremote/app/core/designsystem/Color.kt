package com.airremote.app.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AirRemoteColors {
    // Cosmic Deep Purple Palette (Matches Airemote Cam & Web Demo)
    val BackgroundDeepPurple = Color(0xFF0A0314)
    val BackgroundMidPurple = Color(0xFF15072B)
    val BackgroundTopPurple = Color(0xFF2E1158)
    val BackgroundMatte = BackgroundDeepPurple

    val SurfaceDark = Color(0xFF16082B)
    val SurfaceDarkElevated = Color(0xFF240E44)
    val SurfaceDarkRaised = Color(0xFF2E1354)
    val SurfaceWhite = Color(0xFFFFFFFF)
    val SurfaceWhiteElevated = Color(0xFFF5EDFF)
    val SurfaceMetal = SurfaceDarkElevated

    // Signature Purples
    val PrimaryPurple = Color(0xFF8B5CF6)
    val AccentPurple = Color(0xFFA78BFA)
    val DarkPurple = Color(0xFF6D28D9)
    val LightPurple = Color(0xFFDDD6FE)
    val PurpleGlow = Color(0x668B5CF6)
    val PurpleBorder = Color(0x338B5CF6)
    val PurpleBorderBright = Color(0x80A78BFA)

    // Legacy Gold Aliases (redirected to Signature Purple for compatibility)
    val PrimaryGold = PrimaryPurple
    val AccentGold = AccentPurple
    val DarkGold = DarkPurple
    val LightGold = LightPurple
    val GoldGlow = PurpleGlow
    val GoldBorder = PurpleBorder
    val GoldBorderBright = PurpleBorderBright

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFD8B4FE)
    val TextMuted = Color(0xFF9CA3AF)
    val TextDark = Color(0xFF1A0A2E)

    val SuccessGreen = Color(0xFF34D399)
    val ErrorRed = Color(0xFFF87171)
    val InfoBlue = Color(0xFF60A5FA)

    // Signature Gradients
    val CosmicPurpleBackgroundBrush = Brush.verticalGradient(
        colors = listOf(
            BackgroundTopPurple,
            BackgroundMidPurple,
            BackgroundDeepPurple
        )
    )

    val RaisedPurpleBrush = Brush.linearGradient(
        colors = listOf(
            SurfaceDarkRaised,
            SurfaceDark
        )
    )

    val PearlWhiteBrush = Brush.verticalGradient(
        colors = listOf(
            SurfaceWhite,
            SurfaceWhiteElevated
        )
    )

    val GoldMetallicBrush = Brush.linearGradient(
        colors = listOf(
            LightPurple,
            PrimaryPurple,
            DarkPurple,
            AccentPurple,
            PrimaryPurple
        )
    )

    val DarkMetalBrush = Brush.verticalGradient(
        colors = listOf(
            SurfaceDarkElevated,
            SurfaceDark,
            BackgroundDeepPurple
        )
    )

    val EmbossedButtonBrush = Brush.verticalGradient(
        colors = listOf(
            PrimaryPurple,
            DarkPurple
        )
    )

    val PressedButtonBrush = Brush.verticalGradient(
        colors = listOf(
            BackgroundMidPurple,
            SurfaceDarkElevated,
            SurfaceDarkRaised
        )
    )
}

