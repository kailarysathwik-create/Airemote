package com.airremote.app.network

import android.os.Build
import com.airremote.app.core.model.RemoteCommand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import java.net.URI

class WebSocketClientManager {

    private var client: WebSocketClient? = null
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _latencyMs = MutableStateFlow(0L)
    val latencyMs: StateFlow<Long> = _latencyMs

    private var lastPingTime = 0L

    enum class ConnectionState {
        DISCONNECTED, CONNECTING, CONNECTED, RECONNECTING, ERROR
    }

    fun connect(ipAddress: String, pin: String, deviceName: String = Build.MODEL) {
        val uri = try {
            URI("ws://$ipAddress:8887")
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.ERROR
            return
        }

        _connectionState.value = ConnectionState.CONNECTING

        client = object : WebSocketClient(uri) {
            override fun onOpen(handshakedata: ServerHandshake?) {
                // Send Pair Request packet
                val pairPacket = NetworkPacket(
                    type = RemoteCommandProtocol.PACKET_PAIR_REQUEST,
                    deviceId = Build.FINGERPRINT,
                    deviceName = deviceName,
                    pin = pin
                )
                send(RemoteCommandProtocol.serializePacket(pairPacket))
            }

            override fun onMessage(message: String?) {
                if (message == null) return
                val packet = RemoteCommandProtocol.deserializePacket(message) ?: return

                if (packet.type == RemoteCommandProtocol.PACKET_PAIR_RESPONSE) {
                    _connectionState.value = ConnectionState.CONNECTED
                } else if (packet.type == RemoteCommandProtocol.PACKET_HEARTBEAT) {
                    _latencyMs.value = System.currentTimeMillis() - lastPingTime
                }
            }

            override fun onClose(code: Int, reason: String?, remote: Boolean) {
                _connectionState.value = ConnectionState.DISCONNECTED
            }

            override fun onError(ex: Exception?) {
                _connectionState.value = ConnectionState.ERROR
            }
        }
        client?.connect()
    }

    fun sendCommand(command: RemoteCommand) {
        if (_connectionState.value == ConnectionState.CONNECTED && client?.isOpen == true) {
            val packet = NetworkPacket(
                type = RemoteCommandProtocol.PACKET_COMMAND,
                deviceId = Build.FINGERPRINT,
                deviceName = Build.MODEL,
                command = command
            )
            client?.send(RemoteCommandProtocol.serializePacket(packet))
        }
    }

    fun sendHeartbeat() {
        if (_connectionState.value == ConnectionState.CONNECTED && client?.isOpen == true) {
            lastPingTime = System.currentTimeMillis()
            val packet = NetworkPacket(
                type = RemoteCommandProtocol.PACKET_HEARTBEAT,
                deviceId = Build.FINGERPRINT,
                deviceName = Build.MODEL
            )
            client?.send(RemoteCommandProtocol.serializePacket(packet))
        }
    }

    fun disconnect() {
        client?.close()
        client = null
        _connectionState.value = ConnectionState.DISCONNECTED
    }
}
