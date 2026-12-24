package com.airremote.app.core.designsystem

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SkeuomorphicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: ImageVector? = null,
    isGoldIlluminated: Boolean = false,
    cornerRadius: Dp = 16.dp,
    elevation: Dp = 10.dp,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.6f),
        label = "button_scale"
    )

    val backgroundBrush = if (isPressed) {
        AirRemoteColors.PressedButtonBrush
    } else if (isGoldIlluminated) {
        AirRemoteColors.GoldMetallicBrush
    } else {
        AirRemoteColors.EmbossedButtonBrush
    }

    val borderStroke = if (isGoldIlluminated) {
        Brush.linearGradient(
            colors = listOf(
                AirRemoteColors.LightGold,
                AirRemoteColors.PrimaryGold,
                AirRemoteColors.AccentGold
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x80FFFFFF),
                AirRemoteColors.GoldBorder,
                Color(0x33000000)
            )
        )
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 2.dp else elevation,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = if (isGoldIlluminated) AirRemoteColors.PrimaryGold else Color.Black,
                spotColor = if (isGoldIlluminated) AirRemoteColors.AccentGold else Color.Black
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundBrush)
            .border(
                width = if (isGoldIlluminated) 2.dp else 1.dp,
                brush = borderStroke,
                shape = RoundedCornerShape(cornerRadius)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (content != null) {
                content()
            } else {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = text ?: "Button",
                        tint = if (isGoldIlluminated) AirRemoteColors.BackgroundMatte else AirRemoteColors.PrimaryGold,
                        modifier = Modifier.size(22.dp)
                    )
                    if (text != null) {
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }
                if (text != null) {
                    Text(
                        text = text,
                        style = AirRemoteTypography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isGoldIlluminated) AirRemoteColors.BackgroundMatte else AirRemoteColors.TextPrimary
                        )
                    )
                }
            }
        }
    }
}
