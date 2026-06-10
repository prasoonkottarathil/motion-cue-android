package com.motionsync.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motionsync.app.MainUiState
import com.motionsync.app.data.settings.OverlaySettings
import com.motionsync.app.ui.components.ColorPickerRow
import com.motionsync.app.ui.components.LabeledSlider
import com.motionsync.app.ui.components.ThemeSelector

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onRequestOverlayPermission: () -> Unit,
    onOverlayEnabledChange: (Boolean) -> Unit,
    onSettingsChange: ((OverlaySettings) -> OverlaySettings) -> Unit
) {
    val settings = uiState.settings
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Header()
            PermissionCard(
                granted = uiState.hasOverlayPermission,
                enabled = settings.enabled,
                onRequestPermission = onRequestOverlayPermission,
                onEnabledChange = onOverlayEnabledChange
            )
            TelemetryCard(uiState = uiState)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    ThemeSelector(
                        selected = settings.themeMode,
                        onSelected = { mode -> onSettingsChange { it.copy(themeMode = mode) } }
                    )
                    ColorPickerRow(
                        label = "Bubble color",
                        selectedColor = settings.bubbleColor,
                        onColorSelected = { color -> onSettingsChange { it.copy(bubbleColor = color) } }
                    )
                    ColorPickerRow(
                        label = "Horizon color",
                        selectedColor = settings.horizonColor,
                        onColorSelected = { color -> onSettingsChange { it.copy(horizonColor = color) } }
                    )
                    LabeledSlider(
                        label = "Bubble size",
                        value = settings.bubbleSizeDp,
                        range = 8f..34f,
                        valueLabel = "${settings.bubbleSizeDp.toInt()} dp",
                        onValueChange = { value -> onSettingsChange { it.copy(bubbleSizeDp = value) } }
                    )
                    LabeledSlider(
                        label = "Bubble count",
                        value = settings.bubbleCount.toFloat(),
                        range = 4f..40f,
                        valueLabel = settings.bubbleCount.toString(),
                        onValueChange = { value -> onSettingsChange { it.copy(bubbleCount = value.toInt()) } }
                    )
                    LabeledSlider(
                        label = "Opacity",
                        value = settings.opacity,
                        range = 0.15f..1f,
                        onValueChange = { value -> onSettingsChange { it.copy(opacity = value) } }
                    )
                    LabeledSlider(
                        label = "Overlay transparency",
                        value = settings.overlayTransparency,
                        range = 0.25f..1f,
                        onValueChange = { value -> onSettingsChange { it.copy(overlayTransparency = value) } }
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Motion response", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    LabeledSlider(
                        label = "Motion sensitivity",
                        value = settings.motionSensitivity,
                        range = 0.35f..2.2f,
                        onValueChange = { value -> onSettingsChange { it.copy(motionSensitivity = value) } }
                    )
                    LabeledSlider(
                        label = "Horizon thickness",
                        value = settings.horizonThicknessDp,
                        range = 1f..8f,
                        valueLabel = "${settings.horizonThicknessDp.toInt()} dp",
                        onValueChange = { value -> onSettingsChange { it.copy(horizonThicknessDp = value) } }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TelemetryCard(uiState: MainUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Live motion estimate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                if (uiState.moving) "Vehicle motion detected" else "Stationary or below motion threshold",
                style = MaterialTheme.typography.bodySmall,
                color = if (uiState.moving) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Lateral ${"%.2f".format(uiState.acceleration.lateral)} m/s^2")
                Text("Forward ${"%.2f".format(uiState.acceleration.forward)} m/s^2")
            }
            Text("Vertical ${"%.2f".format(uiState.acceleration.vertical)} m/s^2")
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Motion Cue", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "Peripheral motion dots and a dynamic horizon for travel. The overlay appears immediately and reacts smoothly to vehicle motion.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PermissionCard(
    granted: Boolean,
    enabled: Boolean,
    onRequestPermission: () -> Unit,
    onEnabledChange: (Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("System-wide overlay", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (granted) "Permission granted. The overlay can stay visible across apps." else "Permission is required to draw over other apps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled && granted,
                    enabled = granted,
                    onCheckedChange = onEnabledChange
                )
            }
            if (!granted) {
                Button(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) {
                    Text("Grant overlay permission")
                }
            } else if (enabled) {
                OutlinedButton(onClick = { onEnabledChange(false) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Stop overlay")
                }
            } else {
                Button(onClick = { onEnabledChange(true) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Start overlay")
                }
            }
        }
    }
}
