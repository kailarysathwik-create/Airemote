package com.airremote.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.airremote.app.core.designsystem.AirRemoteColors
import com.airremote.app.core.designsystem.AirRemoteTheme
import com.airremote.app.core.designsystem.Elgina
import com.airremote.app.settings.SettingsViewModel
import com.airremote.app.tv.TVViewModel
import com.airremote.app.ui.navigation.AirRemoteNavigation
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val tvViewModel: TVViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            tvViewModel.setCameraPermissionGranted(isGranted)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verify and request Camera Permission immediately on launch
        val hasCameraPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        tvViewModel.setCameraPermissionGranted(hasCameraPermission)

        if (!hasCameraPermission) {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        setContent {
            AirRemoteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AirRemoteColors.BackgroundMatte
                ) {
                    var showIntro by remember { mutableStateOf(true) }

                    LaunchedEffect(Unit) {
                        delay(1500)
                        showIntro = false
                    }

                    AnimatedContent(
                        targetState = showIntro,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(500)) togetherWith
                                    fadeOut(animationSpec = tween(500))
                        },
                        label = "intro_transition"
                    ) { isIntro ->
                        if (isIntro) {
                            AiremoteMinimalIntro()
                        } else {
                            AirRemoteNavigation(
                                tvViewModel = tvViewModel,
                                settingsViewModel = settingsViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiremoteMinimalIntro() {
    var startAnim by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnim = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "logo_fade"
    )

    val scale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 350f),
        label = "logo_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AirRemoteColors.CosmicPurpleBackgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .alpha(alpha)
                .scale(scale)
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF280E4E)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.airemote_logo),
                    contentDescription = "airemote",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(86.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "airemote",
                style = TextStyle(
                    fontFamily = Elgina,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    color = Color.White
                )
            )
        }
    }
}
