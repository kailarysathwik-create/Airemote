package com.airremote.app.gesture

import com.airremote.app.core.model.HandLandmark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinchDetectorTest {
    private val detector = PinchDetector()

    @Test
    fun nearbyTipsCountAsPinch() {
        val index = HandLandmark(8, 0.5f, 0.5f)
        assertTrue(detector.isPinching(index, HandLandmark(4, 0.52f, 0.51f)))
        assertFalse(detector.isPinching(index, HandLandmark(4, 0.7f, 0.5f)))
    }

    @Test
    fun releaseResetsPinchState() {
        assertEquals(PinchDetector.PinchState.START, detector.updatePinchState(true))
        assertEquals(PinchDetector.PinchState.IDLE, detector.updatePinchState(false))
        assertEquals(PinchDetector.PinchState.START, detector.updatePinchState(true))
    }
}
