package com.airremote.app.gesture

import com.airremote.app.core.model.HandLandmark
import com.airremote.app.vision.OneEuroFilter
import kotlin.math.pow

class MagicCursorEngine {

    private val filterX = OneEuroFilter(minCutoff = 1.2f, beta = 0.02f)
    private val filterY = OneEuroFilter(minCutoff = 1.2f, beta = 0.02f)

    private var lastX: Float = 0.5f
    private var lastY: Float = 0.5f

    fun calculateCursorPosition(
        indexTip: HandLandmark,
        pointerSpeed: Float = 1.2f,
        smoothing: Float = 0.6f
    ): Pair<Float, Float> {
        // Clamp index tip coordinate space to comfortable box (e.g. 0.15 to 0.85)
        val rawX = ((indexTip.x - 0.15f) / 0.70f).coerceIn(0f, 1f)
        val rawY = ((indexTip.y - 0.15f) / 0.70f).coerceIn(0f, 1f)

        // Apply 1Euro Filter
        val now = System.currentTimeMillis()
        val filteredX = filterX.filter(rawX, now)
        val filteredY = filterY.filter(rawY, now)

        // Apply Non-linear Acceleration Curve (quadratic speed up for fast gestures)
        val accelX = applyAcceleration(filteredX, pointerSpeed)
        val accelY = applyAcceleration(filteredY, pointerSpeed)

        // Exponential Moving Average
        val finalX = lastX * smoothing + accelX * (1f - smoothing)
        val finalY = lastY * smoothing + accelY * (1f - smoothing)

        lastX = finalX.coerceIn(0f, 1f)
        lastY = finalY.coerceIn(0f, 1f)

        return Pair(lastX, lastY)
    }

    private fun applyAcceleration(value: Float, speedMultiplier: Float): Float {
        val centered = value - 0.5f
        val sign = if (centered < 0) -1f else 1f
        val magnitude = kotlin.math.abs(centered) * 2f
        val accelerated = magnitude.pow(1.15f) * speedMultiplier
        return (0.5f + sign * (accelerated / 2f)).coerceIn(0f, 1f)
    }
}
