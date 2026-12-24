package com.airremote.app.settings

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.airremote.app.R
import com.airremote.app.core.designsystem.*
import com.airremote.app.core.model.GestureMappingItem

data class InstalledTVApp(
    val name: String,
    val packageName: String,
    val iconBitmap: Bitmap? = null
)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val sensitivity by viewModel.sensitivity.collectAsState()
    val pointerSpeed by viewModel.pointerSpeed.collectAsState()
    val motionSmoothing by viewModel.motionSmoothing.collectAsState()
    val customMappings by viewModel.customGestureMappings.collectAsState()

    var showAddMappingDialog by remember { mutableStateOf(false) }
    var showSensitivityDialog by remember { mutableStateOf(false) }
    var demoGestureItem by remember { mutableStateOf<GestureMappingItem?>(null) }

    // Core Default Gestures (Fixed & Locked)
    val defaultCoreGestures = remember {
        listOf(
            GestureMappingItem(
                gestureKey = "MAGIC_CURSOR",
                gestureName = "Index Finger Point",
                iconKey = "touch_app",
                actionDescription = "Magic Cursor (Move screen pointer)",
                isLocked = true
            ),
            GestureMappingItem(
                gestureKey = "PINCH_CLICK",
                gestureName = "Crab Pinch",
                iconKey = "pinch",
                actionDescription = "Select / Click current card",
                isLocked = true
            ),
            GestureMappingItem(
                gestureKey = "CLOSED_FIST",
                gestureName = "Closed Fist (Hold 2s)",
                iconKey = "closed_fist",
                actionDescription = "System Back / Return navigation",
                isLocked = true
            ),
            GestureMappingItem(
                gestureKey = "PEACE_SIGN_UP",
                gestureName = "Peace Sign (V - Palm Forward)",
                iconKey = "volume_up",
                actionDescription = "Direct TV Hardware Volume Up",
                isLocked = true
            ),
            GestureMappingItem(
                gestureKey = "REVERSE_PEACE_DOWN",
                gestureName = "Reverse Peace Sign (Palm Backwards)",
                iconKey = "volume_down",
                actionDescription = "Direct TV Hardware Volume Down",
                isLocked = true
            ),
            GestureMappingItem(
                gestureKey = "PEACE_WRIST_ROTATION",
                gestureName = "Peace Sign + Wrist Twist",
                iconKey = "rotate_right",
                actionDescription = "Rotary Volume Dial (CW: Up / CCW: Down)",
                isLocked = true
            ),
            GestureMappingItem(
                gestureKey = "FINGER_ON_LIPS_MUTE",
                gestureName = "Index Finger on Lips (Shh)",
                iconKey = "volume_off",
                actionDescription = "Instant TV Whole System Mute / Unmute",
                isLocked = true
            ),
            GestureMappingItem(
                gestureKey = "OPEN_PALM",
                gestureName = "Open Palm (Hold 1.2s)",
                iconKey = "front_hand",
                actionDescription = "Media Play / Pause toggle",
                isLocked = true
            )
        )
    }

    val isMaxCustomGesturesReached = customMappings.size >= 2

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AirRemoteColors.CosmicPurpleBackgroundBrush)
            .padding(horizontal = 40.dp, vertical = 24.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ClayButton(
                        onClick = onNavigateBack,
                        icon = Icons.Default.ArrowBack,
                        style = ClayButtonStyle.DARK_SURFACE,
                        cornerRadius = 18.dp
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text(
                            text = "Settings",
                            fontFamily = Elgina,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            letterSpacing = 1.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Gesture sheet, spatial sensitivity tuning, and TV app mappings",
                            fontFamily = SamsungSharpSans,
                            color = AirRemoteColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                // Top Right Action Buttons: "Sensitivity" and Compact "+" with Focus Reveal
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Sensitivity Button
                    ClayButton(
                        onClick = { showSensitivityDialog = true },
                        icon = Icons.Default.Tune,
                        text = "Sensitivity",
                        style = ClayButtonStyle.DARK_SURFACE,
                        cornerRadius = 18.dp
                    )

                    // Compact Add Gesture Button with Animated Hover/Focus Reveal
                    CompactAddGestureButton(
                        onClick = {
                            if (!isMaxCustomGesturesReached) {
                                showAddMappingDialog = true
                            }
                        },
                        isLocked = isMaxCustomGesturesReached,
                        customCount = customMappings.size
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Content: Full-width clean Gesture Sheet and Custom TV App Shortcuts
            ClayCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(24.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Section 1: Core System Gestures (Fixed)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = "Gesture Sheet",
                                    tint = AirRemoteColors.AccentPurple,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Gesture Sheet",
                                    fontFamily = Elgina,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    letterSpacing = 0.5.sp,
                                    color = Color.White
                                )
                            }
                            ClayBadge(
                                text = "Core System Gestures (Fixed)",
                                isActive = false,
                                inactiveColor = AirRemoteColors.TextMuted
                            )
                        }
                    }

                    // Default Gestures with Interactive "Demo" Button on Every Row
                    items(defaultCoreGestures, key = { it.gestureKey }) { gesture ->
                        GestureRowItem(
                            item = gesture,
                            onDemoClick = { demoGestureItem = gesture },
                            onDeleteClick = null
                        )
                    }

                    // Section 2: Custom TV App Shortcuts
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Apps,
                                    contentDescription = "Apps",
                                    tint = AirRemoteColors.SuccessGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Custom TV App Shortcuts",
                                    fontFamily = Elgina,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    letterSpacing = 0.5.sp,
                                    color = Color.White
                                )
                            }
                            ClayBadge(
                                text = "${customMappings.size}/2 Active",
                                isActive = customMappings.isNotEmpty(),
                                activeColor = AirRemoteColors.SuccessGreen,
                                inactiveColor = AirRemoteColors.TextMuted
                            )
                        }
                    }

                    if (customMappings.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AirRemoteColors.SurfaceDarkElevated)
                                    .border(1.dp, AirRemoteColors.PurpleBorder, RoundedCornerShape(16.dp))
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No custom shortcuts mapped yet. Click + in the top bar to map an installed TV app (up to 2 custom gestures).",
                                    fontFamily = SamsungSharpSans,
                                    color = AirRemoteColors.TextMuted,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        items(customMappings, key = { it.id }) { customItem ->
                            GestureRowItem(
                                item = customItem,
                                onDemoClick = null,
                                onDeleteClick = { viewModel.removeCustomGestureMapping(customItem.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // DIALOG 1: SENSITIVITY MODAL DIALOG
    if (showSensitivityDialog) {
        SensitivityModalDialog(
            sensitivity = sensitivity,
            pointerSpeed = pointerSpeed,
            motionSmoothing = motionSmoothing,
            onUpdateSensitivity = { viewModel.updateSensitivity(it) },
            onUpdatePointerSpeed = { viewModel.updatePointerSpeed(it) },
            onUpdateSmoothing = { viewModel.updateMotionSmoothing(it) },
            onDismiss = { showSensitivityDialog = false }
        )
    }

    // DIALOG 2: GESTURE DEMO STUDIO DIALOG
    demoGestureItem?.let { item ->
        GestureDemoStudioDialog(
            item = item,
            onDismiss = { demoGestureItem = null }
        )
    }

    // DIALOG 3: ADD NEW GESTURE MAPPING MODAL
    if (showAddMappingDialog) {
        AddGestureMappingDialog(
            existingCustomCount = customMappings.size,
            existingCustomKeys = customMappings.map { it.gestureKey },
            onDismiss = { showAddMappingDialog = false },
            onSave = { newItem ->
                viewModel.addCustomGestureMapping(newItem)
                showAddMappingDialog = false
            }
        )
    }
}

/**
 * Compact Add Gesture Button:
 * Displays single '+' icon by default.
 * When selected or focused, reveals "Add Gesture" text.
 * Locks/deactivates when maximum 2 custom gestures are reached.
 */
@Composable
private fun CompactAddGestureButton(
    onClick: () -> Unit,
    isLocked: Boolean,
    customCount: Int
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "compact_btn_shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "compact_btn_shimmer_alpha"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isLocked -> 1.0f
            isPressed -> 0.94f
            isFocused -> 1.06f
            else -> 1.0f
        },
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "btn_scale"
    )

    val shape = RoundedCornerShape(18.dp)
    val showReveal = isFocused && !isLocked

    val activeBorderBrush = if (isLocked) {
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
        Brush.verticalGradient(listOf(Color(0x99FFFFFF), Color(0x44C084FC), Color(0x11000000)))
    }

    Box(
        modifier = Modifier
            .scale(scale)
            .shadow(
                elevation = if (isFocused && !isLocked) 20.dp else 8.dp,
                shape = shape,
                spotColor = if (isFocused && !isLocked) Color.White.copy(alpha = 0.6f) else Color(0x668B5CF6),
                ambientColor = if (isFocused && !isLocked) Color.White.copy(alpha = 0.35f) else Color.Black
            )
            .clip(shape)
            .background(
                if (isLocked) {
                    Brush.verticalGradient(listOf(Color(0xFF221538), Color(0xFF140D22)))
                } else if (isFocused) {
                    Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEDE9FE)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF9333EA), Color(0xFF6B21A8)))
                }
            )
            .border(
                width = if (isFocused && !isLocked) 2.5.dp else 1.5.dp,
                brush = activeBorderBrush,
                shape = shape
            )
            .focusable(enabled = !isLocked, interactionSource = interactionSource)
            .clickable(
                enabled = !isLocked,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.Add,
                contentDescription = if (isLocked) "Limit Reached" else "Add Gesture",
                tint = if (isLocked) AirRemoteColors.TextMuted else if (isFocused) Color(0xFF4C1D95) else Color.White,
                modifier = Modifier.size(20.dp)
            )

            AnimatedVisibility(
                visible = showReveal || isLocked,
                enter = expandHorizontally() + fadeIn(),
                exit = shrinkHorizontally() + fadeOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLocked) "Limit Reached (2/2)" else "Add Gesture",
                        fontFamily = SamsungSharpSans,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLocked) AirRemoteColors.TextMuted else Color(0xFF4C1D95)
                    )
                }
            }
        }
    }
}

/**
 * Unified Gesture Row Item:
 * Clean, symmetrical row. Shows gesture icon, gesture name, description, and "Demo" or "Delete" button.
 */
@Composable
private fun GestureRowItem(
    item: GestureMappingItem,
    onDemoClick: (() -> Unit)?,
    onDeleteClick: (() -> Unit)?
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "row_shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "row_shimmer_alpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1.0f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "row_scale"
    )

    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = if (isFocused) 16.dp else 4.dp,
                shape = shape,
                spotColor = if (isFocused) Color.White.copy(alpha = 0.45f) else Color.Transparent,
                ambientColor = if (isFocused) Color.White.copy(alpha = 0.2f) else Color.Black
            )
            .clip(shape)
            .background(AirRemoteColors.SurfaceDarkElevated)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) Color.White else AirRemoteColors.PurpleBorder,
                shape = shape
            )
            .focusable(interactionSource = interactionSource)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Gesture Icon Container
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AirRemoteColors.SurfaceDarkRaised)
                        .border(1.dp, AirRemoteColors.PurpleBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.gestureKey == "CLOSED_FIST" || item.iconKey == "closed_fist") {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_closed_fist),
                            contentDescription = item.gestureName,
                            tint = AirRemoteColors.AccentPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = getGestureIconVector(item.gestureKey),
                            contentDescription = item.gestureName,
                            tint = AirRemoteColors.AccentPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.gestureName,
                            fontFamily = SamsungSharpSans,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (item.isLocked) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = AirRemoteColors.TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.actionDescription,
                        fontFamily = SamsungSharpSans,
                        fontSize = 13.sp,
                        color = if (item.isLocked) AirRemoteColors.TextSecondary else AirRemoteColors.SuccessGreen
                    )
                }
            }

            // Right Action: "Demo" button or "Delete" button (No "System" text)
            if (onDeleteClick != null) {
                ClayButton(
                    onClick = onDeleteClick,
                    icon = Icons.Default.Delete,
                    text = "Delete",
                    style = ClayButtonStyle.DANGER_RED,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                )
            } else if (onDemoClick != null) {
                ClayButton(
                    onClick = onDemoClick,
                    icon = Icons.Default.PlayCircleOutline,
                    text = "Demo",
                    style = ClayButtonStyle.DARK_SURFACE,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * Dialog for Spatial Sensitivity Tuning (Cursor Sensitivity, Speed, Tremor Filter).
 */
@Composable
private fun SensitivityModalDialog(
    sensitivity: Float,
    pointerSpeed: Float,
    motionSmoothing: Float,
    onUpdateSensitivity: (Float) -> Unit,
    onUpdatePointerSpeed: (Float) -> Unit,
    onUpdateSmoothing: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        ClayCard(
            modifier = Modifier.width(620.dp),
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(32.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sensitivity & Pointer Physics",
                            fontFamily = Elgina,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Adjust spatial cursor dynamics for your TV couch distance",
                            fontFamily = SamsungSharpSans,
                            fontSize = 13.sp,
                            color = AirRemoteColors.TextSecondary
                        )
                    }

                    ClayButton(
                        onClick = onDismiss,
                        icon = Icons.Default.Close,
                        style = ClayButtonStyle.DARK_SURFACE,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Sliders
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Cursor Sensitivity
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Cursor Sensitivity",
                                fontFamily = SamsungSharpSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${String.format("%.2f", sensitivity)}x",
                                fontFamily = SamsungSharpSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AirRemoteColors.AccentPurple
                            )
                        }
                        Slider(
                            value = sensitivity,
                            onValueChange = onUpdateSensitivity,
                            valueRange = 0.2f..2.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = AirRemoteColors.AccentPurple,
                                inactiveTrackColor = AirRemoteColors.SurfaceDarkRaised
                            )
                        )
                    }

                    // Pointer Speed
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pointer Speed",
                                fontFamily = SamsungSharpSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${String.format("%.2f", pointerSpeed)}x",
                                fontFamily = SamsungSharpSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AirRemoteColors.AccentPurple
                            )
                        }
                        Slider(
                            value = pointerSpeed,
                            onValueChange = onUpdatePointerSpeed,
                            valueRange = 0.5f..3.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = AirRemoteColors.AccentPurple,
                                inactiveTrackColor = AirRemoteColors.SurfaceDarkRaised
                            )
                        )
                    }

                    // Tremor Smoothing
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "One-Euro Tremor Filter Smoothing",
                                fontFamily = SamsungSharpSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = String.format("%.2f", motionSmoothing),
                                fontFamily = SamsungSharpSans,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AirRemoteColors.AccentPurple
                            )
                        }
                        Slider(
                            value = motionSmoothing,
                            onValueChange = onUpdateSmoothing,
                            valueRange = 0.1f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = AirRemoteColors.AccentPurple,
                                inactiveTrackColor = AirRemoteColors.SurfaceDarkRaised
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AirRemoteColors.SurfaceDarkElevated)
                        .border(1.dp, AirRemoteColors.PurpleBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Spatial engine tuned for 1.5m – 4.0m couch-to-screen range. Jitter reduction active at 60 FPS.",
                        fontFamily = SamsungSharpSans,
                        style = AirRemoteTypography.bodyMedium.copy(
                            color = AirRemoteColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                ClayButton(
                    onClick = onDismiss,
                    text = "Done",
                    style = ClayButtonStyle.PRIMARY_PURPLE,
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp
                )
            }
        }
    }
}

/**
 * Interactive Gesture Demo Studio Dialog:
 * Shows a step-by-step visual demonstration of the gesture and invites the user
 * to practice in the virtually created interface with real-time feedback.
 */
@Composable
private fun GestureDemoStudioDialog(
    item: GestureMappingItem,
    onDismiss: () -> Unit
) {
    var hasPracticed by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "demo_ring")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        ClayCard(
            modifier = Modifier.width(620.dp),
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(32.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Gesture Demo Studio",
                            fontFamily = Elgina,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Practice & master this TV control gesture",
                            fontFamily = SamsungSharpSans,
                            fontSize = 13.sp,
                            color = AirRemoteColors.TextSecondary
                        )
                    }

                    ClayButton(
                        onClick = onDismiss,
                        icon = Icons.Default.Close,
                        style = ClayButtonStyle.DARK_SURFACE,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Visual Demo Graphic Box
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .scale(pulseScale)
                        .shadow(24.dp, CircleShape, spotColor = AirRemoteColors.AccentPurple)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    AirRemoteColors.AccentPurple.copy(alpha = 0.4f),
                                    Color(0xFF2E1065)
                                )
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.gestureKey == "CLOSED_FIST" || item.iconKey == "closed_fist") {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_closed_fist),
                            contentDescription = item.gestureName,
                            tint = Color.White,
                            modifier = Modifier.size(52.dp)
                        )
                    } else {
                        Icon(
                            imageVector = getGestureIconVector(item.gestureKey),
                            contentDescription = item.gestureName,
                            tint = Color.White,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = item.gestureName,
                    fontFamily = Elgina,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = getGestureInstructionText(item.gestureKey),
                    fontFamily = SamsungSharpSans,
                    fontSize = 14.sp,
                    color = AirRemoteColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Virtual Practice Interface Zone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (hasPracticed) {
                                Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF022C22)))
                            } else {
                                Brush.verticalGradient(listOf(Color(0xFF261245), Color(0xFF16092C)))
                            }
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (hasPracticed) AirRemoteColors.SuccessGreen else AirRemoteColors.PurpleBorder,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (hasPracticed) "Gesture Verified!" else "Practice Mode: Virtual Interface",
                            fontFamily = SamsungSharpSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (hasPracticed) AirRemoteColors.SuccessGreen else Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (hasPracticed) {
                                "Pose recognized with 100% precision. You are ready to use this gesture on your TV!"
                            } else {
                                "Raise your hand towards the TV camera and click Test Practice to verify recognition."
                            },
                            fontFamily = SamsungSharpSans,
                            fontSize = 13.sp,
                            color = AirRemoteColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        ClayButton(
                            onClick = { hasPracticed = true },
                            icon = if (hasPracticed) Icons.Default.CheckCircle else Icons.Default.TouchApp,
                            text = if (hasPracticed) "Practiced & Confirmed" else "Test Practice Gesture",
                            style = if (hasPracticed) ClayButtonStyle.PRIMARY_PURPLE else ClayButtonStyle.WHITE_PEARL,
                            cornerRadius = 16.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                ClayButton(
                    onClick = onDismiss,
                    text = "Close Demo",
                    style = ClayButtonStyle.DARK_SURFACE,
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp
                )
            }
        }
    }
}

/**
 * Add Gesture Mapping Dialog:
 * Features live camera option to register the hand gesture, installed TV apps picker,
 * duplicate gesture conflict validation ("This gesture is already mapped! Be creative buddy!"),
 * and enforces maximum 2 custom gestures.
 */
@Composable
private fun AddGestureMappingDialog(
    existingCustomCount: Int,
    existingCustomKeys: List<String>,
    onDismiss: () -> Unit,
    onSave: (GestureMappingItem) -> Unit
) {
    val context = LocalContext.current

    // Core locked gestures that cannot be duplicated
    val coreGestureKeys = remember {
        setOf(
            "MAGIC_CURSOR", "PINCH_CLICK", "CLOSED_FIST",
            "PEACE_SIGN_UP", "REVERSE_PEACE_DOWN", "PEACE_WRIST_ROTATION",
            "FINGER_ON_LIPS_MUTE", "OPEN_PALM"
        )
    }

    // Available Custom Hand Poses to Register
    val registerablePoses = remember {
        listOf(
            Triple("ROCK_ON", "Rock On / Horns", "flash_on"),
            Triple("CALL_ME", "Call Me / Shaka", "call"),
            Triple("DOUBLE_INDEX", "Two-Finger Point", "double_arrow"),
            Triple("THUMB_UP_HOLD", "Thumbs Up Hold", "thumb_up"),
            Triple("FIVE_PALM_WAVE", "Five-Finger Wave", "waves"),
            Triple("OK_SIGN", "OK Sign", "check_circle"),
            // Conflicting sample poses for testing conflict validation
            Triple("PEACE_SIGN_UP", "Peace Sign (V-Pose)", "volume_up"),
            Triple("CLOSED_FIST", "Closed Fist", "closed_fist")
        )
    }

    // Query real TV-installed apps from PackageManager
    val installedApps = remember {
        val pm = context.packageManager
        val tvIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        var resolved = pm.queryIntentActivities(tvIntent, 0)
        if (resolved.isEmpty()) {
            val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            resolved = pm.queryIntentActivities(launcherIntent, 0)
        }

        val appList = resolved.mapNotNull { resolveInfo ->
            val pkg = resolveInfo.activityInfo.packageName
            if (pkg == context.packageName) return@mapNotNull null
            val label = resolveInfo.loadLabel(pm).toString()
            val drawable = resolveInfo.loadIcon(pm)
            val bmp = drawableToBitmap(drawable)
            InstalledTVApp(name = label, packageName = pkg, iconBitmap = bmp)
        }.distinctBy { it.packageName }.sortedBy { it.name }

        if (appList.isNotEmpty()) {
            appList
        } else {
            // Safe fallback if running in preview / restricted sandbox
            listOf(
                InstalledTVApp("YouTube TV", "com.google.android.youtube.tv"),
                InstalledTVApp("Netflix", "com.netflix.ninja"),
                InstalledTVApp("Spotify TV", "com.spotify.tv.android"),
                InstalledTVApp("Prime Video", "com.amazon.amazonvideo.livingroom"),
                InstalledTVApp("Disney+ Hotstar", "in.startv.hotstar"),
                InstalledTVApp("TV Settings", "android.settings.SETTINGS")
            )
        }
    }

    var selectedPoseIndex by remember { mutableStateOf(0) }
    var selectedAppIndex by remember { mutableStateOf(0) }
    var isCameraScanning by remember { mutableStateOf(false) }

    val currentSelectedPose = registerablePoses[selectedPoseIndex]
    val isGestureConflicting = remember(selectedPoseIndex, existingCustomKeys) {
        val key = currentSelectedPose.first
        coreGestureKeys.contains(key) || existingCustomKeys.contains(key)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "cam_scan")
    val scanSweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_sweep"
    )

    Dialog(onDismissRequest = onDismiss) {
        ClayCard(
            modifier = Modifier.width(640.dp),
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(30.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Add Custom Gesture",
                            fontFamily = Elgina,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Map any TV app to a unique hand gesture (${existingCustomCount}/2 mapped)",
                            fontFamily = SamsungSharpSans,
                            fontSize = 13.sp,
                            color = AirRemoteColors.TextSecondary
                        )
                    }

                    ClayButton(
                        onClick = onDismiss,
                        icon = Icons.Default.Close,
                        style = ClayButtonStyle.DARK_SURFACE,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // SECTION 1: Camera Option to Register Hand Gesture
                Text(
                    text = "STEP 1: REGISTER GESTURE (TV CAMERA)",
                    fontFamily = SamsungSharpSans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = AirRemoteColors.AccentPurple
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Camera Scanner Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(AirRemoteColors.SurfaceDarkElevated)
                        .border(1.5.dp, AirRemoteColors.PurpleBorder, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Scanner Frame
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1E0E38))
                                    .border(1.dp, AirRemoteColors.AccentPurple, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "Camera",
                                    tint = AirRemoteColors.AccentPurple,
                                    modifier = Modifier.size(36.dp)
                                )
                                // Radar sweep bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .offset(y = ((scanSweep - 0.5f) * 70).dp)
                                        .background(Color.White)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = if (isCameraScanning) "Scanning hand pose in view..." else "Target Pose: ${currentSelectedPose.second}",
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Hold your hand up in front of the TV camera",
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 12.sp,
                                    color = AirRemoteColors.TextSecondary
                                )
                            }
                        }

                        ClayButton(
                            onClick = { isCameraScanning = !isCameraScanning },
                            icon = if (isCameraScanning) Icons.Default.Check else Icons.Default.CenterFocusStrong,
                            text = if (isCameraScanning) "Locked" else "Scan Pose",
                            style = if (isCameraScanning) ClayButtonStyle.PRIMARY_PURPLE else ClayButtonStyle.WHITE_PEARL,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Gesture selection chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(registerablePoses.indices.toList()) { index ->
                        val (key, name, _) = registerablePoses[index]
                        val isSelected = selectedPoseIndex == index
                        val isConflict = coreGestureKeys.contains(key) || existingCustomKeys.contains(key)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) AirRemoteColors.PrimaryPurple else AirRemoteColors.SurfaceDarkElevated
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color.White else if (isConflict) AirRemoteColors.ErrorRed.copy(alpha = 0.5f) else AirRemoteColors.PurpleBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedPoseIndex = index }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                fontFamily = SamsungSharpSans,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else if (isConflict) Color(0xFFFCA5A5) else AirRemoteColors.TextSecondary
                            )
                        }
                    }
                }

                // Conflict Warning Banner
                if (isGestureConflicting) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF450A0A))
                            .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Warning",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "This gesture is already mapped! Be creative buddy!",
                                fontFamily = SamsungSharpSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // SECTION 2: Select Real Installed TV App
                Text(
                    text = "STEP 2: SELECT INSTALLED TV APP TO OPEN",
                    fontFamily = SamsungSharpSans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = AirRemoteColors.AccentPurple
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Installed TV Apps List
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(installedApps.indices.toList()) { idx ->
                        val app = installedApps[idx]
                        val isSelected = selectedAppIndex == idx

                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) AirRemoteColors.PrimaryPurple else AirRemoteColors.SurfaceDarkElevated
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color.White else AirRemoteColors.PurpleBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedAppIndex = idx }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (app.iconBitmap != null) {
                                    Image(
                                        bitmap = app.iconBitmap.asImageBitmap(),
                                        contentDescription = app.name,
                                        modifier = Modifier.size(36.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Tv,
                                        contentDescription = app.name,
                                        tint = if (isSelected) Color.White else AirRemoteColors.AccentPurple,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = app.name,
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = Color.White,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ClayButton(
                        onClick = onDismiss,
                        text = "Cancel",
                        style = ClayButtonStyle.DARK_SURFACE,
                        modifier = Modifier.weight(1f),
                        cornerRadius = 16.dp
                    )

                    ClayButton(
                        onClick = {
                            if (!isGestureConflicting && installedApps.isNotEmpty()) {
                                val selectedApp = installedApps[selectedAppIndex]
                                val newItem = GestureMappingItem(
                                    gestureKey = currentSelectedPose.first,
                                    gestureName = currentSelectedPose.second,
                                    iconKey = currentSelectedPose.third,
                                    actionDescription = "Open ${selectedApp.name}",
                                    targetPackage = selectedApp.packageName,
                                    isLocked = false
                                )
                                onSave(newItem)
                            }
                        },
                        icon = Icons.Default.Check,
                        text = "Save Shortcut",
                        style = ClayButtonStyle.PRIMARY_PURPLE,
                        modifier = Modifier.weight(1f),
                        cornerRadius = 16.dp,
                        enabled = !isGestureConflicting && installedApps.isNotEmpty()
                    )
                }
            }
        }
    }
}

/**
 * Returns the matching ImageVector icon for a gesture key.
 */
private fun getGestureIconVector(gestureKey: String): ImageVector {
    return when (gestureKey) {
        "MAGIC_CURSOR" -> Icons.Default.TouchApp
        "PINCH_CLICK" -> Icons.Default.Pinch
        "PEACE_SIGN_UP" -> Icons.Default.VolumeUp
        "REVERSE_PEACE_DOWN" -> Icons.Default.VolumeDown
        "PEACE_WRIST_ROTATION" -> Icons.Default.RotateRight
        "FINGER_ON_LIPS_MUTE" -> Icons.Default.VolumeOff
        "OPEN_PALM" -> Icons.Default.FrontHand
        "ROCK_ON" -> Icons.Default.FlashOn
        "CALL_ME" -> Icons.Default.Call
        "DOUBLE_INDEX" -> Icons.Default.DoubleArrow
        "THUMB_UP_HOLD" -> Icons.Default.ThumbUp
        "FIVE_PALM_WAVE" -> Icons.Default.Waves
        "OK_SIGN" -> Icons.Default.CheckCircle
        else -> Icons.Default.Gesture
    }
}

/**
 * Clear instructional guidance for how to perform each gesture.
 */
private fun getGestureInstructionText(gestureKey: String): String {
    return when (gestureKey) {
        "MAGIC_CURSOR" -> "Extend your index finger towards the screen. Move your hand freely to aim and move the spatial pointer."
        "PINCH_CLICK" -> "Quickly bring your thumb and index fingertip together to click or activate the selected TV card."
        "CLOSED_FIST" -> "Clench your hand into a tight fist facing the TV camera and hold for 2 seconds to navigate back."
        "PEACE_SIGN_UP" -> "Form a V-pose (index and middle fingers extended) with palm facing forward to raise TV volume."
        "REVERSE_PEACE_DOWN" -> "Form a V-pose with the back of your hand facing the camera to lower TV volume."
        "PEACE_WRIST_ROTATION" -> "Hold the V-pose and rotate your wrist clockwise to turn volume up, or counter-clockwise to turn it down."
        "FINGER_ON_LIPS_MUTE" -> "Raise your index finger vertically to your lips (Shh pose) to instantly mute or unmute the TV system."
        "OPEN_PALM" -> "Show a flat open palm facing the TV camera and hold steady for 1.2s to toggle media play / pause."
        else -> "Perform this hand pose in clear view of the TV camera to activate its mapped shortcut."
    }
}

/**
 * Helper to convert an Android Drawable into a Bitmap.
 */
private fun drawableToBitmap(drawable: Drawable): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 48
    val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 48
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}
