package com.airremote.app.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airremote.app.core.designsystem.*
import com.airremote.app.core.model.HandLandmark

@Composable
fun DeveloperDashboard(
    landmarks: List<HandLandmark>,
    confidence: Float,
    fps: Int,
    latencyMs: Long,
    modifier: Modifier = Modifier
) {
    SkeuomorphicCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Text(
                text = "DEVELOPER TELEMETRY & LANDMARKS",
                style = AirRemoteTypography.labelLarge.copy(fontSize = 12.sp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "FPS: $fps", style = AirRemoteTypography.bodyMedium.copy(color = AirRemoteColors.SuccessGreen))
                Text(text = "Latency: ${latencyMs}ms", style = AirRemoteTypography.bodyMedium.copy(color = AirRemoteColors.AccentGold))
                Text(text = "Confidence: ${(confidence * 100).toInt()}%", style = AirRemoteTypography.bodyMedium.copy(color = AirRemoteColors.PrimaryGold))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Live 21 Hand Landmarks (3D Coordinates):",
                style = AirRemoteTypography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.height(120.dp)
            ) {
                items(landmarks) { lm ->
                    Text(
                        text = "ID #${lm.id}: X=%.3f, Y=%.3f, Z=%.3f".format(lm.x, lm.y, lm.z),
                        style = AirRemoteTypography.labelLarge.copy(fontSize = 11.sp, color = AirRemoteColors.TextSecondary)
                    )
                }
            }
        }
    }
}
