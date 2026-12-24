package com.airremote.app.core.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TrustedDeviceDao {
    @Query("SELECT * FROM trusted_devices ORDER BY lastConnected DESC")
    fun getAllTrustedDevices(): Flow<List<TrustedDeviceEntity>>

    @Query("SELECT * FROM trusted_devices WHERE deviceId = :deviceId LIMIT 1")
    suspend fun getDeviceById(deviceId: String): TrustedDeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDevice(device: TrustedDeviceEntity)

    @Delete
    suspend fun deleteDevice(device: TrustedDeviceEntity)

    @Query("DELETE FROM trusted_devices")
    suspend fun clearAllDevices()
}
