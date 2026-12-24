package com.airremote.app.core.designsystem

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.atan2

@Composable
fun SkeuomorphicDial(
    value: Float, // 0.0 to 1.0
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp
) {
    var rotationAngle by remember { mutableStateOf(value * 300f - 150f) }
    val view = LocalView.current

    LaunchedEffect(value) {
        rotationAngle = value * 300f - 150f
    }

    Box(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
                    val touchPos = change.position
                    val angle = atan2(
                        (touchPos.y - center.y).toDouble(),
                        (touchPos.x - center.x).toDouble()
                    )
                    val degrees = Math.toDegrees(angle).toFloat()
                    val normalizedDegrees = (degrees + 360) % 360
                    val clampedValue = ((normalizedDegrees + 150) % 360 / 300f).coerceIn(0f, 1f)
                    
                    if (kotlin.math.abs(clampedValue - value) > 0.05f) {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                    onValueChange(clampedValue)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.width / 2f - 12.dp.toPx()

            // Dark Outer Bevel
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2C2C2C),
                        Color(0xFF141414),
                        Color(0xFF090909)
                    )
                ),
                radius = radius + 8.dp.toPx(),
                center = center
            )

            // Gold Outer Ring Track
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        AirRemoteColors.DarkGold,
                        AirRemoteColors.PrimaryGold,
                        AirRemoteColors.LightGold,
                        AirRemoteColors.PrimaryGold
                    )
                ),
                startAngle = 120f,
                sweepAngle = 300f,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx()),
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
            )

            // Brushed Metallic Inner Core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3A3A3A),
                        Color(0xFF1F1F1F),
                        Color(0xFF111111)
                    )
                ),
                radius = radius - 4.dp.toPx(),
                center = center
            )

            // Gold Position Indicator Notch
            val currentAngleRad = Math.toRadians((rotationAngle).toDouble())
            val indicatorX = center.x + (radius - 16.dp.toPx()) * kotlin.math.cos(currentAngleRad).toFloat()
            val indicatorY = center.y + (radius - 16.dp.toPx()) * kotlin.math.sin(currentAngleRad).toFloat()

            drawCircle(
                color = AirRemoteColors.AccentGold,
                radius = 6.dp.toPx(),
                center = Offset(indicatorX, indicatorY)
            )
            drawCircle(
                color = AirRemoteColors.PrimaryGold,
                radius = 10.dp.toPx(),
                center = Offset(indicatorX, indicatorY),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
