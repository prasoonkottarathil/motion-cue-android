package com.motionsync.app.domain.sensors

import com.motionsync.app.domain.math.Vector3

class MotionProcessor {
    private val orientationEstimator = OrientationEstimator()
    private val gravityFallbackFilter = LowPassVectorFilter(cutoffHz = 0.35f, initial = Vector3.Gravity)
    private val worldAccelerationFilter = LowPassVectorFilter(cutoffHz = 2.2f)
    private val vehicleMotionEstimator = VehicleMotionEstimator()
    private val motionDetector = MotionDetector()
    private var lastTimestampNanos = 0L

    fun process(frame: RawSensorFrame): MotionSample {
        val dt = if (lastTimestampNanos == 0L) {
            0.016f
        } else {
            ((frame.timestampNanos - lastTimestampNanos).coerceAtLeast(0L) / 1_000_000_000f).coerceIn(0.001f, 0.08f)
        }
        lastTimestampNanos = frame.timestampNanos

        val orientation = orientationEstimator.update(frame)
        val acceleration = frame.accelerometer ?: Vector3.Zero
        val gravity = frame.gravity ?: gravityFallbackFilter.update(acceleration, dt)
        val linearDeviceAcceleration = acceleration - gravity
        val worldAcceleration = orientation.rotate(linearDeviceAcceleration)
        val filteredWorldAcceleration = worldAccelerationFilter.update(worldAcceleration, dt)

        val vehicleAcceleration = vehicleMotionEstimator.update(filteredWorldAcceleration, dt)
        val isMoving = motionDetector.update(vehicleAcceleration.magnitude(), dt)

        return MotionSample(
            timestampNanos = frame.timestampNanos,
            orientation = orientation,
            deviceLinearAcceleration = linearDeviceAcceleration,
            worldLinearAcceleration = filteredWorldAcceleration,
            vehicleAcceleration = vehicleAcceleration,
            isMoving = isMoving
        )
    }

    fun reset() {
        orientationEstimator.reset()
        gravityFallbackFilter.reset(Vector3.Gravity)
        worldAccelerationFilter.reset()
        vehicleMotionEstimator.reset()
        motionDetector.reset()
        lastTimestampNanos = 0L
    }
}

class MotionDetector(
    private val movingThreshold: Float = 0.18f,
    private val stationaryThreshold: Float = 0.08f,
    private val movingHoldSeconds: Float = 0.8f,
    private val stationaryHoldSeconds: Float = 5f
) {
    private var movingEvidence = 0f
    private var stationaryEvidence = 0f
    private var moving = false

    fun update(accelerationMagnitude: Float, dtSeconds: Float): Boolean {
        if (accelerationMagnitude > movingThreshold) {
            movingEvidence += dtSeconds
            stationaryEvidence = 0f
        } else if (accelerationMagnitude < stationaryThreshold) {
            stationaryEvidence += dtSeconds
            movingEvidence = 0f
        } else {
            movingEvidence = (movingEvidence - dtSeconds * 0.5f).coerceAtLeast(0f)
            stationaryEvidence = (stationaryEvidence - dtSeconds * 0.5f).coerceAtLeast(0f)
        }

        if (!moving && movingEvidence >= movingHoldSeconds) moving = true
        if (moving && stationaryEvidence >= stationaryHoldSeconds) moving = false
        return moving
    }

    fun reset() {
        movingEvidence = 0f
        stationaryEvidence = 0f
        moving = false
    }
}
