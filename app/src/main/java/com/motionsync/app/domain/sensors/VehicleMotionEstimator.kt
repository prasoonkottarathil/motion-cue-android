package com.motionsync.app.domain.sensors

import com.motionsync.app.domain.math.Vector3

class VehicleMotionEstimator {
    private var forwardAxis = Vector3(0f, -1f, 0f)

    fun update(worldAcceleration: Vector3, dtSeconds: Float): VehicleAcceleration {
        val horizontal = Vector3(worldAcceleration.x, worldAcceleration.y, 0f)
        val horizontalMagnitude = horizontal.magnitude()
        if (horizontalMagnitude > 0.22f) {
            val observedAxis = horizontal.normalized()
            val alignedAxis = if (observedAxis.dot(forwardAxis) >= 0f) observedAxis else observedAxis * -1f
            val alpha = (dtSeconds * 0.55f).coerceIn(0f, 0.04f)
            forwardAxis = (forwardAxis * (1f - alpha) + alignedAxis * alpha).normalized()
        }

        val rightAxis = Vector3(forwardAxis.y, -forwardAxis.x, 0f).normalized()
        return VehicleAcceleration(
            lateral = horizontal.dot(rightAxis),
            forward = horizontal.dot(forwardAxis),
            vertical = worldAcceleration.z
        )
    }

    fun reset() {
        forwardAxis = Vector3(0f, -1f, 0f)
    }
}
