package com.airremote.app.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.airremote.app.core.database.UserPreferencesRepository
import com.airremote.app.core.model.GestureMappingItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application)

    val sensitivity = preferencesRepository.gestureSensitivityFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0.75f
    )

    val pointerSpeed = preferencesRepository.pointerSpeedFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 1.2f
    )

    val motionSmoothing = preferencesRepository.motionSmoothingFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0.6f
    )

    val mirrorMode = preferencesRepository.mirrorModeFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, true
    )

    val developerMode = preferencesRepository.developerModeFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )

    // Custom App Gesture Mappings
    val customGestureMappings: StateFlow<List<GestureMappingItem>> = preferencesRepository.customGestureMappingsFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    fun updateSensitivity(value: Float) {
        viewModelScope.launch { preferencesRepository.updateGestureSensitivity(value) }
    }

    fun updatePointerSpeed(value: Float) {
        viewModelScope.launch { preferencesRepository.updatePointerSpeed(value) }
    }

    fun updateMotionSmoothing(value: Float) {
        viewModelScope.launch { preferencesRepository.updateMotionSmoothing(value) }
    }

    fun toggleMirrorMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setMirrorMode(enabled) }
    }

    fun toggleDeveloperMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDeveloperMode(enabled) }
    }

    fun addCustomGestureMapping(item: GestureMappingItem) {
        viewModelScope.launch { preferencesRepository.addCustomGestureMapping(item) }
    }

    fun removeCustomGestureMapping(mappingId: String) {
        viewModelScope.launch { preferencesRepository.removeCustomGestureMapping(mappingId) }
    }
}
