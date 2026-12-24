package com.airremote.app.vision

import kotlin.math.PI
import kotlin.math.abs

/**
 * 1€ Filter (One Euro Filter)
 * Low-latency adaptive low-pass filter for noisy signal smoothing (hand landmark tracking).
 */
class OneEuroFilter(
    private var minCutoff: Float = 1.0f,
    private var beta: Float = 0.007f,
    private var dCutoff: Float = 1.0f
) {
    private var xPrev: Float? = null
    private var dxPrev: Float = 0f
    private var tPrev: Long? = null

    fun filter(x: Float, timestampMs: Long = System.currentTimeMillis()): Float {
        if (xPrev == null || tPrev == null) {
            xPrev = x
            dxPrev = 0f
            tPrev = timestampMs
            return x
        }

        val dt = ((timestampMs - tPrev!!) / 1000.0f).coerceAtLeast(0.001f)
        tPrev = timestampMs

        val dx = (x - xPrev!!) / dt
        val edx = alpha(dt, dCutoff) * dx + (1.0f - alpha(dt, dCutoff)) * dxPrev
        dxPrev = edx

        val cutoff = minCutoff + beta * abs(edx)
        val result = alpha(dt, cutoff) * x + (1.0f - alpha(dt, cutoff)) * xPrev!!
        xPrev = result
        return result
    }

    private fun alpha(dt: Float, cutoff: Float): Float {
        val tau = 1.0f / (2.0f * PI.toFloat() * cutoff)
        return 1.0f / (1.0f + tau / dt)
    }

    fun reset() {
        xPrev = null
        dxPrev = 0f
        tPrev = null
    }
}
