package com.airremote.app.pairing

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airremote.app.core.designsystem.*
import com.airremote.app.remote.RemoteViewModel

@Composable
fun PairingScreen(
    viewModel: RemoteViewModel,
    onNavigateBack: () -> Unit
) {
    var ipInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }

    val connectionState by viewModel.connectionState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .brushedMetallicBackground()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeuomorphicButton(
                    onClick = onNavigateBack,
                    icon = Icons.Default.ArrowBack
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "PAIR WITH ANDROID TV",
                    style = AirRemoteTypography.headlineLarge.copy(color = AirRemoteColors.PrimaryGold)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            SkeuomorphicCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = "ENTER TV PAIRING DETAILS",
                        style = AirRemoteTypography.labelLarge.copy(fontSize = 12.sp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = ipInput,
                        onValueChange = { ipInput = it },
                        label = { Text("TV IP Address (e.g. 192.168.1.100)", color = AirRemoteColors.TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AirRemoteColors.PrimaryGold,
                            unfocusedBorderColor = AirRemoteColors.GoldBorder,
                            focusedTextColor = AirRemoteColors.TextPrimary,
                            unfocusedTextColor = AirRemoteColors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text("6-Digit Pairing PIN", color = AirRemoteColors.TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AirRemoteColors.PrimaryGold,
                            unfocusedBorderColor = AirRemoteColors.GoldBorder,
                            focusedTextColor = AirRemoteColors.TextPrimary,
                            unfocusedTextColor = AirRemoteColors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    SkeuomorphicButton(
                        onClick = {
                            if (ipInput.isNotBlank() && pinInput.isNotBlank()) {
                                viewModel.connectToTv(ipInput.trim(), pinInput.trim())
                            }
                        },
                        text = "Connect to TV",
                        isGoldIlluminated = true,
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Connection Status: ${connectionState.name}",
                style = AirRemoteTypography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = AirRemoteColors.AccentGold
                )
            )
        }
    }
}
