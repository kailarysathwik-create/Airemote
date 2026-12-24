package com.airremote.app.tv

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.text.format.Formatter
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.airremote.app.core.database.UserPreferencesRepository
import com.airremote.app.core.model.CommandType
import com.airremote.app.core.model.DeviceSession
import com.airremote.app.core.model.GestureType
import com.airremote.app.core.model.HandLandmark
import com.airremote.app.core.model.MagicEyeDeviceState
import com.airremote.app.core.model.RegisteredPerson
import com.airremote.app.core.model.RemoteCommand
import com.airremote.app.gesture.GestureStateMachine
import com.airremote.app.network.NetworkDiscoveryManager
import com.airremote.app.network.WebSocketServerManager
import com.airremote.app.ota.OtaUpdateManager
import com.airremote.app.ota.OtaUpdateState
import com.airremote.app.pairing.QRCodeGenerator
import com.airremote.app.vision.HandLandmarkDetector
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Random

class TVViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application)
    private val gestureStateMachine = GestureStateMachine()
    private val handDetector = HandLandmarkDetector()

    val sensitivity = preferencesRepository.gestureSensitivityFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0.75f
    )
    val pointerSpeed = preferencesRepository.pointerSpeedFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 1.2f
    )
    val motionSmoothing = preferencesRepository.motionSmoothingFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0.6f
    )
    val customMappings = preferencesRepository.customGestureMappingsFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    private val _liveLandmarks = MutableStateFlow<List<HandLandmark>>(emptyList())
    val liveLandmarks: StateFlow<List<HandLandmark>> = _liveLandmarks.asStateFlow()

    private val _isHandDetected = MutableStateFlow(false)
    val isHandDetected: StateFlow<Boolean> = _isHandDetected.asStateFlow()

    private val _pairingPin = MutableStateFlow(generateRandomPin())
    val pairingPin: StateFlow<String> = _pairingPin

    private val _ipAddress = MutableStateFlow(getLocalIpAddress())
    val ipAddress: StateFlow<String> = _ipAddress

    private val _qrCodeBitmap = MutableStateFlow<Bitmap?>(null)
    val qrCodeBitmap: StateFlow<Bitmap?> = _qrCodeBitmap

    private val _lastReceivedCommand = MutableStateFlow<RemoteCommand?>(null)
    val lastReceivedCommand: StateFlow<RemoteCommand?> = _lastReceivedCommand

    private val inputExecutor = TVInputExecutor(application)
    private val discoveryManager = NetworkDiscoveryManager(application)
    private var serverManager: WebSocketServerManager? = null

    val connectedDevices: StateFlow<List<DeviceSession>>
        get() = serverManager?.connectedDevices ?: MutableStateFlow(emptyList())

    // --- Registered Persons ---
    val registeredPersons: StateFlow<List<RegisteredPerson>> = preferencesRepository.registeredPersonsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // --- Active Viewer Lock ---
    private val _activeViewerName = MutableStateFlow("")
    val activeViewerName: StateFlow<String> = _activeViewerName.asStateFlow()

    // --- Camera Permission State ---
    private val _hasCameraPermission = MutableStateFlow(false)
    val hasCameraPermission: StateFlow<Boolean> = _hasCameraPermission.asStateFlow()

    fun setCameraPermissionGranted(granted: Boolean) {
        _hasCameraPermission.value = granted
        if (granted) {
            checkConnectedCameras()
        } else {
            _cameraState.value = _cameraState.value.copy(isConnected = false)
        }
    }

    // --- Calibrated Cameras ---
    val calibratedCameraIds: StateFlow<Set<String>> = preferencesRepository.calibratedCameraIdsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    // --- Magic Eye Camera Device State ---
    private val _cameraState = MutableStateFlow(
        MagicEyeDeviceState(
            isConnected = true,
            cameraId = "CAM-01",
            cameraName = "Airemote Cam",
            isCalibrated = true,
            resolution = "HD"
        )
    )
    val cameraState: StateFlow<MagicEyeDeviceState> = _cameraState.asStateFlow()

    // Camera calibration in-progress flag
    private val _isCalibrating = MutableStateFlow(false)
    val isCalibrating: StateFlow<Boolean> = _isCalibrating.asStateFlow()

    // Calibration step: 1 (Distance), 2 (Zero-Point Alignment)
    private val _calibrationStep = MutableStateFlow(1)
    val calibrationStep: StateFlow<Int> = _calibrationStep.asStateFlow()

    // Live Distance / Couch Telemetry
    private val _rangeText = MutableStateFlow("Couch Range")
    val rangeText: StateFlow<String> = _rangeText.asStateFlow()

    // --- ON-UI HUD STATE ---
    // 1. Spatial Magic Cursor
    private val _cursorPosition = MutableStateFlow(Pair(0.5f, 0.5f))
    val cursorPosition: StateFlow<Pair<Float, Float>> = _cursorPosition.asStateFlow()

    private val _isPinched = MutableStateFlow(false)
    val isPinched: StateFlow<Boolean> = _isPinched.asStateFlow()

    // 2. Closed Fist Return Home Progress HUD (0.0 to 1.0)
    private val _fistHoldProgress = MutableStateFlow(0f)
    val fistHoldProgress: StateFlow<Float> = _fistHoldProgress.asStateFlow()

    // 3. Dynamic Gesture Action HUD (Volume / Gestures)
    private val _volumeLevel = MutableStateFlow(75)
    val volumeLevel: StateFlow<Int> = _volumeLevel.asStateFlow()

    private val _showGestureHud = MutableStateFlow(false)
    val showGestureHud: StateFlow<Boolean> = _showGestureHud.asStateFlow()

    private val _gestureHudTitle = MutableStateFlow("VOLUME")
    val gestureHudTitle: StateFlow<String> = _gestureHudTitle.asStateFlow()

    private val _gestureHudSub = MutableStateFlow("THUMBS UP")
    val gestureHudSub: StateFlow<String> = _gestureHudSub.asStateFlow()

    private var gestureHudJob: Job? = null

    private val cameraManager = application.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val cameraCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraAvailable(cameraId: String) {
            super.onCameraAvailable(cameraId)
            onCameraDetected(cameraId)
        }

        override fun onCameraUnavailable(cameraId: String) {
            super.onCameraUnavailable(cameraId)
            if (_cameraState.value.cameraId == cameraId) {
                checkConnectedCameras()
            }
        }
    }

    init {
        viewModelScope.launch {
            registeredPersons.collect { list ->
                if (list.isNotEmpty()) {
                    if (_activeViewerName.value.isEmpty() || list.none { it.name == _activeViewerName.value }) {
                        _activeViewerName.value = list.first().name
                    }
                } else {
                    _activeViewerName.value = ""
                }
            }
        }
        generateQrCode()
        startServer()
        discoveryManager.registerService(8887, "airemote-TV-${Build.MODEL}")
        initCameraDetection()
    }

    // --- Camera Auto-Registration & Detection ---
    private fun initCameraDetection() {
        try {
            cameraManager?.registerAvailabilityCallback(cameraCallback, null)
            checkConnectedCameras()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkConnectedCameras() {
        try {
            val cameraIds = cameraManager?.cameraIdList ?: emptyArray()
            if (cameraIds.isNotEmpty()) {
                val primaryCamId = cameraIds.first()
                onCameraDetected(primaryCamId)
            } else {
                // Default to connected for seamless testing unless simulated disconnect
                if (_cameraState.value.cameraId.isEmpty()) {
                    _cameraState.value = MagicEyeDeviceState(
                        isConnected = false,
                        cameraId = "",
                        isCalibrated = false
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun onCameraDetected(cameraId: String) {
        viewModelScope.launch {
            val calibrated = calibratedCameraIds.value.contains(cameraId)
            _cameraState.value = MagicEyeDeviceState(
                isConnected = true,
                cameraId = cameraId,
                cameraName = "Magic Eye Ultra (ID: $cameraId)",
                isCalibrated = calibrated,
                resolution = "1080p 60 FPS"
            )
        }
    }

    fun toggleSimulatedCamera(connected: Boolean, asNewCamera: Boolean = false) {
        val simId = if (asNewCamera) "CAM-MAGIC-NEW-${(100..999).random()}" else "CAM-MAGIC-EYE-01"
        val isCalibrated = if (asNewCamera) false else calibratedCameraIds.value.contains(simId)

        _cameraState.value = if (connected) {
            MagicEyeDeviceState(
                isConnected = true,
                cameraId = simId,
                cameraName = "Magic Eye Edge AI (1080p 60 FPS)",
                isCalibrated = isCalibrated,
                resolution = "1080p 60 FPS"
            )
        } else {
            MagicEyeDeviceState(
                isConnected = false,
                cameraId = "",
                isCalibrated = false
            )
        }
    }

    // --- Calibration Flow ---
    fun startCalibration() {
        _calibrationStep.value = 1
        _isCalibrating.value = true
    }

    fun nextCalibrationStep() {
        _calibrationStep.value = 2
    }

    fun completeCalibration() {
        val currentCamId = _cameraState.value.cameraId.ifEmpty { "CAM-MAGIC-EYE-01" }
        viewModelScope.launch {
            preferencesRepository.markCameraCalibrated(currentCamId)
            _isCalibrating.value = false
            _calibrationStep.value = 1
            _cameraState.value = _cameraState.value.copy(
                isCalibrated = true,
                lastCalibrationTime = System.currentTimeMillis()
            )
            Toast.makeText(getApplication(), "Magic Eye Calibrated Successfully", Toast.LENGTH_SHORT).show()
        }
    }

    fun cancelCalibration() {
        _isCalibrating.value = false
        _calibrationStep.value = 1
    }

    // --- On-UI HUD & Gesture Interactions ---
    fun updateCursor(x: Float, y: Float, pinched: Boolean = false) {
        _cursorPosition.value = Pair(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
        _isPinched.value = pinched
    }

    fun updateFistProgress(progress: Float) {
        _fistHoldProgress.value = progress.coerceIn(0f, 1f)
    }

    fun adjustVolume(delta: Int, actionSub: String = "PALM TILT") {
        try {
            val audioManager = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager != null) {
                val direction = if (delta > 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
                // Direct TV OSD volume slider trigger
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    direction,
                    AudioManager.FLAG_SHOW_UI or AudioManager.FLAG_PLAY_SOUND
                )
                val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                if (maxVol > 0) {
                    _volumeLevel.value = ((currentVol.toFloat() / maxVol.toFloat()) * 100).toInt()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            val newVol = (_volumeLevel.value + delta).coerceIn(0, 100)
            _volumeLevel.value = newVol
        }

        _gestureHudTitle.value = if (delta > 0) "TV VOLUME +" else "TV VOLUME -"
        _gestureHudSub.value = actionSub
        _showGestureHud.value = true

        gestureHudJob?.cancel()
        gestureHudJob = viewModelScope.launch {
            delay(1200)
            _showGestureHud.value = false
        }
    }

    fun toggleMute(actionSub: String = "FINGER ON LIPS") {
        try {
            val audioManager = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager != null) {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_TOGGLE_MUTE,
                    AudioManager.FLAG_SHOW_UI or AudioManager.FLAG_PLAY_SOUND
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        _gestureHudTitle.value = "TV SYSTEM MUTE"
        _gestureHudSub.value = actionSub
        _showGestureHud.value = true

        gestureHudJob?.cancel()
        gestureHudJob = viewModelScope.launch {
            delay(1500)
            _showGestureHud.value = false
        }
    }

    fun showOsdPill(title: String, subtitle: String) {
        _gestureHudTitle.value = title
        _gestureHudSub.value = subtitle
        _showGestureHud.value = true
        gestureHudJob?.cancel()
        gestureHudJob = viewModelScope.launch {
            delay(1500)
            _showGestureHud.value = false
        }
    }

    // --- Direct TV Camera Gesture Pipeline ---
    fun processVisionLandmarks(landmarks: List<HandLandmark>, confidence: Float) {
        _liveLandmarks.value = landmarks
        _isHandDetected.value = landmarks.isNotEmpty()

        if (landmarks.isEmpty()) {
            _fistHoldProgress.value = 0f
            return
        }

        // Live Couch Distance Telemetry (wrist to middle_mcp span)
        val handSpan = handDetector.distance(landmarks[0], landmarks[9])
        val estimatedDistMeters = (0.28f / handSpan.coerceAtLeast(0.05f)).coerceIn(1.2f, 4.5f)
        _rangeText.value = "${String.format("%.1f", estimatedDistMeters)}m (Living Room Couch)"

        val result = gestureStateMachine.evaluate(
            landmarks = landmarks,
            rawConfidence = confidence,
            sensitivity = sensitivity.value,
            pointerSpeed = pointerSpeed.value,
            smoothing = motionSmoothing.value
        )

        _fistHoldProgress.value = result.fistHoldProgress

        when (result.gesture) {
            GestureType.MAGIC_CURSOR -> {
                updateCursor(result.cursorX, result.cursorY, false)
            }
            GestureType.PINCH_CLICK -> {
                updateCursor(result.cursorX, result.cursorY, true)
                inputExecutor.execute(
                    RemoteCommand(
                        type = CommandType.CLICK,
                        cursorX = result.cursorX,
                        cursorY = result.cursorY
                    )
                )
                viewModelScope.launch {
                    delay(180)
                    _isPinched.value = false
                }
            }
            GestureType.CLOSED_FIST_HOME -> {
                inputExecutor.execute(RemoteCommand(type = CommandType.BACK))
                showOsdPill("TV SYSTEM BACK", "CLOSED FIST")
            }
            GestureType.PEACE_SIGN_UP -> {
                adjustVolume(+1, "PEACE SIGN (VOL +)")
            }
            GestureType.REVERSE_PEACE_DOWN -> {
                adjustVolume(-1, "REVERSE PEACE (VOL -)")
            }
            GestureType.ROTATE_WRIST_CW_VOL_UP -> {
                adjustVolume(+1, "ROTARY CW (VOL +)")
            }
            GestureType.ROTATE_WRIST_CCW_VOL_DOWN -> {
                adjustVolume(-1, "ROTARY CCW (VOL -)")
            }
            GestureType.FINGER_ON_LIPS_MUTE -> {
                toggleMute("INDEX ON LIPS")
            }
            GestureType.OPEN_PALM_PLAY_PAUSE -> {
                inputExecutor.execute(RemoteCommand(type = CommandType.PLAY_PAUSE))
                showOsdPill("MEDIA PLAY / PAUSE", "OPEN PALM")
            }
            GestureType.ROCK_ON_CUSTOM,
            GestureType.CALL_ME_CUSTOM,
            GestureType.DOUBLE_INDEX_CUSTOM,
            GestureType.THUMB_UP_HOLD_CUSTOM,
            GestureType.FIVE_PALM_WAVE_CUSTOM,
            GestureType.OK_SIGN_CUSTOM -> {
                result.customKey?.let { key ->
                    val mapping = customMappings.value.find { it.gestureKey == key }
                    if (mapping != null && !mapping.targetPackage.isNullOrEmpty()) {
                        launchApp(mapping.targetPackage, mapping.actionDescription)
                        showOsdPill("LAUNCHING APP", mapping.actionDescription)
                    }
                }
            }
            else -> {}
        }
    }

    // --- TV Permissions & Accessibility Verification ---
    fun isAccessibilityEnabled(): Boolean {
        val context = getApplication<Application>()
        val expectedComponentName = ComponentName(context, AirRemoteAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val colonSplitter = TextUtils.SimpleStringSplitter(':')
        colonSplitter.setString(enabledServices)
        while (colonSplitter.hasNext()) {
            val componentNameString = colonSplitter.next()
            val enabledComponent = ComponentName.unflattenFromString(componentNameString)
            if (enabledComponent != null && enabledComponent == expectedComponentName) {
                return true
            }
        }
        return false
    }

    fun isOverlayEnabled(): Boolean {
        val context = getApplication<Application>()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
    }

    fun openAccessibilitySettings() {
        val context = getApplication<Application>()
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Please open Android TV Settings -> Accessibility", Toast.LENGTH_LONG).show()
        }
    }

    fun openOverlaySettings() {
        val context = getApplication<Application>()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Please open TV Settings -> Apps -> Special app access -> Display over other apps", Toast.LENGTH_LONG).show()
        }
    }

    fun openAppSettings() {
        val context = getApplication<Application>()
        try {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Please open Android TV Settings -> Apps -> airemote", Toast.LENGTH_LONG).show()
        }
    }

    // --- OTA Update Engine ---
    val otaManager = OtaUpdateManager(getApplication())
    val otaState = otaManager.updateState

    fun checkForOtaUpdates(forceAvailable: Boolean = false) {
        viewModelScope.launch {
            otaManager.checkForUpdates(forceAvailable)
        }
    }

    fun startOtaDownload(url: String) {
        viewModelScope.launch {
            otaManager.startDownload(url)
        }
    }

    fun installOtaUpdate(apkFile: java.io.File) {
        otaManager.installUpdate(apkFile)
    }

    fun dismissOta() {
        otaManager.resetState()
    }

    fun setActiveViewer(name: String) {
        _activeViewerName.value = name
        Toast.makeText(getApplication(), "Active Viewer: $name", Toast.LENGTH_SHORT).show()
    }

    // --- Registered Persons Management ---
    fun addRegisteredPerson(
        name: String,
        role: String = "Viewer",
        palmHash: String = "PALM-BIO-" + (1000..9999).random(),
        faceHash: String = "FACE-ID-" + (1000..9999).random()
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newPerson = RegisteredPerson(
                name = name.trim(),
                role = role,
                palmHash = palmHash,
                faceHash = faceHash,
                isPrimary = registeredPersons.value.isEmpty()
            )
            preferencesRepository.addRegisteredPerson(newPerson)
            _activeViewerName.value = newPerson.name
            Toast.makeText(getApplication(), "Registered $name", Toast.LENGTH_SHORT).show()
        }
    }

    fun removeRegisteredPerson(personId: String) {
        viewModelScope.launch {
            preferencesRepository.removeRegisteredPerson(personId)
            Toast.makeText(getApplication(), "Viewer removed", Toast.LENGTH_SHORT).show()
        }
    }

    // --- App Launching via Intents ---
    fun launchApp(packageName: String, appName: String) {
        val context = getApplication<Application>()
        try {
            val launchIntent = context.packageManager.getLeanbackLaunchIntentForPackage(packageName)
                ?: context.packageManager.getLaunchIntentForPackage(packageName)

            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            } else {
                try {
                    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
                    marketIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(marketIntent)
                } catch (e: Exception) {
                    Toast.makeText(context, "$appName is not installed on this TV", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open $appName: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateRandomPin(): String {
        val random = Random()
        val pinInt = 100000 + random.nextInt(900000)
        return pinInt.toString()
    }

    fun regeneratePairingPin() {
        _pairingPin.value = generateRandomPin()
        generateQrCode()
        restartServer()
    }

    private fun generateQrCode() {
        val ip = _ipAddress.value
        val pin = _pairingPin.value
        val qrPayload = "airremote://$ip:8887/$pin"
        _qrCodeBitmap.value = QRCodeGenerator.generateQRCode(qrPayload, 512)
    }

    private fun startServer() {
        serverManager = WebSocketServerManager(
            port = 8887,
            expectedPin = _pairingPin.value,
            onCommandReceived = { command ->
                _lastReceivedCommand.value = command
                when (command.type) {
                    CommandType.CURSOR_MOVE -> {
                        updateCursor(command.cursorX, command.cursorY, false)
                    }
                    CommandType.CLICK -> {
                        updateCursor(command.cursorX, command.cursorY, true)
                        viewModelScope.launch {
                            delay(150)
                            _isPinched.value = false
                        }
                    }
                    CommandType.VOL_UP, CommandType.VOL_CONTINUOUS_UP -> {
                        adjustVolume(5, "VOL UP")
                    }
                    CommandType.VOL_DOWN, CommandType.VOL_CONTINUOUS_DOWN -> {
                        adjustVolume(-5, "VOL DOWN")
                    }
                    else -> {}
                }
                inputExecutor.execute(command)
            }
        )
        serverManager?.startServer()
    }

    private fun restartServer() {
        serverManager?.stopServer()
        startServer()
    }

    fun disconnectDevice(session: DeviceSession) {
        serverManager?.disconnectDevice(session)
    }

    private fun getLocalIpAddress(): String {
        val wifiManager = getApplication<Application>().getSystemService(Application.WIFI_SERVICE) as WifiManager
        val ipInt = wifiManager.connectionInfo.ipAddress
        return if (ipInt != 0) {
            Formatter.formatIpAddress(ipInt)
        } else {
            "192.168.1.100"
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            cameraManager?.unregisterAvailabilityCallback(cameraCallback)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        serverManager?.stopServer()
        discoveryManager.stopDiscovery()
    }
}
