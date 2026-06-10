package com.motionsync.app.domain.sensors

import com.motionsync.app.domain.math.Quaternion
import com.motionsync.app.domain.math.Vector3

data class RawSensorFrame(
    val timestampNanos: Long,
    val accelerometer: Vector3? = null,
    val gyroscope: Vector3? = null,
    val gravity: Vector3? = null
)

data class MotionSample(
    val timestampNanos: Long,
    val orientation: Quaternion,
    val deviceLinearAcceleration: Vector3,
    val worldLinearAcceleration: Vector3,
    val vehicleAcceleration: VehicleAcceleration,
    val isMoving: Boolean
)

data class VehicleAcceleration(
    val lateral: Float,
    val forward: Float,
    val vertical: Float
) {
    fun magnitude(): Float = Vector3(lateral, forward, vertical).magnitude()

    companion object {
        val Zero = VehicleAcceleration(0f, 0f, 0f)
    }
}
