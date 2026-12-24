package com.airremote.app.network

import java.security.MessageDigest

/** Checks the pairing PIN before a socket is allowed to send commands. */
internal object PairingPolicy {
    fun acceptsPin(expected: String, supplied: String?): Boolean {
        if (expected.isBlank() || supplied.isNullOrBlank()) return false
        return MessageDigest.isEqual(expected.toByteArray(Charsets.UTF_8), supplied.toByteArray(Charsets.UTF_8))
    }

    fun <T> canSendCommand(pairedConnections: Map<T, *>, connection: T): Boolean =
        pairedConnections.containsKey(connection)
}
