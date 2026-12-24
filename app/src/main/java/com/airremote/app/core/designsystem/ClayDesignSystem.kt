package com.airremote.app.core.designsystem

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Claymorphic Card: Puffy, 3D volumetric surface with soft outer drop shadow
 * and top-left specular highlight to mimic touchable modeling clay.
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    isElevated: Boolean = true,
    isLightVariant: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)

    val backgroundBrush = if (isLightVariant) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF3EAFF)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF280E4E),
                Color(0xFF180731),
                Color(0xFF0F031F)
            )
        )
    }

    val borderBrush = if (isLightVariant) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0x80DDD6FE),
                Color(0x228B5CF6)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x88FFFFFF),
                Color(0x44A78BFA),
                Color(0x05000000)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isElevated) 20.dp else 8.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = Color(0x668B5CF6)
            )
            .clip(shape)
            .background(backgroundBrush)
            .border(
                width = 2.dp,
                brush = borderBrush,
                shape = shape
            )
            .padding(contentPadding)
    ) {
        Column {
            content()
        }
    }
}

enum class ClayButtonStyle {
    PRIMARY_PURPLE,
    WHITE_PEARL,
    DARK_SURFACE,
    DANGER_RED
}

/**
 * Claymorphic Button: Inflated, touchable, spring-bouncy tactile button.
 */
@Composable
fun ClayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: ImageVector? = null,
    style: ClayButtonStyle = ClayButtonStyle.PRIMARY_PURPLE,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
    enabled: Boolean = true,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "btn_shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "btn_shimmer_alpha"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1.0f
            isPressed -> 0.94f
            isFocused -> 1.06f
            else -> 1.0f
        },
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "clay_press_scale"
    )

    val shape = RoundedCornerShape(cornerRadius)

    val (bgBrush, borderBrush, textColor, spotColor) = when (style) {
        ClayButtonStyle.PRIMARY_PURPLE -> Quad(
            Brush.verticalGradient(listOf(Color(0xFF9333EA), Color(0xFF7E22CE), Color(0xFF581C87))),
            Brush.verticalGradient(listOf(Color(0x99FFFFFF), Color(0x44C084FC), Color(0x11000000))),
            Color.White,
            Color(0x889333EA)
        )
        ClayButtonStyle.WHITE_PEARL -> Quad(
            Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3E8FF))),
            Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0x88DDD6FE), Color(0x228B5CF6))),
            Color(0xFF1E0B38),
            Color(0x558B5CF6)
        )
        ClayButtonStyle.DARK_SURFACE -> Quad(
            Brush.verticalGradient(listOf(Color(0xFF341561), Color(0xFF20093E))),
            Brush.verticalGradient(listOf(Color(0x55FFFFFF), Color(0x22A78BFA), Color(0x05000000))),
            Color.White,
            Color(0x44000000)
        )
        ClayButtonStyle.DANGER_RED -> Quad(
            Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))),
            Brush.verticalGradient(listOf(Color(0x99FFFFFF), Color(0x44F87171), Color(0x11000000))),
            Color.White,
            Color(0x88EF4444)
        )
    }

    val activeElevation = if (!enabled) 2.dp else if (isFocused) 22.dp else if (isPressed) 4.dp else 12.dp
    val activeSpotColor = if (!enabled) Color.Transparent else if (isFocused) Color.White.copy(alpha = 0.65f) else spotColor
    val activeBorderBrush = if (!enabled) {
        Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
    } else if (isFocused) {
        Brush.linearGradient(
            listOf(
                Color.White,
                Color.White.copy(alpha = shimmerAlpha),
                Color.White
            )
        )
    } else {
        borderBrush
    }

    val effectiveTextColor = if (enabled) textColor else Color.White.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = activeElevation,
                shape = shape,
                spotColor = activeSpotColor,
                ambientColor = if (isFocused && enabled) Color.White.copy(alpha = 0.35f) else Color.Black
            )
            .clip(shape)
            .background(if (enabled) bgBrush else Brush.linearGradient(listOf(Color(0xFF201633), Color(0xFF140D22))))
            .border(
                width = if (isFocused && enabled) 2.5.dp else 1.5.dp,
                brush = activeBorderBrush,
                shape = shape
            )
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        if (content != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                content()
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = text,
                        tint = effectiveTextColor,
                        modifier = Modifier.size(20.dp)
                    )
                    if (text != null) {
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }
                if (text != null) {
                    Text(
                        text = text,
                        style = AirRemoteTypography.labelLarge.copy(
                            color = effectiveTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * Claymorphic Pill Badge: Soft, inflated indicator.
 */
@Composable
fun ClayBadge(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isActive: Boolean = true,
    activeColor: Color = AirRemoteColors.SuccessGreen,
    inactiveColor: Color = AirRemoteColors.ErrorRed
) {
    val badgeColor = if (isActive) activeColor else inactiveColor

    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                spotColor = badgeColor.copy(alpha = 0.4f),
                ambientColor = Color.Black
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF2C1154),
                        Color(0xFF190632)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0x66FFFFFF),
                        badgeColor.copy(alpha = 0.5f),
                        Color(0x11000000)
                    )
                ),
                shape = CircleShape
            )
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = AirRemoteTypography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
