package com.airremote.app.vision

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.airremote.app.core.designsystem.AirRemoteColors
import com.airremote.app.core.model.HandLandmark

// MediaPipe 21 Hand Connections
private val HAND_CONNECTIONS = listOf(
    // Wrist to Palm Base
    Pair(0, 1), Pair(0, 5), Pair(0, 17),
    // Thumb
    Pair(1, 2), Pair(2, 3), Pair(3, 4),
    // Index
    Pair(5, 6), Pair(6, 7), Pair(7, 8),
    // Middle
    Pair(9, 10), Pair(10, 11), Pair(11, 12), Pair(5, 9),
    // Ring
    Pair(13, 14), Pair(14, 15), Pair(15, 16), Pair(9, 13),
    // Pinky
    Pair(17, 18), Pair(18, 19), Pair(19, 20), Pair(13, 17)
)

@Composable
fun HandSkeletonOverlay(
    landmarks: List<HandLandmark>,
    modifier: Modifier = Modifier,
    isAirModeActive: Boolean = true
) {
    if (landmarks.isEmpty() || !isAirModeActive) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val pointMap = landmarks.associateBy { it.id }

        // Draw Skeleton Connections (Bones)
        for ((startId, endId) in HAND_CONNECTIONS) {
            val start = pointMap[startId]
            val end = pointMap[endId]

            if (start != null && end != null) {
                val startOffset = Offset(start.x * width, start.y * height)
                val endOffset = Offset(end.x * width, end.y * height)

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            AirRemoteColors.AccentGold,
                            AirRemoteColors.PrimaryGold
                        )
                    ),
                    start = startOffset,
                    end = endOffset,
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Draw Joints (Nodes)
        for (lm in landmarks) {
            val center = Offset(lm.x * width, lm.y * height)
            val isFingertip = lm.id in listOf(4, 8, 12, 16, 20)

            val radius = if (isFingertip) 8.dp.toPx() else 5.dp.toPx()

            // Outer Gold Glow Ring
            drawCircle(
                color = if (isFingertip) AirRemoteColors.LightGold else AirRemoteColors.AccentGold,
                radius = radius + 3.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Inner Metallic Node
            drawCircle(
                color = if (isFingertip) AirRemoteColors.PrimaryGold else AirRemoteColors.SurfaceDark,
                radius = radius,
                center = center
            )
        }
    }
}
