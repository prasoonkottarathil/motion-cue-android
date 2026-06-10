package com.motionsync.app.overlay

import com.motionsync.app.data.settings.OverlaySettings
import com.motionsync.app.domain.physics.BubbleState
import com.motionsync.app.domain.physics.HorizonState
import com.motionsync.app.domain.sensors.VehicleAcceleration

data class OverlayRenderState(
    val settings: OverlaySettings = OverlaySettings(),
    val bubbles: List<BubbleState> = emptyList(),
    val horizon: HorizonState = HorizonState(0f, 0f),
    val visibility: Float = 0f,
    val acceleration: VehicleAcceleration = VehicleAcceleration.Zero,
    val moving: Boolean = false
)
