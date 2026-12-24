package com.airremote.app.remote

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.airremote.app.core.designsystem.*
import com.airremote.app.core.model.CommandType
import com.airremote.app.network.WebSocketClientManager
import com.airremote.app.vision.HandSkeletonOverlay

@Composable
fun RemoteHomeScreen(
    viewModel: RemoteViewModel,
    onNavigateToPairing: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateBackToModeSelect: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val landmarks by viewModel.landmarks.collectAsState()
    val currentGesture by viewModel.currentGesture.collectAsState()
    val confidence by viewModel.confidence.collectAsState()
    val fps by viewModel.fps.collectAsState()
    val latencyMs by viewModel.latencyMs.collectAsState()
    val isAirModeActive by viewModel.isAirModeActive.collectAsState()
    val isBatterySaverActive by viewModel.isBatterySaverActive.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> hasCameraPermission = isGranted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA
        }
    }

    DisposableEffect(hasCameraPermission) {
        if (hasCameraPermission) {
            val analyzer = viewModel.createCameraAnalyzer()
            cameraController.setImageAnalysisAnalyzer(
                ContextCompat.getMainExecutor(context),
                analyzer
            )
            cameraController.bindToLifecycle(lifecycleOwner)
        }
        onDispose {
            cameraController.unbind()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .brushedMetallicBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeuomorphicButton(
                    onClick = onNavigateBackToModeSelect,
                    icon = Icons.Default.SwapHoriz,
                    text = "Mode"
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "AIRREMOTE",
                        style = AirRemoteTypography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = AirRemoteColors.PrimaryGold,
                            letterSpacing = 2.sp
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (connectionState == WebSocketClientManager.ConnectionState.CONNECTED)
                                        AirRemoteColors.SuccessGreen else AirRemoteColors.ErrorRed
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (connectionState == WebSocketClientManager.ConnectionState.CONNECTED) "TV CONNECTED" else "NOT CONNECTED",
                            style = AirRemoteTypography.bodyMedium.copy(fontSize = 11.sp, color = AirRemoteColors.TextSecondary)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeuomorphicButton(
                        onClick = onNavigateToPairing,
                        icon = Icons.Default.QrCodeScanner
                    )
                    SkeuomorphicButton(
                        onClick = onNavigateToSettings,
                        icon = Icons.Default.Settings
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Camera Preview & Skeleton Overlay Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 2.dp,
                        brush = AirRemoteColors.GoldMetallicBrush,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission && !isBatterySaverActive) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                this.controller = cameraController
                                cameraController.bindToLifecycle(lifecycleOwner)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Hand Skeleton Canvas
                    HandSkeletonOverlay(
                        landmarks = landmarks,
                        isAirModeActive = isAirModeActive
                    )
                } else {
                    Text(
                        text = if (isBatterySaverActive) "Battery Saver Active (Camera Paused)" else "Camera Permission Required",
                        style = AirRemoteTypography.bodyMedium.copy(color = AirRemoteColors.TextMuted)
                    )
                }

                // Top Overlay Telemetry Chip
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xBB000000))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "FPS: $fps | Latency: ${latencyMs}ms | Conf: ${(confidence * 100).toInt()}%",
                        style = AirRemoteTypography.labelLarge.copy(fontSize = 11.sp, color = AirRemoteColors.AccentGold)
                    )
                }

                // Air Mode Status Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    SkeuomorphicButton(
                        onClick = { viewModel.toggleAirMode() },
                        text = if (isAirModeActive) "AIR MODE ON" else "AIR MODE OFF",
                        isGoldIlluminated = isAirModeActive,
                        icon = Icons.Default.PowerSettingsNew
                    )
                }

                // USER REQUESTED GESTURE CONFIRMATION INDICATOR OVERLAY
                GestureConfirmationBadge(
                    gesture = currentGesture,
                    confidence = confidence,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Control Toggles Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Battery Saver",
                        style = AirRemoteTypography.bodyMedium.copy(color = AirRemoteColors.TextSecondary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SkeuomorphicSwitch(
                        checked = isBatterySaverActive,
                        onCheckedChange = { viewModel.toggleBatterySaver() }
                    )
                }

                Text(
                    text = "Active: ${currentGesture.displayName}",
                    style = AirRemoteTypography.headlineMedium.copy(
                        color = AirRemoteColors.PrimaryGold,
                        fontSize = 14.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Skeuomorphic D-Pad & Action Buttons Grid
            SkeuomorphicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // D-Pad Row 1 (Navigation)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.BACK) },
                            icon = Icons.Default.ArrowBack,
                            text = "Back"
                        )
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.HOME) },
                            icon = Icons.Default.Home,
                            text = "Home",
                            isGoldIlluminated = true
                        )
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.RECENT_APPS) },
                            icon = Icons.Default.Apps,
                            text = "Recents"
                        )
                    }

                    // D-Pad Row 2 (Media Controls)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.PREV_TRACK) },
                            icon = Icons.Default.SkipPrevious
                        )
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.PLAY_PAUSE) },
                            icon = Icons.Default.PlayArrow,
                            isGoldIlluminated = true,
                            cornerRadius = 24.dp
                        )
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.NEXT_TRACK) },
                            icon = Icons.Default.SkipNext
                        )
                    }

                    // D-Pad Row 3 (Volume & Mute)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.VOL_DOWN) },
                            icon = Icons.Default.VolumeDown,
                            text = "Vol -"
                        )
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.MUTE) },
                            icon = Icons.Default.VolumeMute,
                            text = "Mute"
                        )
                        SkeuomorphicButton(
                            onClick = { viewModel.sendManualCommand(CommandType.VOL_UP) },
                            icon = Icons.Default.VolumeUp,
                            text = "Vol +"
                        )
                    }
                }
            }
        }
    }
}
