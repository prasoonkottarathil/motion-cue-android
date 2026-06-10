package com.motionsync.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore("motion_cue_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val settings: Flow<OverlaySettings> = context.settingsDataStore.data.map { preferences ->
        OverlaySettings(
            enabled = preferences[Keys.Enabled] ?: false,
            themeMode = preferences[Keys.ThemeMode]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.System,
            bubbleColor = preferences[Keys.BubbleColor] ?: 0xFF2196F3,
            bubbleSizeDp = preferences[Keys.BubbleSize] ?: 18f,
            bubbleCount = preferences[Keys.BubbleCount] ?: 18,
            opacity = preferences[Keys.Opacity] ?: 0.62f,
            motionSensitivity = preferences[Keys.MotionSensitivity] ?: 1f,
            horizonColor = preferences[Keys.HorizonColor] ?: 0xFF64B5F6,
            horizonThicknessDp = preferences[Keys.HorizonThickness] ?: 2f,
            overlayTransparency = preferences[Keys.OverlayTransparency] ?: 0.88f
        )
    }

    suspend fun update(transform: (OverlaySettings) -> OverlaySettings) {
        context.settingsDataStore.edit { preferences ->
            val current = OverlaySettings(
                enabled = preferences[Keys.Enabled] ?: false,
                themeMode = preferences[Keys.ThemeMode]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.System,
                bubbleColor = preferences[Keys.BubbleColor] ?: 0xFF2196F3,
                bubbleSizeDp = preferences[Keys.BubbleSize] ?: 18f,
                bubbleCount = preferences[Keys.BubbleCount] ?: 18,
                opacity = preferences[Keys.Opacity] ?: 0.62f,
                motionSensitivity = preferences[Keys.MotionSensitivity] ?: 1f,
                horizonColor = preferences[Keys.HorizonColor] ?: 0xFF64B5F6,
                horizonThicknessDp = preferences[Keys.HorizonThickness] ?: 2f,
                overlayTransparency = preferences[Keys.OverlayTransparency] ?: 0.88f
            )
            val next = transform(current)
            preferences[Keys.Enabled] = next.enabled
            preferences[Keys.ThemeMode] = next.themeMode.name
            preferences[Keys.BubbleColor] = next.bubbleColor
            preferences[Keys.BubbleSize] = next.bubbleSizeDp
            preferences[Keys.BubbleCount] = next.bubbleCount
            preferences[Keys.Opacity] = next.opacity
            preferences[Keys.MotionSensitivity] = next.motionSensitivity
            preferences[Keys.HorizonColor] = next.horizonColor
            preferences[Keys.HorizonThickness] = next.horizonThicknessDp
            preferences[Keys.OverlayTransparency] = next.overlayTransparency
        }
    }

    private object Keys {
        val Enabled = booleanPreferencesKey("enabled")
        val ThemeMode = stringPreferencesKey("theme_mode")
        val BubbleColor = longPreferencesKey("bubble_color")
        val BubbleSize = floatPreferencesKey("bubble_size")
        val BubbleCount = intPreferencesKey("bubble_count")
        val Opacity = floatPreferencesKey("opacity")
        val MotionSensitivity = floatPreferencesKey("motion_sensitivity")
        val HorizonColor = longPreferencesKey("horizon_color")
        val HorizonThickness = floatPreferencesKey("horizon_thickness")
        val OverlayTransparency = floatPreferencesKey("overlay_transparency")
    }
}
