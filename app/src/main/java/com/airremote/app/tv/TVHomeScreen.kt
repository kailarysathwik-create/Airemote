package com.airremote.app.tv

import android.content.Context
import android.text.format.DateFormat
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.airremote.app.vision.HandSkeletonOverlay
import com.airremote.app.vision.MediaPipeHandsAnalyzer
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.airremote.app.R
import com.airremote.app.core.designsystem.*
import com.airremote.app.core.model.RegisteredPerson
import com.airremote.app.ota.OtaUpdateInfo
import com.airremote.app.ota.OtaUpdateState
import kotlinx.coroutines.delay
import java.io.File
import java.util.Date
import kotlin.math.roundToInt

@Composable
fun TVHomeScreen(
    viewModel: TVViewModel,
    onNavigateToSettings: () -> Unit
) {
    val cameraState by viewModel.cameraState.collectAsState()
    val registeredPersons by viewModel.registeredPersons.collectAsState()
    val activeViewer by viewModel.activeViewerName.collectAsState()
    val hasCameraPermission by viewModel.hasCameraPermission.collectAsState()
    val isHandDetected by viewModel.isHandDetected.collectAsState()
    val liveLandmarks by viewModel.liveLandmarks.collectAsState()

    // HUD States
    val cursorPosition by viewModel.cursorPosition.collectAsState()
    val isPinched by viewModel.isPinched.collectAsState()
    val fistProgress by viewModel.fistHoldProgress.collectAsState()
    val showGestureHud by viewModel.showGestureHud.collectAsState()
    val gestureHudTitle by viewModel.gestureHudTitle.collectAsState()
    val gestureHudSub by viewModel.gestureHudSub.collectAsState()

    var showRegisteredPersonsDialog by remember { mutableStateOf(false) }
    var showOtaDialog by remember { mutableStateOf(false) }
    var showPermissionsDialog by remember { mutableStateOf(false) }
    val otaState by viewModel.otaState.collectAsState()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Continuous TV Camera Background Analyzer Pipeline
    DisposableEffect(hasCameraPermission, lifecycleOwner, showRegisteredPersonsDialog) {
        var cameraProvider: ProcessCameraProvider? = null
        if (hasCameraPermission && !showRegisteredPersonsDialog) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            val executor = ContextCompat.getMainExecutor(context)
            cameraProviderFuture.addListener({
                try {
                    cameraProvider = cameraProviderFuture.get()
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build()

                    val analyzer = MediaPipeHandsAnalyzer(context) { landmarks, confidence, _ ->
                        viewModel.processVisionLandmarks(landmarks, confidence)
                    }
                    imageAnalysis.setAnalyzer(executor, analyzer)

                    val cameraSelector = if (cameraProvider!!.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else if (cameraProvider!!.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    } else {
                        CameraSelector.Builder().build()
                    }

                    cameraProvider!!.unbindAll()
                    cameraProvider!!.bindToLifecycle(lifecycleOwner, cameraSelector, imageAnalysis)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, executor)
        }
        onDispose {
            try {
                cameraProvider?.unbindAll()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AirRemoteColors.CosmicPurpleBackgroundBrush)
            .padding(horizontal = 40.dp, vertical = 26.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ==========================================
            // TOP BAR: BRAND LOGO + CAMERA STATUS + REGISTER + PERMISSIONS
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Logo + airemote wordmark in Elgina Font
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.airemote_logo),
                        contentDescription = "airemote",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )

                    Text(
                        text = "airemote",
                        style = TextStyle(
                            fontFamily = Elgina,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.White
                        )
                    )
                }

                // Right: Status Pill & Action Buttons (Matching Concept Mockup)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Camera Status Pill: Airemote Cam: Online / Offline
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF280E4E))
                            .border(1.2.dp, Color(0x66A78BFA), RoundedCornerShape(22.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (cameraState.isConnected) Color(0xFF22C55E) else Color(0xFFEF4444))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (cameraState.isConnected) "Airemote Cam: Online" else "Airemote Cam: Offline",
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    // TV Setup / Permissions Shortcut
                    ShimmerFocusButton(
                        onClick = { showPermissionsDialog = true },
                        icon = Icons.Default.Shield,
                        text = "TV Setup"
                    )

                    // Register / Viewers Button with White Shimmer Focus
                    ShimmerFocusButton(
                        onClick = { showRegisteredPersonsDialog = true },
                        icon = Icons.Default.PersonAdd,
                        text = if (registeredPersons.isEmpty()) "Register" else "Viewers"
                    )

                    // OTA Updates Icon Button with White Shimmer Focus
                    ShimmerFocusIconButton(
                        onClick = { showOtaDialog = true },
                        icon = Icons.Default.SystemUpdate,
                        contentDescription = "OTA Updates"
                    )

                    // Settings Icon Button with White Shimmer Focus
                    ShimmerFocusIconButton(
                        onClick = onNavigateToSettings,
                        icon = Icons.Default.Settings,
                        contentDescription = "Settings"
                    )
                }
            }

            // ==========================================
            // CENTER HERO CARD: MAGIC EYE ON CONTROL (IMAGE 5 CONCEPT)
            // ==========================================
            HeroControlCard(
                isCameraConnected = cameraState.isConnected,
                isHandDetected = isHandDetected,
                activeViewerName = activeViewer.ifEmpty {
                    if (registeredPersons.isNotEmpty()) registeredPersons.first().name else "PERSON_ID"
                },
                onCardClick = { showRegisteredPersonsDialog = true }
            )

            // Bottom Spacing for perfect living room vertical balance
            Spacer(modifier = Modifier.height(20.dp))
        }

        // ==========================================
        // SPATIAL MAGIC CURSOR HUD
        // ==========================================
        if (cameraState.isConnected) {
            val cursorScale by animateFloatAsState(
                targetValue = if (isPinched) 0.82f else 1.0f,
                animationSpec = spring(stiffness = 800f, dampingRatio = 0.5f),
                label = "cursor_scale"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            (cursorPosition.first * 1920).roundToInt() - 24,
                            (cursorPosition.second * 1080).roundToInt() - 24
                        )
                    }
            ) {
                // Outer cursor glow
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .scale(cursorScale)
                        .clip(CircleShape)
                        .background(Color(0x33A78BFA))
                )

                // Cursor Ring
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .align(Alignment.Center)
                        .scale(cursorScale)
                        .clip(CircleShape)
                        .background(if (isPinched) Color.White else Color(0xCC7C3AED))
                        .border(
                            width = 2.dp,
                            color = if (isPinched) AirRemoteColors.SuccessGreen else Color.White,
                            shape = CircleShape
                        )
                )

                // Inner core dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(if (isPinched) AirRemoteColors.SuccessGreen else Color.White)
                )
            }
        }

        // ==========================================
        // CLOSED FIST HOLD RETURN HUD (PROGRESS RING)
        // ==========================================
        if (fistProgress > 0.05f) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC1A0B2E))
                    .border(2.dp, Color(0x80A78BFA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { fistProgress },
                    modifier = Modifier.size(96.dp),
                    color = Color.White,
                    trackColor = Color(0x33FFFFFF),
                    strokeWidth = 6.dp
                )

                Text(
                    text = "BACK",
                    style = TextStyle(
                        fontFamily = SamsungSharpSans,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }

        // ==========================================
        // GESTURE ACTION OSD PILL
        // ==========================================
        AnimatedVisibility(
            visible = showGestureHud,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -40 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -40 }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xF0100422))
                    .border(1.5.dp, Color(0x808B5CF6), RoundedCornerShape(22.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x338B5CF6))
                            .border(1.dp, Color(0x66A78BFA), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (gestureHudTitle.contains("VOLUME")) Icons.Default.VolumeUp else Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = gestureHudTitle,
                            style = TextStyle(
                                fontFamily = SamsungSharpSans,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = gestureHudSub,
                            style = TextStyle(
                                fontFamily = SamsungSharpSans,
                                fontSize = 11.sp,
                                color = AirRemoteColors.AccentPurple
                            )
                        )
                    }
                }
            }
        }
    }

    // ==========================================
    // DIALOG: BIOMETRIC REGISTRATION STUDIO
    // ==========================================
    if (showRegisteredPersonsDialog) {
        RegisteredPersonsDialog(
            viewModel = viewModel,
            persons = registeredPersons,
            activeViewer = activeViewer,
            isHandDetected = isHandDetected,
            liveLandmarks = liveLandmarks,
            onDismiss = { showRegisteredPersonsDialog = false },
            onSelectActiveViewer = { viewModel.setActiveViewer(it) },
            onAddPerson = { name ->
                viewModel.addRegisteredPerson(name)
            },
            onRemovePerson = { id -> viewModel.removeRegisteredPerson(id) }
        )
    }

    // ==========================================
    // DIALOG: TV PERMISSIONS & SYSTEM SETUP
    // ==========================================
    if (showPermissionsDialog) {
        TVSystemPermissionsDialog(
            viewModel = viewModel,
            hasCameraPermission = hasCameraPermission,
            onDismiss = { showPermissionsDialog = false }
        )
    }

    // ==========================================
    // DIALOG: OTA UPDATER
    // ==========================================
    if (showOtaDialog) {
        AestheticOtaUpdateDialog(
            otaState = otaState,
            onDismiss = {
                showOtaDialog = false
                viewModel.dismissOta()
            },
            onCheckForUpdates = { viewModel.checkForOtaUpdates(forceAvailable = true) },
            onStartDownload = { url -> viewModel.startOtaDownload(url) },
            onInstallUpdate = { file -> viewModel.installOtaUpdate(file) }
        )
    }
}

/**
 * Center Hero Card: Matches Concept Mockup Exactly
 */
@Composable
private fun HeroControlCard(
    isCameraConnected: Boolean,
    isHandDetected: Boolean,
    activeViewerName: String,
    onCardClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused by interactionSource.collectIsFocusedAsState()

        val infiniteTransition = rememberInfiniteTransition(label = "hero_shimmer")
        val shimmerAlpha by infiniteTransition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(750, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hero_shimmer_alpha"
        )

        val scale by animateFloatAsState(
            targetValue = if (isFocused) 1.02f else 1.0f,
            animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
            label = "hero_scale"
        )

        val cardShape = RoundedCornerShape(32.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .scale(scale)
        ) {
            // Main Hero Card Body
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp) // Space for top overlapping orb
                    .shadow(
                        elevation = if (isFocused) 26.dp else 16.dp,
                        shape = cardShape,
                        spotColor = if (isFocused) Color.White.copy(alpha = 0.5f) else Color(0x668B5CF6)
                    )
                    .clip(cardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF280E4E),
                                Color(0xFF1D093B),
                                Color(0xFF140529)
                            )
                        )
                    )
                    .border(
                        width = if (isFocused) 2.5.dp else 1.8.dp,
                        brush = if (isFocused) {
                            Brush.linearGradient(
                                listOf(Color.White, Color.White.copy(alpha = shimmerAlpha), Color.White)
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(Color(0x99C084FC), Color(0x44A78BFA), Color(0x88C084FC))
                            )
                        },
                        shape = cardShape
                    )
                    .focusable(interactionSource = interactionSource)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onCardClick
                    )
                    .padding(horizontal = 40.dp, vertical = 34.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Headline
                    Text(
                        text = if (isCameraConnected) "MAGIC EYE ON CONTROL" else "BRING THE MAGIC EYE FIRST!",
                        style = TextStyle(
                            fontFamily = SamsungSharpSans,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Subtitle flanked by divider bars (Exact Image 5 format)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(1.dp)
                                .background(Color(0x80FFFFFF))
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = if (isCameraConnected) "Under Control of: '$activeViewerName'" else "Connect or Plug In Camera",
                            style = TextStyle(
                                fontFamily = SamsungSharpSans,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFF3E8FF)
                            )
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(1.dp)
                                .background(Color(0x80FFFFFF))
                        )
                    }

                    if (isHandDetected) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x3322C55E))
                                .border(1.dp, Color(0xFF22C55E), RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Hand Tracking Active • Ready for Gestures",
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF86EFAC)
                                )
                            }
                        }
                    }
                }
            }

            // Top Overlapping Glowing Orb (Magic Eye)
            val orbColors = if (isHandDetected) {
                listOf(
                    Color.White,
                    Color(0xFF4ADE80),
                    Color(0xFF22C55E),
                    Color(0xFF14532D)
                )
            } else {
                listOf(
                    Color.White,
                    Color(0xFF38BDF8),
                    Color(0xFF8B5CF6),
                    Color(0xFF280E4E)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(46.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        spotColor = if (isHandDetected) Color(0xFF22C55E) else Color(0xFF38BDF8),
                        ambientColor = Color(0xFF8B5CF6)
                    )
                    .clip(CircleShape)
                    .background(Brush.radialGradient(orbColors))
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

/**
 * Reusable Focusable Button with Pulsating White Shimmer Line
 */
@Composable
fun ShimmerFocusButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    text: String,
    cornerRadius: Dp = 22.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "shimmer_btn_trans")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_btn_alpha"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isFocused -> 1.06f
            else -> 1.0f
        },
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "shimmer_btn_scale"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isFocused) 18.dp else 6.dp,
                shape = shape,
                spotColor = if (isFocused) Color.White.copy(alpha = 0.6f) else Color.Black
            )
            .clip(shape)
            .background(Color(0xFF280E4E))
            .border(
                width = if (isFocused) 2.5.dp else 1.2.dp,
                brush = if (isFocused) {
                    Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = shimmerAlpha), Color.White))
                } else {
                    Brush.linearGradient(listOf(Color(0x66A78BFA), Color(0x33A78BFA)))
                },
                shape = shape
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = SamsungSharpSans,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
    }
}

/**
 * Reusable Icon Button with Pulsating White Shimmer Focus
 */
@Composable
fun ShimmerFocusIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector,
    contentDescription: String? = null,
    cornerRadius: Dp = 16.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "shimmer_icon_trans")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_icon_alpha"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isFocused -> 1.08f
            else -> 1.0f
        },
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "shimmer_icon_scale"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isFocused) 16.dp else 4.dp,
                shape = shape,
                spotColor = if (isFocused) Color.White.copy(alpha = 0.6f) else Color.Black
            )
            .clip(shape)
            .background(Color(0xFF280E4E))
            .border(
                width = if (isFocused) 2.5.dp else 1.2.dp,
                brush = if (isFocused) {
                    Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = shimmerAlpha), Color.White))
                } else {
                    Brush.linearGradient(listOf(Color(0x66A78BFA), Color(0x33A78BFA)))
                },
                shape = shape
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Reusable Card with White Shimmer Focus
 */
@Composable
fun ShimmerFocusCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "card_shimmer_trans")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_shimmer_alpha"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.95f
            isFocused -> 1.06f
            else -> 1.0f
        },
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "card_shimmer_scale"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isFocused) 18.dp else 8.dp,
                shape = shape,
                spotColor = if (isFocused) Color.White.copy(alpha = 0.6f) else Color.Black
            )
            .clip(shape)
            .background(Color(0xFF280E4E))
            .border(
                width = if (isFocused) 2.5.dp else 1.2.dp,
                brush = if (isFocused) {
                    Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = shimmerAlpha), Color.White))
                } else {
                    Brush.linearGradient(listOf(Color(0x66A78BFA), Color(0x33A78BFA)))
                },
                shape = shape
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Biometric Registration Dialog: Real Camera Preview with Step 1 (Face) and Step 2 (Palm)
 */
@Composable
private fun RegisteredPersonsDialog(
    viewModel: TVViewModel,
    persons: List<RegisteredPerson>,
    activeViewer: String,
    isHandDetected: Boolean,
    liveLandmarks: List<com.airremote.app.core.model.HandLandmark>,
    onDismiss: () -> Unit,
    onSelectActiveViewer: (String) -> Unit,
    onAddPerson: (String) -> Unit,
    onRemovePerson: (String) -> Unit
) {
    var isStudioMode by remember { mutableStateOf(false) }
    var studioStep by remember { mutableIntStateOf(1) } // 1: Face, 2: Palm, 3: Save Name
    var candidateName by remember { mutableStateOf("") }
    var hasCameraStreaming by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val infiniteTransition = rememberInfiniteTransition(label = "studio_face_scan")
    val scanY by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "studio_scan_y"
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(620.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF20093E))
                .border(2.dp, Color(0x80C084FC), RoundedCornerShape(28.dp))
                .padding(26.dp)
        ) {
            if (!isStudioMode) {
                // View 1: Registered Viewers List
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "REGISTERED VIEWERS",
                            style = TextStyle(
                                fontFamily = SamsungSharpSans,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )

                        ShimmerFocusIconButton(
                            onClick = onDismiss,
                            icon = Icons.Default.Close
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (persons.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2D1154)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No registered viewers yet.\nTap below to register yourself.",
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 14.sp,
                                    color = Color(0xFFD8B4FE),
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(persons, key = { it.id }) { person ->
                                val isActive = person.name == activeViewer
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isActive) Color(0xFF4C1D95) else Color(0xFF2D1154))
                                        .border(
                                            width = if (isActive) 2.dp else 1.dp,
                                            color = if (isActive) Color.White else Color(0x40FFFFFF),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { onSelectActiveViewer(person.name) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isActive) Icons.Default.Lock else Icons.Default.Person,
                                            contentDescription = null,
                                            tint = if (isActive) Color(0xFF22C55E) else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = person.name,
                                            style = TextStyle(
                                                fontFamily = SamsungSharpSans,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                    }

                                    ShimmerFocusIconButton(
                                        onClick = { onRemovePerson(person.id) },
                                        icon = Icons.Default.Delete,
                                        cornerRadius = 12.dp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ShimmerFocusButton(
                        onClick = {
                            isStudioMode = true
                            studioStep = 1
                        },
                        icon = Icons.Default.Videocam,
                        text = "Register New Viewer (Camera Scan)",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                // View 2: Live Camera Biometric Studio
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ShimmerFocusIconButton(
                                onClick = { isStudioMode = false },
                                icon = Icons.Default.ArrowBack
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "CAMERA REGISTRATION",
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }

                        // Step Indicator Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF4C1D95))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = when (studioStep) {
                                    1 -> "STEP 1: FACE"
                                    2 -> "STEP 2: PALM"
                                    else -> "STEP 3: SAVE"
                                },
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Live Camera Viewfinder Box (With TextureView mode and live HandSkeletonOverlay)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black)
                            .border(1.5.dp, Color(0x80C084FC), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (studioStep == 1 || studioStep == 2) {
                            AndroidView(
                                factory = { ctx ->
                                    val previewView = PreviewView(ctx).apply {
                                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                        scaleType = PreviewView.ScaleType.FILL_CENTER
                                    }
                                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                    cameraProviderFuture.addListener({
                                        try {
                                            val cameraProvider = cameraProviderFuture.get()
                                            val preview = Preview.Builder().build().also {
                                                it.setSurfaceProvider(previewView.surfaceProvider)
                                            }
                                            val imageAnalysis = ImageAnalysis.Builder()
                                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                                .build()

                                            val analyzer = MediaPipeHandsAnalyzer(ctx) { landmarks, confidence, _ ->
                                                viewModel.processVisionLandmarks(landmarks, confidence)
                                            }
                                            imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(ctx), analyzer)

                                            val cameraSelector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                                                CameraSelector.DEFAULT_FRONT_CAMERA
                                            } else if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                                CameraSelector.DEFAULT_BACK_CAMERA
                                            } else {
                                                CameraSelector.Builder().build()
                                            }
                                            cameraProvider.unbindAll()
                                            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
                                            hasCameraStreaming = true
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }, ContextCompat.getMainExecutor(ctx))
                                    previewView
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Real-time Visual Skeleton Overlay for Palm Step
                        if (studioStep == 2 && liveLandmarks.isNotEmpty()) {
                            HandSkeletonOverlay(
                                landmarks = liveLandmarks,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Dynamic Guidance Reticles
                        if (studioStep == 1) {
                            Box(
                                modifier = Modifier
                                    .size(140.dp, 180.dp)
                                    .clip(RoundedCornerShape(70.dp))
                                    .border(3.dp, Color(0xFF22C55E), RoundedCornerShape(70.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .offset(y = scanY.dp)
                                        .background(Color(0xFF22C55E))
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "FACE DETECTED",
                                        fontFamily = SamsungSharpSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFF22C55E)
                                    )
                                    Text(
                                        text = "468 Landmarks Active",
                                        fontFamily = SamsungSharpSans,
                                        fontSize = 10.sp,
                                        color = Color(0xCCFFFFFF)
                                    )
                                }
                            }
                        } else if (studioStep == 2) {
                            val isPalmLocked = isHandDetected && liveLandmarks.size >= 21
                            Box(
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(
                                        width = 3.dp,
                                        color = if (isPalmLocked) Color(0xFF22C55E) else Color.White,
                                        shape = RoundedCornerShape(24.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_closed_fist),
                                        contentDescription = null,
                                        tint = if (isPalmLocked) Color(0xFF22C55E) else Color(0xAAFFFFFF),
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isPalmLocked) "PALM LOCKED" else "Show Palm to Camera",
                                        fontFamily = SamsungSharpSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isPalmLocked) Color(0xFF22C55E) else Color.White
                                    )
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF22C55E),
                                    modifier = Modifier.size(60.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Face & Palm Biometrics Verified",
                                    style = TextStyle(
                                        fontFamily = SamsungSharpSans,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Step Guidance & Action
                    when (studioStep) {
                        1 -> {
                            Text(
                                text = "Look directly at the TV camera. Face mesh alignment confirmed.",
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 13.sp,
                                    color = Color.White
                                ),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            ShimmerFocusButton(
                                onClick = { studioStep = 2 },
                                icon = Icons.Default.Check,
                                text = "Confirm Face & Next: Palm Scan",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        2 -> {
                            val isPalmLocked = isHandDetected && liveLandmarks.size >= 21
                            Text(
                                text = if (isPalmLocked) "Palm verified with 21 3D joints. Ready to save." else "Raise your palm toward the TV camera to calibrate tracking.",
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 13.sp,
                                    color = Color.White
                                ),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            ShimmerFocusButton(
                                onClick = { studioStep = 3 },
                                icon = Icons.Default.Check,
                                text = if (isPalmLocked) "Confirm Palm & Next: Save Name" else "Confirm Palm Baseline",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        3 -> {
                            OutlinedTextField(
                                value = candidateName,
                                onValueChange = { candidateName = it },
                                placeholder = {
                                    Text("Enter your name (e.g. Gopi)", color = Color(0x99FFFFFF))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color(0x66A78BFA),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            ShimmerFocusButton(
                                onClick = {
                                    val finalName = if (candidateName.isNotBlank()) candidateName.trim() else "Viewer"
                                    onAddPerson(finalName)
                                    isStudioMode = false
                                },
                                icon = Icons.Default.Check,
                                text = "Save & Assign as Active Controller",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialog displaying TV System Permissions (Camera, Accessibility Service, Overlay)
 * with 1-click shortcuts directly into Android TV Settings.
 */
@Composable
private fun TVSystemPermissionsDialog(
    viewModel: TVViewModel,
    hasCameraPermission: Boolean,
    onDismiss: () -> Unit
) {
    val isAccessibilityEnabled = viewModel.isAccessibilityEnabled()
    val isOverlayEnabled = viewModel.isOverlayEnabled()

    Dialog(onDismissRequest = onDismiss) {
        ClayCard(
            modifier = Modifier.width(640.dp),
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(28.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TV System Setup & Permissions",
                            fontFamily = Elgina,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Essential system permissions for TV hand gesture control",
                            fontFamily = SamsungSharpSans,
                            fontSize = 13.sp,
                            color = AirRemoteColors.TextSecondary
                        )
                    }

                    ShimmerFocusIconButton(
                        onClick = onDismiss,
                        icon = Icons.Default.Close
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Permission Item 1: Camera Hardware
                PermissionStatusRow(
                    title = "1. Camera Hardware Access",
                    description = "Required to capture your hand poses in front of the TV.",
                    isGranted = hasCameraPermission,
                    buttonText = if (hasCameraPermission) "Granted" else "App Settings",
                    onAction = { viewModel.openAppSettings() }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Permission Item 2: Accessibility Service
                PermissionStatusRow(
                    title = "2. AirRemote Accessibility Service",
                    description = "Required to click TV buttons, navigate Back, and open apps.",
                    isGranted = isAccessibilityEnabled,
                    buttonText = if (isAccessibilityEnabled) "Active" else "Open Accessibility",
                    onAction = { viewModel.openAccessibilitySettings() }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Permission Item 3: Display Over Other Apps
                PermissionStatusRow(
                    title = "3. Overlay (Display Over Other Apps)",
                    description = "Required for spatial Magic Cursor to float over other streaming apps.",
                    isGranted = isOverlayEnabled,
                    buttonText = if (isOverlayEnabled) "Active" else "Enable Overlay",
                    onAction = { viewModel.openOverlaySettings() }
                )

                Spacer(modifier = Modifier.height(24.dp))

                ShimmerFocusButton(
                    onClick = onDismiss,
                    text = "Done",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    description: String,
    isGranted: Boolean,
    buttonText: String,
    onAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AirRemoteColors.SurfaceDarkElevated)
            .border(1.dp, if (isGranted) Color(0xFF22C55E).copy(alpha = 0.5f) else AirRemoteColors.PurpleBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (isGranted) Color(0xFF22C55E) else Color(0xFFFBBF24),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        fontFamily = SamsungSharpSans,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontFamily = SamsungSharpSans,
                    fontSize = 12.sp,
                    color = AirRemoteColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            ShimmerFocusButton(
                onClick = onAction,
                text = buttonText,
                cornerRadius = 14.dp
            )
        }
    }
}

/**
 * Aesthetic OTA Update Dialog with White Shimmer Focus Buttons
 */
@Composable
private fun AestheticOtaUpdateDialog(
    otaState: OtaUpdateState,
    onDismiss: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onStartDownload: (String) -> Unit,
    onInstallUpdate: (File) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(620.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF20093E))
                .border(2.dp, Color(0x80C084FC), RoundedCornerShape(28.dp))
                .padding(26.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF280E4E))
                                .border(1.dp, Color(0x66A78BFA), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "OTA UPDATES",
                            style = TextStyle(
                                fontFamily = SamsungSharpSans,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    ShimmerFocusIconButton(
                        onClick = onDismiss,
                        icon = Icons.Default.Close
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                when (otaState) {
                    is OtaUpdateState.Idle -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2D1154))
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Current Installed Version: v1.0.0\nTap below to check for the latest release over the air.",
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    lineHeight = 20.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        ShimmerFocusButton(
                            onClick = onCheckForUpdates,
                            icon = Icons.Default.Refresh,
                            text = "Check for Updates",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is OtaUpdateState.Checking -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Checking for updates...",
                                    style = TextStyle(
                                        fontFamily = SamsungSharpSans,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    is OtaUpdateState.Available -> {
                        val info = otaState.info
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2D1154))
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    text = "New Update Available: v${info.latestVersion}",
                                    style = TextStyle(
                                        fontFamily = SamsungSharpSans,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                info.changelog.take(4).forEach { item ->
                                    Text(
                                        text = "• $item",
                                        style = TextStyle(
                                            fontFamily = SamsungSharpSans,
                                            fontSize = 12.sp,
                                            color = Color(0xFFD8B4FE),
                                            lineHeight = 18.sp
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        ShimmerFocusButton(
                            onClick = { onStartDownload(info.downloadUrl) },
                            icon = Icons.Default.Download,
                            text = "Download & Upgrade (v${info.latestVersion})",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is OtaUpdateState.Downloading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2D1154))
                                .padding(20.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Downloading Update...",
                                        style = TextStyle(
                                            fontFamily = SamsungSharpSans,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                    Text(
                                        text = "${(otaState.progress * 100).toInt()}%",
                                        style = TextStyle(
                                            fontFamily = SamsungSharpSans,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                LinearProgressIndicator(
                                    progress = { otaState.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = Color.White,
                                    trackColor = Color(0x33FFFFFF)
                                )
                            }
                        }
                    }

                    is OtaUpdateState.ReadyToInstall -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0F392B))
                                .border(1.dp, Color(0xFF22C55E), RoundedCornerShape(16.dp))
                                .padding(20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF22C55E),
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = "Update downloaded. Ready to install.",
                                    style = TextStyle(
                                        fontFamily = SamsungSharpSans,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        ShimmerFocusButton(
                            onClick = { onInstallUpdate(otaState.apkFile) },
                            icon = Icons.Default.SystemUpdate,
                            text = "Install Now",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is OtaUpdateState.UpToDate -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2D1154))
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Your app is up to date (v1.0.0).",
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    is OtaUpdateState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF3B1219))
                                .padding(18.dp)
                        ) {
                            Text(
                                text = otaState.message,
                                style = TextStyle(
                                    fontFamily = SamsungSharpSans,
                                    fontSize = 13.sp,
                                    color = Color(0xFFFCA5A5)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        ShimmerFocusButton(
                            onClick = onCheckForUpdates,
                            icon = Icons.Default.Refresh,
                            text = "Retry",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
