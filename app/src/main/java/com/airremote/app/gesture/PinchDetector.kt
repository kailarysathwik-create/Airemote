package com.airremote.app.gesture

import com.airremote.app.core.model.HandLandmark
import kotlin.math.pow
import kotlin.math.sqrt

class PinchDetector {

    private var pinchStartTime = 0L

    fun isPinching(indexTip: HandLandmark, thumbTip: HandLandmark, threshold: Float = 0.06f): Boolean {
        val dist = sqrt((indexTip.x - thumbTip.x).pow(2) + (indexTip.y - thumbTip.y).pow(2))
        return dist < threshold
    }

    fun updatePinchState(isPinchingNow: Boolean): PinchState {
        val now = System.currentTimeMillis()
        if (isPinchingNow) {
            if (pinchStartTime == 0L) {
                pinchStartTime = now
                return PinchState.START
            } else if (now - pinchStartTime > 400L) {
                return PinchState.HOLDING
            } else {
                return PinchState.PINCHING
            }
        } else {
            val wasHolding = now - pinchStartTime > 400L && pinchStartTime != 0L
            pinchStartTime = 0L
            return if (wasHolding) PinchState.RELEASED_HOLD else PinchState.IDLE
        }
    }

    enum class PinchState {
        IDLE, START, PINCHING, HOLDING, RELEASED_HOLD
    }
}
