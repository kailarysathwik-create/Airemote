package com.airremote.app.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PairingPolicyTest {
    @Test
    fun acceptsOnlyMatchingNonblankPins() {
        assertTrue(PairingPolicy.acceptsPin("123456", "123456"))
        assertFalse(PairingPolicy.acceptsPin("123456", "123457"))
        assertFalse(PairingPolicy.acceptsPin("123456", null))
        assertFalse(PairingPolicy.acceptsPin("", ""))
        assertFalse(PairingPolicy.acceptsPin(" ", " "))
    }

    @Test
    fun commandsRequireAnAuthenticatedConnection() {
        val pairedConnections = mapOf("paired" to Unit)
        assertFalse(PairingPolicy.canSendCommand(pairedConnections, "unknown"))
        assertTrue(PairingPolicy.canSendCommand(pairedConnections, "paired"))
    }
}
