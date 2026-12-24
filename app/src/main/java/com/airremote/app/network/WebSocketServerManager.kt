package com.airremote.app.network

import com.airremote.app.core.model.DeviceSession
import com.airremote.app.core.model.RemoteCommand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.java_websocket.WebSocket
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.server.WebSocketServer
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap

class WebSocketServerManager(
    port: Int = 8887,
    private val expectedPin: String,
    private val onCommandReceived: (RemoteCommand) -> Unit
) {

    private val _connectedDevices = MutableStateFlow<List<DeviceSession>>(emptyList())
    val connectedDevices: StateFlow<List<DeviceSession>> = _connectedDevices

    private val deviceMap = ConcurrentHashMap<WebSocket, DeviceSession>()

    private val server = object : WebSocketServer(InetSocketAddress(port)) {
        override fun onOpen(conn: WebSocket, handshake: ClientHandshake?) {
            // Connection initialized, awaiting pairing PIN packet
        }

        override fun onClose(conn: WebSocket, code: Int, reason: String?, remote: Boolean) {
            deviceMap.remove(conn)
            updateConnectedList()
        }

        override fun onMessage(conn: WebSocket, message: String?) {
            if (message == null) return
            val packet = RemoteCommandProtocol.deserializePacket(message) ?: return

            when (packet.type) {
                RemoteCommandProtocol.PACKET_PAIR_REQUEST -> {
                    if (PairingPolicy.acceptsPin(expectedPin, packet.pin)) {
                        val session = DeviceSession(
                            deviceId = packet.deviceId,
                            deviceName = packet.deviceName,
                            ipAddress = conn.remoteSocketAddress.address.hostAddress ?: "",
                            isConnected = true
                        )
                        deviceMap[conn] = session
                        updateConnectedList()

                        // Send Pair Approval ACK
                        val ack = NetworkPacket(
                            type = RemoteCommandProtocol.PACKET_PAIR_RESPONSE,
                            deviceId = "TV_SERVER",
                            deviceName = "Android TV",
                            pin = null
                        )
                        conn.send(RemoteCommandProtocol.serializePacket(ack))
                    } else {
                        conn.close(4001, "Invalid PIN")
                    }
                }
                RemoteCommandProtocol.PACKET_COMMAND -> {
                    if (!PairingPolicy.canSendCommand(deviceMap, conn)) return
                    packet.command?.let { onCommandReceived(it) }
                }
                RemoteCommandProtocol.PACKET_HEARTBEAT -> {
                    if (!deviceMap.containsKey(conn)) return
                    conn.send(message) // Echo back heartbeat
                }
            }
        }

        override fun onError(conn: WebSocket?, ex: Exception?) {
            if (conn != null) {
                deviceMap.remove(conn)
                updateConnectedList()
            }
        }

        override fun onStart() {
            // Server running
        }
    }

    fun startServer() {
        try {
            server.isReuseAddr = true
            server.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopServer() {
        try {
            server.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun disconnectDevice(session: DeviceSession) {
        val entry = deviceMap.entries.firstOrNull { it.value.deviceId == session.deviceId }
        entry?.key?.close()
        entry?.let { deviceMap.remove(it.key) }
        updateConnectedList()
    }

    private fun updateConnectedList() {
        _connectedDevices.value = deviceMap.values.toList()
    }
}
