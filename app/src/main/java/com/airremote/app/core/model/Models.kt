package com.airremote.app.core.model

enum class AppMode {
    UNSET,
    TV,
    REMOTE
}

data class HandLandmark(
    val id: Int,
    val x: Float, // 0.0 to 1.0 (normalized)
    val y: Float, // 0.0 to 1.0 (normalized)
    val z: Float = 0f,
    val visibility: Float = 1.0f
)

enum class GestureType(
    val displayName: String,
    val description: String,
    val iconName: String
) {
    MAGIC_CURSOR("Magic Cursor", "Index finger controls TV cursor", "touch_app"),
    PINCH_CLICK("Pinch OK", "Index + Thumb pinch to click", "pinch"),
    HOLD_PINCH_DRAG("Hold Pinch", "Continuous pinch to drag/long press", "pan_tool"),
    SWIPE_LEFT_BACK("Swipe Left", "Swipe left for Back action", "arrow_back"),
    SWIPE_RIGHT_RECENT("Swipe Right", "Swipe right for Recent Apps", "apps"),
    CLOSED_FIST_HOME("Closed Fist", "Close fist to return Home", "roofing"),
    OPEN_PALM_PLAY_PAUSE("Open Palm", "Open palm to Play/Pause media", "play_arrow"),
    THUMB_UP_VOL_UP("Thumb Up", "Single step Volume Up", "thumb_up"),
    THUMB_DOWN_VOL_DOWN("Thumb Down", "Single step Volume Down", "thumb_down"),
    ROTATE_WRIST_CW_VOL_UP("Rotate CW", "Continuous Volume Up", "rotate_right"),
    ROTATE_WRIST_CCW_VOL_DOWN("Rotate CCW", "Continuous Volume Down", "rotate_left"),
    PEACE_SIGN_UP("Peace Sign", "Direct TV Hardware Volume Up", "volume_up"),
    REVERSE_PEACE_DOWN("Reverse Peace", "Direct TV Hardware Volume Down", "volume_down"),
    FINGER_ON_LIPS_MUTE("Finger on Lips", "Instant TV System Mute", "volume_off"),
    ROCK_ON_CUSTOM("Rock On", "Custom TV App Shortcut", "flash_on"),
    CALL_ME_CUSTOM("Call Me", "Custom TV App Shortcut", "call"),
    DOUBLE_INDEX_CUSTOM("Two-Finger Point", "Custom TV App Shortcut", "double_arrow"),
    THUMB_UP_HOLD_CUSTOM("Thumbs Up Hold", "Custom TV App Shortcut", "thumb_up"),
    FIVE_PALM_WAVE_CUSTOM("Five-Finger Wave", "Custom TV App Shortcut", "waves"),
    OK_SIGN_CUSTOM("OK Sign", "Custom TV App Shortcut", "check_circle"),
    TOGGLE_AIR_MODE("Hold Palm 1s", "Toggle Air Gesture Engine On/Off", "power_settings_new"),
    NONE("No Gesture", "Idle state", "do_not_disturb")
}

enum class CommandType {
    CURSOR_MOVE,
    CLICK,
    LONG_PRESS,
    BACK,
    HOME,
    RECENT_APPS,
    VOL_UP,
    VOL_DOWN,
    VOL_CONTINUOUS_UP,
    VOL_CONTINUOUS_DOWN,
    VOL_STOP,
    MUTE,
    PLAY_PAUSE,
    NEXT_TRACK,
    PREV_TRACK,
    SETTINGS,
    VOICE_SEARCH,
    KEYBOARD_INPUT,
    AIR_MODE_TOGGLE
}

data class RemoteCommand(
    val commandId: String = java.util.UUID.randomUUID().toString(),
    val type: CommandType,
    val cursorX: Float = 0f, // 0.0 to 1.0
    val cursorY: Float = 0f, // 0.0 to 1.0
    val textValue: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class DeviceSession(
    val deviceId: String,
    val deviceName: String,
    val ipAddress: String,
    val port: Int = 8887,
    val isConnected: Boolean = false,
    val pairingPin: String = "",
    val sessionToken: String = ""
)

data class PerformanceMetrics(
    val fps: Int = 0,
    val latencyMs: Long = 0L,
    val confidenceScore: Float = 0.0f,
    val batterySaverActive: Boolean = false,
    val airModeActive: Boolean = true,
    val currentGesture: GestureType = GestureType.NONE
)

data class RegisteredPerson(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val role: String = "Primary Viewer", // e.g. "Primary Viewer", "Family Member", "Guest"
    val palmHash: String = "PALM-BIO-" + (1000..9999).random(),
    val faceHash: String = "FACE-ID-" + (1000..9999).random(),
    val isPrimary: Boolean = false,
    val registeredDate: Long = System.currentTimeMillis()
)

data class MagicEyeDeviceState(
    val isConnected: Boolean = false,
    val cameraId: String = "",
    val cameraName: String = "Magic Eye 4K/1080p 60FPS",
    val isCalibrated: Boolean = false,
    val resolution: String = "1080p 60 FPS",
    val lastCalibrationTime: Long = 0L
)

data class GestureMappingItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val gestureKey: String,          // e.g. "MAGIC_CURSOR", "PEACE_SIGN", "ROCK_ON"
    val gestureName: String,         // "Magic Cursor", "Victory / Peace Sign"
    val iconKey: String = "gesture", // Material Icon identifier (no emojis)
    val actionDescription: String,   // "Move cursor", "Open YouTube", "Open Netflix"
    val targetPackage: String? = null, // e.g. "com.google.android.youtube.tv"
    val isLocked: Boolean = false,   // true for core default gestures, false for custom app shortcuts
    val isCustom: Boolean = !isLocked
)
