package com.airremote.app.vision

import com.airremote.app.core.model.HandLandmark
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sqrt

class HandLandmarkDetector {

    private val filterX = List(21) { OneEuroFilter() }
    private val filterY = List(21) { OneEuroFilter() }

    fun processAndSmooth(rawLandmarks: List<HandLandmark>): List<HandLandmark> {
        if (rawLandmarks.size < 21) return rawLandmarks

        val now = System.currentTimeMillis()
        return rawLandmarks.mapIndexed { index, lm ->
            val smoothedX = filterX[index].filter(lm.x, now)
            val smoothedY = filterY[index].filter(lm.y, now)
            HandLandmark(lm.id, smoothedX, smoothedY, lm.z, lm.visibility)
        }
    }

    // Distance between 2 landmarks
    fun distance(lm1: HandLandmark, lm2: HandLandmark): Float {
        return sqrt((lm1.x - lm2.x).pow(2) + (lm1.y - lm2.y).pow(2) + (lm1.z - lm2.z).pow(2))
    }

    // Finger curl status (true if extended)
    fun isFingerExtended(tip: HandLandmark, pip: HandLandmark, mcp: HandLandmark, wrist: HandLandmark): Boolean {
        val distTipWrist = distance(tip, wrist)
        val distMcpWrist = distance(mcp, wrist)
        return distTipWrist > distMcpWrist * 1.15f && tip.y < pip.y
    }

    fun isThumbExtended(thumbTip: HandLandmark, thumbIp: HandLandmark, indexMcp: HandLandmark): Boolean {
        return distance(thumbTip, indexMcp) > distance(thumbIp, indexMcp) * 1.1f
    }

    // Wrist Angle in Degrees (-180 to 180)
    fun calculateWristAngle(wrist: HandLandmark, middleMcp: HandLandmark): Float {
        val dx = middleMcp.x - wrist.x
        val dy = middleMcp.y - wrist.y
        val angleRad = atan2(dy.toDouble(), dx.toDouble())
        return Math.toDegrees(angleRad).toFloat()
    }
}
