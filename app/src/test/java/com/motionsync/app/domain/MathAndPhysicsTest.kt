package com.motionsync.app.domain

import com.motionsync.app.domain.math.Quaternion
import com.motionsync.app.domain.math.Vector3
import com.motionsync.app.domain.physics.BubblePhysicsConfig
import com.motionsync.app.domain.physics.BubblePhysicsEngine
import com.motionsync.app.domain.physics.MotionResponseCalibration
import com.motionsync.app.domain.sensors.LowPassVectorFilter
import com.motionsync.app.domain.sensors.MotionDetector
import com.motionsync.app.domain.sensors.MotionProcessor
import com.motionsync.app.domain.sensors.RawSensorFrame
import com.motionsync.app.domain.sensors.VehicleMotionEstimator
import com.motionsync.app.domain.sensors.VehicleAcceleration
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathAndPhysicsTest {
    @Test
    fun quaternionRotationPreservesGravityMagnitude() {
        val rotation = Quaternion.fromAxisAngle(Vector3(0f, 0f, 1f), Math.PI.toFloat() / 2f)
        val rotated = rotation.rotate(Vector3(1f, 0f, 0f))

        assertEquals(0f, rotated.x, 0.0001f)
        assertEquals(1f, rotated.y, 0.0001f)
        assertEquals(1f, rotated.magnitude(), 0.0001f)
    }

    @Test
    fun gravityCompensationRemovesStationaryAcceleration() {
        val processor = MotionProcessor()
        val sample = processor.process(
            RawSensorFrame(
                timestampNanos = 1_000_000,
                accelerometer = Vector3(0f, 0f, 9.80665f),
                gravity = Vector3(0f, 0f, 9.80665f)
            )
        )

        assertTrue(sample.deviceLinearAcceleration.magnitude() < 0.001f)
        assertTrue(sample.worldLinearAcceleration.magnitude() < 0.001f)
        assertFalse(sample.isMoving)
    }

    @Test
    fun lowPassFilterSuppressesStepNoise() {
        val filter = LowPassVectorFilter(cutoffHz = 1f)
        filter.update(Vector3.Zero, 0.016f)
        val filtered = filter.update(Vector3(10f, 0f, 0f), 0.016f)

        assertTrue(filtered.x > 0f)
        assertTrue(filtered.x < 10f)
    }

    @Test
    fun vehicleEstimatorProjectsHorizontalMotion() {
        val estimator = VehicleMotionEstimator()
        val estimate = estimator.update(Vector3(0f, -1f, 0.2f), 0.016f)

        assertEquals(1f, estimate.forward, 0.001f)
        assertEquals(0f, estimate.lateral, 0.001f)
        assertEquals(0.2f, estimate.vertical, 0.001f)
    }

    @Test
    fun motionDetectorUsesHysteresis() {
        val detector = MotionDetector()
        repeat(30) {
            detector.update(0.3f, 0.03f)
        }
        assertTrue(detector.update(0.3f, 0.03f))

        repeat(40) {
            assertTrue(detector.update(0.02f, 0.03f))
        }
        assertTrue(detector.update(0.02f, 0.03f))

        repeat(180) {
            detector.update(0.02f, 0.03f)
        }
        assertFalse(detector.update(0.02f, 0.03f))
    }

    @Test
    fun defaultMotionProfileUsesCalibratedSafeRanges() {
        val config = BubblePhysicsConfig()

        assertEquals(1f, config.sensitivity, 0.0001f)
        assertEquals(MotionResponseCalibration.BubbleMaxDisplacementFraction, config.maxDisplacementFraction, 0.0001f)
        assertTrue(MotionResponseCalibration.NormalAccelerationMetersPerSecondSquared > 1f)
        assertTrue(MotionResponseCalibration.StrongAccelerationClampMetersPerSecondSquared >= 3f)
    }

    @Test
    fun bubblePhysicsClampsAndSettles() {
        val engine = BubblePhysicsEngine()
        val config = BubblePhysicsConfig(bubbleCount = 8, sensitivity = 1f)
        var states = emptyList<com.motionsync.app.domain.physics.BubbleState>()

        repeat(20) {
            states = engine.update(VehicleAcceleration(lateral = 4f, forward = 3f, vertical = 0f), 0.016f, config)
        }
        assertEquals(8, states.size)
        assertTrue(states.all { abs(it.offsetX) <= config.maxDisplacementFraction + 0.001f })
        assertTrue(states.all { abs(it.offsetY) <= config.maxDisplacementFraction + 0.001f })

        repeat(180) {
            states = engine.update(VehicleAcceleration.Zero, 0.016f, config)
        }
        assertTrue(states.all { abs(it.offsetX) < 0.02f && abs(it.offsetY) < 0.02f })
    }
}
