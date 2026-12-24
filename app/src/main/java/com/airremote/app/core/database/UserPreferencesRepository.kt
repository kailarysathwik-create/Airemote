package com.airremote.app.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.airremote.app.core.model.AppMode
import com.airremote.app.core.model.GestureMappingItem
import com.airremote.app.core.model.RegisteredPerson
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "airremote_preferences")

class UserPreferencesRepository(private val context: Context) {

    private val gson = Gson()

    private object PreferenceKeys {
        val SELECTED_MODE = stringPreferencesKey("selected_mode")
        val GESTURE_SENSITIVITY = floatPreferencesKey("gesture_sensitivity")
        val POINTER_SPEED = floatPreferencesKey("pointer_speed")
        val MOTION_SMOOTHING = floatPreferencesKey("motion_smoothing")
        val MIRROR_MODE = booleanPreferencesKey("mirror_mode")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
        val DEVELOPER_MODE = booleanPreferencesKey("developer_mode")
        val LAST_PAIRED_IP = stringPreferencesKey("last_paired_ip")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")

        // TV Specific Persistent Keys
        val REGISTERED_PERSONS_JSON = stringPreferencesKey("registered_persons_json")
        val CALIBRATED_CAMERAS_JSON = stringPreferencesKey("calibrated_cameras_json")
        val CUSTOM_GESTURE_MAPPINGS_JSON = stringPreferencesKey("custom_gesture_mappings_json")
    }

    val selectedModeFlow: Flow<AppMode> = context.dataStore.data.map { preferences ->
        val modeStr = preferences[PreferenceKeys.SELECTED_MODE] ?: AppMode.UNSET.name
        try {
            AppMode.valueOf(modeStr)
        } catch (e: Exception) {
            AppMode.UNSET
        }
    }

    val gestureSensitivityFlow: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.GESTURE_SENSITIVITY] ?: 0.75f
    }

    val pointerSpeedFlow: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.POINTER_SPEED] ?: 1.2f
    }

    val motionSmoothingFlow: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.MOTION_SMOOTHING] ?: 0.6f
    }

    val mirrorModeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.MIRROR_MODE] ?: true
    }

    val batterySaverFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.BATTERY_SAVER] ?: false
    }

    val developerModeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.DEVELOPER_MODE] ?: false
    }

    val lastPairedIpFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.LAST_PAIRED_IP]
    }

    val hapticsEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.HAPTICS_ENABLED] ?: true
    }

    val soundEffectsEnabledFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.SOUND_EFFECTS_ENABLED] ?: true
    }

    suspend fun saveSelectedMode(mode: AppMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.SELECTED_MODE] = mode.name
        }
    }

    suspend fun updateGestureSensitivity(value: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.GESTURE_SENSITIVITY] = value
        }
    }

    suspend fun updatePointerSpeed(value: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.POINTER_SPEED] = value
        }
    }

    suspend fun updateMotionSmoothing(value: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.MOTION_SMOOTHING] = value
        }
    }

    suspend fun setMirrorMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.MIRROR_MODE] = enabled
        }
    }

    suspend fun setBatterySaver(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.BATTERY_SAVER] = enabled
        }
    }

    suspend fun setDeveloperMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.DEVELOPER_MODE] = enabled
        }
    }

    suspend fun saveLastPairedIp(ip: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.LAST_PAIRED_IP] = ip
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.SOUND_EFFECTS_ENABLED] = enabled
        }
    }

    // --- Registered Persons ---
    val registeredPersonsFlow: Flow<List<RegisteredPerson>> = context.dataStore.data.map { preferences ->
        val json = preferences[PreferenceKeys.REGISTERED_PERSONS_JSON]
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<RegisteredPerson>>() {}.type
                gson.fromJson<List<RegisteredPerson>>(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun saveRegisteredPersons(persons: List<RegisteredPerson>) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.REGISTERED_PERSONS_JSON] = gson.toJson(persons)
        }
    }

    suspend fun addRegisteredPerson(person: RegisteredPerson) {
        context.dataStore.edit { preferences ->
            val json = preferences[PreferenceKeys.REGISTERED_PERSONS_JSON]
            val list = if (json.isNullOrBlank()) {
                mutableListOf(
                    RegisteredPerson(
                        name = "Sathwik Kailary",
                        role = "Primary Viewer",
                        isPrimary = true
                    )
                )
            } else {
                try {
                    val type = object : TypeToken<List<RegisteredPerson>>() {}.type
                    gson.fromJson<List<RegisteredPerson>>(json, type)?.toMutableList() ?: mutableListOf()
                } catch (e: Exception) {
                    mutableListOf()
                }
            }
            list.add(person)
            preferences[PreferenceKeys.REGISTERED_PERSONS_JSON] = gson.toJson(list)
        }
    }

    suspend fun removeRegisteredPerson(personId: String) {
        context.dataStore.edit { preferences ->
            val json = preferences[PreferenceKeys.REGISTERED_PERSONS_JSON]
            if (!json.isNullOrBlank()) {
                try {
                    val type = object : TypeToken<List<RegisteredPerson>>() {}.type
                    val list = gson.fromJson<List<RegisteredPerson>>(json, type)?.toMutableList() ?: mutableListOf()
                    list.removeAll { it.id == personId }
                    preferences[PreferenceKeys.REGISTERED_PERSONS_JSON] = gson.toJson(list)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // --- Calibrated Cameras ---
    val calibratedCameraIdsFlow: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        val json = preferences[PreferenceKeys.CALIBRATED_CAMERAS_JSON]
        if (json.isNullOrBlank()) {
            emptySet()
        } else {
            try {
                val type = object : TypeToken<Set<String>>() {}.type
                gson.fromJson<Set<String>>(json, type) ?: emptySet()
            } catch (e: Exception) {
                emptySet()
            }
        }
    }

    suspend fun markCameraCalibrated(cameraId: String) {
        context.dataStore.edit { preferences ->
            val json = preferences[PreferenceKeys.CALIBRATED_CAMERAS_JSON]
            val set = if (json.isNullOrBlank()) {
                mutableSetOf<String>()
            } else {
                try {
                    val type = object : TypeToken<Set<String>>() {}.type
                    gson.fromJson<Set<String>>(json, type)?.toMutableSet() ?: mutableSetOf()
                } catch (e: Exception) {
                    mutableSetOf()
                }
            }
            set.add(cameraId)
            preferences[PreferenceKeys.CALIBRATED_CAMERAS_JSON] = gson.toJson(set)
        }
    }

    // --- Gesture Mappings ---
    val customGestureMappingsFlow: Flow<List<GestureMappingItem>> = context.dataStore.data.map { preferences ->
        val json = preferences[PreferenceKeys.CUSTOM_GESTURE_MAPPINGS_JSON]
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<GestureMappingItem>>() {}.type
                gson.fromJson<List<GestureMappingItem>>(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun addCustomGestureMapping(mapping: GestureMappingItem) {
        context.dataStore.edit { preferences ->
            val json = preferences[PreferenceKeys.CUSTOM_GESTURE_MAPPINGS_JSON]
            val list = if (json.isNullOrBlank()) {
                mutableListOf()
            } else {
                try {
                    val type = object : TypeToken<List<GestureMappingItem>>() {}.type
                    gson.fromJson<List<GestureMappingItem>>(json, type)?.toMutableList() ?: mutableListOf()
                } catch (e: Exception) {
                    mutableListOf()
                }
            }
            list.removeAll { it.gestureKey == mapping.gestureKey }
            if (list.size >= 2) {
                // Maximum 2 custom gestures enforced
                return@edit
            }
            list.add(mapping)
            preferences[PreferenceKeys.CUSTOM_GESTURE_MAPPINGS_JSON] = gson.toJson(list)
        }
    }

    suspend fun removeCustomGestureMapping(mappingId: String) {
        context.dataStore.edit { preferences ->
            val json = preferences[PreferenceKeys.CUSTOM_GESTURE_MAPPINGS_JSON]
            if (!json.isNullOrBlank()) {
                try {
                    val type = object : TypeToken<List<GestureMappingItem>>() {}.type
                    val list = gson.fromJson<List<GestureMappingItem>>(json, type)?.toMutableList() ?: mutableListOf()
                    list.removeAll { it.id == mappingId }
                    preferences[PreferenceKeys.CUSTOM_GESTURE_MAPPINGS_JSON] = gson.toJson(list)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
