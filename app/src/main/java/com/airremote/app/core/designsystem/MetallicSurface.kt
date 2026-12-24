package com.airremote.app.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

fun Modifier.brushedMetallicBackground(): Modifier {
    return this.background(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF2E1158),
                Color(0xFF15072B),
                Color(0xFF0A0314)
            )
        )
    )
}
