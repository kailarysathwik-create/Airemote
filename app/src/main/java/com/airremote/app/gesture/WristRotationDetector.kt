package com.airremote.app.gesture

import com.airremote.app.core.model.HandLandmark
import kotlin.math.atan2

class WristRotationDetector {

    private var initialWristAngle: Float? = null

    fun detectRotation(wrist: HandLandmark, middleMcp: HandLandmark): WristRotationState {
        val dx = middleMcp.x - wrist.x
        val dy = middleMcp.y - wrist.y
        val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

        if (initialWristAngle == null) {
            initialWristAngle = angleDeg
            return WristRotationState.NONE
        }

        val delta = angleDeg - initialWristAngle!!
        return when {
            delta > 25f -> WristRotationState.CLOCKWISE
            delta < -25f -> WristRotationState.COUNTER_CLOCKWISE
            else -> WristRotationState.NONE
        }
    }

    fun reset() {
        initialWristAngle = null
    }

    enum class WristRotationState {
        NONE, CLOCKWISE, COUNTER_CLOCKWISE
    }
}
