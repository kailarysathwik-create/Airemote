package com.airremote.app.network

import com.airremote.app.core.model.CommandType
import com.airremote.app.core.model.RemoteCommand
import com.google.gson.Gson

data class NetworkPacket(
    val type: String,
    val deviceId: String,
    val deviceName: String,
    val pin: String? = null,
    val command: RemoteCommand? = null,
    val timestamp: Long = System.currentTimeMillis()
)

object RemoteCommandProtocol {
    private val gson = Gson()

    const val PACKET_PAIR_REQUEST = "PAIR_REQUEST"
    const val PACKET_PAIR_RESPONSE = "PAIR_RESPONSE"
    const val PACKET_COMMAND = "COMMAND"
    const val PACKET_HEARTBEAT = "HEARTBEAT"

    fun serializePacket(packet: NetworkPacket): String {
        return gson.toJson(packet)
    }

    fun deserializePacket(json: String): NetworkPacket? {
        return try {
            gson.fromJson(json, NetworkPacket::class.java)
        } catch (e: Exception) {
            null
        }
    }
}
