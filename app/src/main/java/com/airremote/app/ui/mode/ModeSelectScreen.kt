package com.airremote.app.ui.mode

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airremote.app.core.designsystem.*
import com.airremote.app.core.model.AppMode

@Composable
fun ModeSelectScreen(
    onSelectMode: (AppMode) -> Unit
) {
    val logoPulse = rememberInfiniteTransition(label = "logo_pulse")
    val logoScale by logoPulse.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .brushedMetallicBackground(),
        contentAlignment = Alignment.Center
    ) {
        // Gold Aura Glow
        GoldGlowEffect(isActive = true)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            // Centered Illuminated AIRREMOTE Logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(logoScale)
            ) {
                Text(
                    text = "AIRREMOTE",
                    style = AirRemoteTypography.displayLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 48.sp,
                        letterSpacing = 6.sp,
                        color = AirRemoteColors.PrimaryGold
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Control Any Screen.",
                    style = AirRemoteTypography.headlineMedium.copy(
                        fontWeight = FontWeight.Light,
                        fontSize = 20.sp,
                        letterSpacing = 3.sp,
                        color = AirRemoteColors.TextSecondary
                    )
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            Text(
                text = "SELECT DEVICE ROLE",
                style = AirRemoteTypography.labelLarge.copy(
                    fontSize = 12.sp,
                    letterSpacing = 2.sp,
                    color = AirRemoteColors.TextMuted
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mode Selector Cards / Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // TV MODE BUTTON
                SkeuomorphicCard(
                    modifier = Modifier.width(180.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        SkeuomorphicButton(
                            onClick = { onSelectMode(AppMode.TV) },
                            text = "TV MODE",
                            icon = Icons.Default.Tv,
                            isGoldIlluminated = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Receiver Screen",
                            style = AirRemoteTypography.bodyMedium.copy(
                                fontSize = 12.sp,
                                color = AirRemoteColors.TextMuted
                            )
                        )
                    }
                }

                // REMOTE MODE BUTTON
                SkeuomorphicCard(
                    modifier = Modifier.width(180.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        SkeuomorphicButton(
                            onClick = { onSelectMode(AppMode.REMOTE) },
                            text = "REMOTE MODE",
                            icon = Icons.Default.PhoneAndroid,
                            isGoldIlluminated = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Gesture Remote Phone",
                            style = AirRemoteTypography.bodyMedium.copy(
                                fontSize = 12.sp,
                                color = AirRemoteColors.TextMuted
                            )
                        )
                    }
                }
            }
        }
    }
}
