package com.airremote.app.core.designsystem

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.HapticFeedbackConstants
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airremote.app.core.model.GestureType
import kotlinx.coroutines.delay

@Composable
fun GestureConfirmationBadge(
    gesture: GestureType,
    confidence: Float,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val context = LocalContext.current
    var visibleGesture by remember { mutableStateOf<GestureType?>(null) }

    LaunchedEffect(gesture) {
        if (gesture != GestureType.NONE) {
            visibleGesture = gesture
            // Trigger Haptic Feedback
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            
            // Audio beep feedback
            try {
                val toneGen = ToneGenerator(AudioManager.STREAM_SYSTEM, 60)
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
            } catch (e: Exception) {
                // Ignore audio failure
            }

            delay(1200)
            visibleGesture = null
        }
    }

    AnimatedVisibility(
        visible = visibleGesture != null && visibleGesture != GestureType.NONE,
        enter = fadeIn(animationSpec = spring(stiffness = 400f)) + slideInVertically(initialOffsetY = { -60 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -60 }),
        modifier = modifier
    ) {
        val current = visibleGesture ?: return@AnimatedVisibility

        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = AirRemoteColors.PrimaryGold,
                    spotColor = AirRemoteColors.AccentGold
                )
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF1F1A08),
                            Color(0xFF2C240B),
                            Color(0xFF1F1A08)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            AirRemoteColors.LightGold,
                            AirRemoteColors.PrimaryGold,
                            AirRemoteColors.AccentGold
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = getGestureIcon(current),
                    contentDescription = current.displayName,
                    tint = AirRemoteColors.AccentGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "GESTURE CONFIRMED",
                        style = AirRemoteTypography.labelLarge.copy(
                            fontSize = 10.sp,
                            color = AirRemoteColors.PrimaryGold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        text = "${current.displayName} (${(confidence * 100).toInt()}%)",
                        style = AirRemoteTypography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = AirRemoteColors.TextPrimary
                        )
                    )
                }
            }
        }
    }
}

private fun getGestureIcon(gesture: GestureType): ImageVector {
    return when (gesture) {
        GestureType.MAGIC_CURSOR -> Icons.Default.TouchApp
        GestureType.PINCH_CLICK -> Icons.Default.Pinch
        GestureType.HOLD_PINCH_DRAG -> Icons.Default.PanTool
        GestureType.SWIPE_LEFT_BACK -> Icons.Default.ArrowBack
        GestureType.SWIPE_RIGHT_RECENT -> Icons.Default.Apps
        GestureType.CLOSED_FIST_HOME -> Icons.Default.Home
        GestureType.OPEN_PALM_PLAY_PAUSE -> Icons.Default.PlayArrow
        GestureType.THUMB_UP_VOL_UP -> Icons.Default.ThumbUp
        GestureType.THUMB_DOWN_VOL_DOWN -> Icons.Default.ThumbDown
        GestureType.ROTATE_WRIST_CW_VOL_UP -> Icons.Default.RotateRight
        GestureType.ROTATE_WRIST_CCW_VOL_DOWN -> Icons.Default.RotateLeft
        GestureType.TOGGLE_AIR_MODE -> Icons.Default.PowerSettingsNew
        GestureType.NONE -> Icons.Default.DoNotDisturb
        else -> Icons.Default.TouchApp
    }
}
