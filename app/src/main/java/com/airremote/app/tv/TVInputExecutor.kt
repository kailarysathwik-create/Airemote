package com.airremote.app.tv

import android.content.Context
import com.airremote.app.core.model.RemoteCommand

class TVInputExecutor(private val context: Context) {

    fun execute(command: RemoteCommand) {
        val accessibilityService = AirRemoteAccessibilityService.instance
        if (accessibilityService != null) {
            accessibilityService.executeRemoteCommand(command)
        } else {
            // Fallback key event handler if service not enabled
        }
    }
}
