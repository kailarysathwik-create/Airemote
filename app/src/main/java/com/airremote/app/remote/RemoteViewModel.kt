package com.airremote.app.remote

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.airremote.app.core.database.UserPreferencesRepository
import com.airremote.app.core.model.*
import com.airremote.app.gesture.GestureStateMachine
import com.airremote.app.network.WebSocketClientManager
import com.airremote.app.vision.MediaPipeHandsAnalyzer
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RemoteViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application)
    val webSocketClient = WebSocketClientManager()
    val gestureStateMachine = GestureStateMachine()

    private val _landmarks = MutableStateFlow<List<HandLandmark>>(emptyList())
    val landmarks: StateFlow<List<HandLandmark>> = _landmarks

    private val _currentGesture = MutableStateFlow(GestureType.NONE)
    val currentGesture: StateFlow<GestureType> = _currentGesture

    private val _confidence = MutableStateFlow(0f)
    val confidence: StateFlow<Float> = _confidence

    private val _fps = MutableStateFlow(30)
    val fps: StateFlow<Int> = _fps

    private val _latencyMs = MutableStateFlow(0L)
    val latencyMs: StateFlow<Long> = _latencyMs

    private val _isAirModeActive = MutableStateFlow(true)
    val isAirModeActive: StateFlow<Boolean> = _isAirModeActive

    private val _isBatterySaverActive = MutableStateFlow(false)
    val isBatterySaverActive: StateFlow<Boolean> = _isBatterySaverActive

    private val _cursorPosition = MutableStateFlow(Pair(0.5f, 0.5f))
    val cursorPosition: StateFlow<Pair<Float, Float>> = _cursorPosition

    val connectionState = webSocketClient.connectionState

    private var frameCount = 0
    private var lastFpsTimestamp = System.currentTimeMillis()

    val pointerSpeed = preferencesRepository.pointerSpeedFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 1.2f
    )

    val sensitivity = preferencesRepository.gestureSensitivityFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0.75f
    )

    val motionSmoothing = preferencesRepository.motionSmoothingFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0.6f
    )

    init {
        // Observe last paired IP and auto connect
        viewModelScope.launch {
            preferencesRepository.lastPairedIpFlow.collect { ip ->
                if (!ip.isNullOrBlank() && connectionState.value == WebSocketClientManager.ConnectionState.DISCONNECTED) {
                    // Pre-fill connection address
                }
            }
        }
    }

    fun createCameraAnalyzer(): MediaPipeHandsAnalyzer {
        return MediaPipeHandsAnalyzer(getApplication()) { rawLandmarks, rawConfidence, latency ->
            if (_isBatterySaverActive.value) return@MediaPipeHandsAnalyzer

            _landmarks.value = rawLandmarks
            _confidence.value = rawConfidence
            _latencyMs.value = latency

            calculateFps()

            val result = gestureStateMachine.evaluate(
                landmarks = rawLandmarks,
                rawConfidence = rawConfidence,
                sensitivity = sensitivity.value,
                pointerSpeed = pointerSpeed.value,
                smoothing = motionSmoothing.value
            )

            _isAirModeActive.value = true
            _currentGesture.value = result.gesture
            _cursorPosition.value = Pair(result.cursorX, result.cursorY)

            if (result.gesture != GestureType.NONE) {
                dispatchGestureCommand(result)
            }
        }
    }

    private fun calculateFps() {
        frameCount++
        val now = System.currentTimeMillis()
        if (now - lastFpsTimestamp >= 1000L) {
            _fps.value = frameCount
            frameCount = 0
            lastFpsTimestamp = now
        }
    }

    private fun dispatchGestureCommand(result: GestureStateMachine.GestureResult) {
        val command = when (result.gesture) {
            GestureType.MAGIC_CURSOR -> RemoteCommand(type = CommandType.CURSOR_MOVE, cursorX = result.cursorX, cursorY = result.cursorY)
            GestureType.PINCH_CLICK -> RemoteCommand(type = CommandType.CLICK, cursorX = result.cursorX, cursorY = result.cursorY)
            GestureType.HOLD_PINCH_DRAG -> RemoteCommand(type = CommandType.LONG_PRESS, cursorX = result.cursorX, cursorY = result.cursorY)
            GestureType.SWIPE_LEFT_BACK -> RemoteCommand(type = CommandType.BACK)
            GestureType.SWIPE_RIGHT_RECENT -> RemoteCommand(type = CommandType.RECENT_APPS)
            GestureType.CLOSED_FIST_HOME -> RemoteCommand(type = CommandType.HOME)
            GestureType.OPEN_PALM_PLAY_PAUSE -> RemoteCommand(type = CommandType.PLAY_PAUSE)
            GestureType.THUMB_UP_VOL_UP -> RemoteCommand(type = CommandType.VOL_UP)
            GestureType.THUMB_DOWN_VOL_DOWN -> RemoteCommand(type = CommandType.VOL_DOWN)
            GestureType.ROTATE_WRIST_CW_VOL_UP -> RemoteCommand(type = CommandType.VOL_CONTINUOUS_UP)
            GestureType.ROTATE_WRIST_CCW_VOL_DOWN -> RemoteCommand(type = CommandType.VOL_CONTINUOUS_DOWN)
            GestureType.TOGGLE_AIR_MODE -> RemoteCommand(type = CommandType.AIR_MODE_TOGGLE)
            else -> return
        }

        webSocketClient.sendCommand(command)
    }

    fun sendManualCommand(type: CommandType) {
        webSocketClient.sendCommand(RemoteCommand(type = type))
    }

    fun connectToTv(ip: String, pin: String) {
        viewModelScope.launch {
            preferencesRepository.saveLastPairedIp(ip)
            webSocketClient.connect(ip, pin)
        }
    }

    fun toggleAirMode() {
        _isAirModeActive.value = !_isAirModeActive.value
    }

    fun toggleBatterySaver() {
        viewModelScope.launch {
            val nextState = !_isBatterySaverActive.value
            _isBatterySaverActive.value = nextState
            preferencesRepository.setBatterySaver(nextState)
        }
    }

    override fun onCleared() {
        super.onCleared()
        webSocketClient.disconnect()
    }
}
