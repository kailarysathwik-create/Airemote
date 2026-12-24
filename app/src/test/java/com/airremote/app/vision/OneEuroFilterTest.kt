package com.airremote.app.vision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OneEuroFilterTest {
    @Test
    fun smoothsChangesAndConverges() {
        val filter = OneEuroFilter()
        assertEquals(0f, filter.filter(0f, 0), 0f)
        val firstStep = filter.filter(1f, 16)
        assertTrue(firstStep > 0f && firstStep < 1f)
        var value = firstStep
        for (frame in 2..200) value = filter.filter(1f, frame * 16L)
        assertEquals(1f, value, 0.001f)
    }

    @Test
    fun resetStartsWithTheNextSample() {
        val filter = OneEuroFilter()
        filter.filter(0f, 10)
        filter.reset()
        assertEquals(0.8f, filter.filter(0.8f, 20), 0f)
    }
}
