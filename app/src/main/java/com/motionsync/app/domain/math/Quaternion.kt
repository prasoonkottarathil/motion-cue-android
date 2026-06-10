package com.motionsync.app.domain.math

import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Quaternion(
    val w: Float,
    val x: Float,
    val y: Float,
    val z: Float
) {
    operator fun times(other: Quaternion): Quaternion = Quaternion(
        w = w * other.w - x * other.x - y * other.y - z * other.z,
        x = w * other.x + x * other.w + y * other.z - z * other.y,
        y = w * other.y - x * other.z + y * other.w + z * other.x,
        z = w * other.z + x * other.y - y * other.x + z * other.w
    )

    fun conjugate(): Quaternion = Quaternion(w, -x, -y, -z)

    fun normalized(): Quaternion {
        val length = sqrt(w * w + x * x + y * y + z * z)
        return if (length < Vector3.EPSILON) Identity else Quaternion(w / length, x / length, y / length, z / length)
    }

    fun rotate(vector: Vector3): Vector3 {
        val rotated = this * Quaternion(0f, vector.x, vector.y, vector.z) * conjugate()
        return Vector3(rotated.x, rotated.y, rotated.z)
    }

    fun slerp(target: Quaternion, alpha: Float): Quaternion {
        val clampedAlpha = alpha.coerceIn(0f, 1f)
        var end = target.normalized()
        var cosOmega = w * end.w + x * end.x + y * end.y + z * end.z

        if (cosOmega < 0f) {
            end = Quaternion(-end.w, -end.x, -end.y, -end.z)
            cosOmega = -cosOmega
        }

        if (cosOmega > 0.9995f) {
            return Quaternion(
                w + clampedAlpha * (end.w - w),
                x + clampedAlpha * (end.x - x),
                y + clampedAlpha * (end.y - y),
                z + clampedAlpha * (end.z - z)
            ).normalized()
        }

        val omega = acos(cosOmega)
        val sinOmega = sin(omega)
        val startScale = sin((1f - clampedAlpha) * omega) / sinOmega
        val endScale = sin(clampedAlpha * omega) / sinOmega

        return Quaternion(
            w * startScale + end.w * endScale,
            x * startScale + end.x * endScale,
            y * startScale + end.y * endScale,
            z * startScale + end.z * endScale
        ).normalized()
    }

    companion object {
        val Identity = Quaternion(1f, 0f, 0f, 0f)

        fun fromAngularVelocity(gyroRadiansPerSecond: Vector3, dtSeconds: Float): Quaternion {
            val angle = gyroRadiansPerSecond.magnitude() * dtSeconds
            if (angle < Vector3.EPSILON) return Identity
            val axis = gyroRadiansPerSecond.normalized()
            val halfAngle = angle * 0.5f
            val sinHalf = sin(halfAngle)
            return Quaternion(cos(halfAngle), axis.x * sinHalf, axis.y * sinHalf, axis.z * sinHalf).normalized()
        }

        fun fromTwoVectors(from: Vector3, to: Vector3): Quaternion {
            val start = from.normalized()
            val end = to.normalized()
            val dot = start.dot(end).coerceIn(-1f, 1f)

            if (dot > 0.9999f) return Identity
            if (dot < -0.9999f) {
                val fallbackAxis = if (kotlin.math.abs(start.x) < 0.9f) {
                    Vector3(1f, 0f, 0f).cross(start).normalized()
                } else {
                    Vector3(0f, 1f, 0f).cross(start).normalized()
                }
                return fromAxisAngle(fallbackAxis, Math.PI.toFloat())
            }

            val cross = start.cross(end)
            return Quaternion(1f + dot, cross.x, cross.y, cross.z).normalized()
        }

        fun fromAxisAngle(axis: Vector3, angleRadians: Float): Quaternion {
            val normalizedAxis = axis.normalized()
            val halfAngle = angleRadians * 0.5f
            val sinHalf = sin(halfAngle)
            return Quaternion(
                cos(halfAngle),
                normalizedAxis.x * sinHalf,
                normalizedAxis.y * sinHalf,
                normalizedAxis.z * sinHalf
            ).normalized()
        }
    }
}
