package com.motionsync.app.domain.math

import kotlin.math.abs
import kotlin.math.sqrt

data class Vector3(
    val x: Float,
    val y: Float,
    val z: Float
) {
    operator fun plus(other: Vector3) = Vector3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vector3) = Vector3(x - other.x, y - other.y, z - other.z)
    operator fun times(scale: Float) = Vector3(x * scale, y * scale, z * scale)
    operator fun div(scale: Float) = Vector3(x / scale, y / scale, z / scale)

    fun dot(other: Vector3): Float = x * other.x + y * other.y + z * other.z

    fun cross(other: Vector3): Vector3 = Vector3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    fun magnitude(): Float = sqrt(dot(this))

    fun normalized(): Vector3 {
        val length = magnitude()
        return if (length < EPSILON) Zero else this / length
    }

    fun clampMagnitude(maxMagnitude: Float): Vector3 {
        val length = magnitude()
        return if (length <= maxMagnitude || length < EPSILON) this else normalized() * maxMagnitude
    }

    fun isNearlyZero(threshold: Float = EPSILON): Boolean =
        abs(x) < threshold && abs(y) < threshold && abs(z) < threshold

    companion object {
        const val EPSILON = 1e-5f
        val Zero = Vector3(0f, 0f, 0f)
        val Gravity = Vector3(0f, 0f, 9.80665f)
    }
}
