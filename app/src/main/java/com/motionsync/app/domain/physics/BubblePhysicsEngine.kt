package com.motionsync.app.domain.physics

import com.motionsync.app.domain.math.Vector3
import com.motionsync.app.domain.sensors.VehicleAcceleration
import kotlin.math.PI
import kotlin.math.sin

data class BubbleState(
    val id: Int,
    val edgeAnchorX: Float,
    val edgeAnchorY: Float,
    val offsetX: Float,
    val offsetY: Float,
    val radiusScale: Float
)

data class BubblePhysicsConfig(
    val bubbleCount: Int = 18,
    val sensitivity: Float = 1f,
    val maxDisplacementFraction: Float = MotionResponseCalibration.BubbleMaxDisplacementFraction,
    val springStiffness: Float = 34f,
    val damping: Float = 11.6f
)

class BubblePhysicsEngine {
    private var particles: List<Particle> = emptyList()
    private var currentCount = 0

    fun update(
        acceleration: VehicleAcceleration,
        dtSeconds: Float,
        config: BubblePhysicsConfig
    ): List<BubbleState> {
        ensureParticles(config.bubbleCount.coerceIn(4, 64))

        val maxDisplacement = config.maxDisplacementFraction.coerceIn(0.03f, 0.18f)
        val gain = config.sensitivity.coerceIn(0.35f, 2.2f)
        val normalAcceleration = MotionResponseCalibration.NormalAccelerationMetersPerSecondSquared
        val force = Vector3(
            x = -(acceleration.lateral / normalAcceleration) * MotionResponseCalibration.BubbleForceAtNormalMotion * gain,
            y = (acceleration.forward / normalAcceleration) * MotionResponseCalibration.BubbleForceAtNormalMotion * gain,
            z = 0f
        ).clampMagnitude(MotionResponseCalibration.BubbleMaxForce)
        val dt = dtSeconds.coerceIn(0.001f, 0.05f)

        return particles.map { particle ->
            val springForce = particle.position * -config.springStiffness
            val dampingForce = particle.velocity * -config.damping
            val accelerationForce = force + springForce + dampingForce
            particle.velocity = (particle.velocity + accelerationForce * dt)
                .clampMagnitude(MotionResponseCalibration.BubbleMaxVelocityFractionPerSecond)
            particle.position = (particle.position + particle.velocity * dt).clampMagnitude(maxDisplacement)

            BubbleState(
                id = particle.id,
                edgeAnchorX = particle.anchorX,
                edgeAnchorY = particle.anchorY,
                offsetX = particle.position.x,
                offsetY = particle.position.y,
                radiusScale = particle.radiusScale
            )
        }
    }

    private fun ensureParticles(count: Int) {
        if (count == currentCount) return
        currentCount = count
        particles = List(count) { index ->
            val side = index % 4
            val t = ((index / 4) + 1).toFloat() / ((count / 4) + 2).coerceAtLeast(2)
            val angle = 2.0 * PI * index / count
            val anchor = when (side) {
                0 -> 0.06f to t
                1 -> 0.94f to t
                2 -> t to 0.08f
                else -> t to 0.92f
            }
            Particle(
                id = index,
                anchorX = anchor.first,
                anchorY = anchor.second,
                radiusScale = (0.8f + 0.25f * sin(angle).toFloat()).coerceIn(0.65f, 1.15f)
            )
        }
    }

    private data class Particle(
        val id: Int,
        val anchorX: Float,
        val anchorY: Float,
        val radiusScale: Float,
        var position: Vector3 = Vector3.Zero,
        var velocity: Vector3 = Vector3.Zero
    )
}
