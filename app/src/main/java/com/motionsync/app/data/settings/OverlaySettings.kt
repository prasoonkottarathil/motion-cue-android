package com.motionsync.app.data.settings

import androidx.compose.ui.graphics.Color

enum class ThemeMode { System, Light, Dark }

data class OverlaySettings(
    val enabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.System,
    val bubbleColor: Long = 0xFF2196F3,
    val bubbleSizeDp: Float = 18f,
    val bubbleCount: Int = 18,
    val opacity: Float = 0.62f,
    val motionSensitivity: Float = 1f,
    val horizonColor: Long = 0xFF64B5F6,
    val horizonThicknessDp: Float = 2f,
    val overlayTransparency: Float = 0.88f
) {
    val composeBubbleColor: Color get() = Color(bubbleColor)
    val composeHorizonColor: Color get() = Color(horizonColor)
}
