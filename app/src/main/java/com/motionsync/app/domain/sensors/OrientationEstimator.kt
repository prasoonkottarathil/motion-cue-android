package com.motionsync.app.domain.sensors

import com.motionsync.app.domain.math.Quaternion
import com.motionsync.app.domain.math.Vector3

class OrientationEstimator(
    private val gravityCorrectionAlpha: Float = 0.02f
) {
    private var orientation: Quaternion = Quaternion.Identity
    private var lastGyroTimestamp: Long = 0L

    fun update(frame: RawSensorFrame): Quaternion {
        val gyro = frame.gyroscope
        if (gyro != null && lastGyroTimestamp != 0L) {
            val dt = ((frame.timestampNanos - lastGyroTimestamp).coerceAtLeast(0L) / 1_000_000_000f)
                .coerceIn(0f, 0.08f)
            val delta = Quaternion.fromAngularVelocity(gyro, dt)
            orientation = (orientation * delta).normalized()
        }
        if (gyro != null) lastGyroTimestamp = frame.timestampNanos

        val gravity = frame.gravity ?: frame.accelerometer
        if (gravity != null && gravity.magnitude() > 4f) {
            val estimatedWorldGravityInDevice = orientation.conjugate().rotate(Vector3.Gravity)
            val measuredGravityInDevice = gravity.normalized() * Vector3.Gravity.magnitude()
            val fullCorrection = Quaternion.fromTwoVectors(measuredGravityInDevice, estimatedWorldGravityInDevice)
            val correction = Quaternion.Identity.slerp(fullCorrection, gravityCorrectionAlpha)
            orientation = (orientation * correction).normalized()
        }

        return orientation
    }

    fun reset() {
        orientation = Quaternion.Identity
        lastGyroTimestamp = 0L
    }
}
