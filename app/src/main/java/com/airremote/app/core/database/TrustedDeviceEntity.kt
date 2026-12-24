package com.airremote.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trusted_devices")
data class TrustedDeviceEntity(
    @PrimaryKey val deviceId: String,
    val deviceName: String,
    val ipAddress: String,
    val lastConnected: Long,
    val sessionToken: String
)
