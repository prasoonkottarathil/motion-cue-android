package com.motionsync.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionsync.app.data.settings.OverlaySettings
import com.motionsync.app.data.settings.SettingsRepository
import com.motionsync.app.domain.sensors.SensorRepository
import com.motionsync.app.domain.sensors.VehicleAcceleration
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val settings: OverlaySettings = OverlaySettings(),
    val hasOverlayPermission: Boolean = false,
    val acceleration: VehicleAcceleration = VehicleAcceleration.Zero,
    val moving: Boolean = false
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    sensorRepository: SensorRepository
) : ViewModel() {
    private val overlayPermission = MutableStateFlow(false)
    private val telemetry = sensorRepository.motionSamples()
        .map { sample -> sample.vehicleAcceleration to sample.isMoving }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VehicleAcceleration.Zero to false)

    val uiState = combine(
        settingsRepository.settings,
        overlayPermission,
        telemetry
    ) { settings, permission, motion ->
            MainUiState(
                settings = settings,
                hasOverlayPermission = permission,
                acceleration = motion.first,
                moving = motion.second
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState())

    fun refreshOverlayPermission(granted: Boolean) {
        overlayPermission.value = granted
    }

    fun setOverlayEnabled(enabled: Boolean) {
        updateSettings { it.copy(enabled = enabled) }
    }

    fun updateSettings(transform: (OverlaySettings) -> OverlaySettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }
}
