package com.airremote.app.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SamsungSharpSans = FontFamily.SansSerif
val Elgina = FontFamily.Cursive

val AirRemoteTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = SamsungSharpSans,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        letterSpacing = 2.sp,
        color = AirRemoteColors.TextPrimary
    ),
    displayMedium = TextStyle(
        fontFamily = SamsungSharpSans,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        letterSpacing = 1.5.sp,
        color = AirRemoteColors.TextPrimary
    ),
    headlineLarge = TextStyle(
        fontFamily = SamsungSharpSans,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        letterSpacing = 1.sp,
        color = AirRemoteColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = SamsungSharpSans,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        letterSpacing = 0.5.sp,
        color = AirRemoteColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = SamsungSharpSans,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        color = AirRemoteColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = SamsungSharpSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = AirRemoteColors.TextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = SamsungSharpSans,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        letterSpacing = 1.25.sp,
        color = AirRemoteColors.AccentPurple
    )
)
