package com.airremote.app.tv

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.media.AudioManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.airremote.app.core.model.CommandType
import com.airremote.app.core.model.RemoteCommand

class AirRemoteAccessibilityService : AccessibilityService() {

    companion object {
        var instance: AirRemoteAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun executeRemoteCommand(command: RemoteCommand) {
        when (command.type) {
            CommandType.HOME -> performGlobalAction(GLOBAL_ACTION_HOME)
            CommandType.BACK -> performGlobalAction(GLOBAL_ACTION_BACK)
            CommandType.RECENT_APPS -> performGlobalAction(GLOBAL_ACTION_RECENTS)
            CommandType.VOL_UP -> adjustSystemVolume(AudioManager.ADJUST_RAISE)
            CommandType.VOL_DOWN -> adjustSystemVolume(AudioManager.ADJUST_LOWER)
            CommandType.MUTE -> adjustSystemVolume(AudioManager.ADJUST_TOGGLE_MUTE)
            CommandType.PLAY_PAUSE -> sendKeyEvent(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            CommandType.NEXT_TRACK -> sendKeyEvent(KeyEvent.KEYCODE_MEDIA_NEXT)
            CommandType.PREV_TRACK -> sendKeyEvent(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            CommandType.CLICK -> performClickGesture(command.cursorX, command.cursorY)
            CommandType.LONG_PRESS -> performLongPressGesture(command.cursorX, command.cursorY)
            else -> {}
        }
    }

    private fun adjustSystemVolume(direction: Int) {
        try {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                direction,
                AudioManager.FLAG_SHOW_UI or AudioManager.FLAG_PLAY_SOUND
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun sendKeyEvent(keyCode: Int) {
        try {
            val downEvent = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            val upEvent = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            // Perform key event execution
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun performClickGesture(xNormalized: Float, yNormalized: Float) {
        val displayMetrics = resources.displayMetrics
        val x = xNormalized * displayMetrics.widthPixels
        val y = yNormalized * displayMetrics.heightPixels

        val path = Path().apply {
            moveTo(x, y)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
            .build()
        dispatchGesture(gesture, null, null)
    }

    private fun performLongPressGesture(xNormalized: Float, yNormalized: Float) {
        val displayMetrics = resources.displayMetrics
        val x = xNormalized * displayMetrics.widthPixels
        val y = yNormalized * displayMetrics.heightPixels

        val path = Path().apply {
            moveTo(x, y)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 800))
            .build()
        dispatchGesture(gesture, null, null)
    }
}
