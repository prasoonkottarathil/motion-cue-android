package com.motionsync.app.domain.sensors

import com.motionsync.app.domain.math.Vector3
import kotlin.math.exp

class LowPassVectorFilter(
    private val cutoffHz: Float,
    private val initial: Vector3 = Vector3.Zero
) {
    private var value: Vector3 = initial
    private var hasValue = false

    fun update(input: Vector3, dtSeconds: Float): Vector3 {
        if (!hasValue) {
            value = input
            hasValue = true
            return value
        }

        val alpha = smoothingAlpha(cutoffHz, dtSeconds)
        value = value * (1f - alpha) + input * alpha
        return value
    }

    fun reset(next: Vector3 = initial) {
        value = next
        hasValue = false
    }
}

class ExponentialFloatFilter(private val cutoffHz: Float, initial: Float = 0f) {
    private var value = initial
    private var hasValue = false

    fun update(input: Float, dtSeconds: Float): Float {
        if (!hasValue) {
            value = input
            hasValue = true
            return value
        }
        val alpha = smoothingAlpha(cutoffHz, dtSeconds)
        value = value * (1f - alpha) + input * alpha
        return value
    }
}

private fun smoothingAlpha(cutoffHz: Float, dtSeconds: Float): Float {
    if (dtSeconds <= 0f) return 1f
    val tau = 1f / (2f * Math.PI.toFloat() * cutoffHz.coerceAtLeast(0.01f))
    return (1f - exp(-dtSeconds / tau)).coerceIn(0f, 1f)
}
