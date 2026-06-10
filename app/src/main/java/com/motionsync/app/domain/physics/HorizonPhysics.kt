package com.motionsync.app.domain.physics

import com.motionsync.app.domain.sensors.ExponentialFloatFilter
import com.motionsync.app.domain.sensors.VehicleAcceleration

data class HorizonState(
    val tiltDegrees: Float,
    val verticalOffsetFraction: Float
)

class HorizonPhysics {
    private val tiltFilter = ExponentialFloatFilter(cutoffHz = 1.4f)
    private val shiftFilter = ExponentialFloatFilter(cutoffHz = 1.2f)

    fun update(
        acceleration: VehicleAcceleration,
        dtSeconds: Float,
        sensitivity: Float
    ): HorizonState {
        val gain = sensitivity.coerceIn(0.35f, 2.2f)
        val normalAcceleration = MotionResponseCalibration.NormalAccelerationMetersPerSecondSquared
        val targetTilt = (
            -(acceleration.lateral / normalAcceleration) *
                MotionResponseCalibration.HorizonDegreesAtNormalLateralMotion *
                gain
            ).coerceIn(
            -MotionResponseCalibration.HorizonMaxTiltDegrees,
            MotionResponseCalibration.HorizonMaxTiltDegrees
        )
        val targetShift = (
            (acceleration.forward / normalAcceleration) *
                MotionResponseCalibration.HorizonShiftAtNormalForwardMotion *
                gain
            ).coerceIn(
            -MotionResponseCalibration.HorizonMaxShiftFraction,
            MotionResponseCalibration.HorizonMaxShiftFraction
        )
        return HorizonState(
            tiltDegrees = tiltFilter.update(targetTilt, dtSeconds),
            verticalOffsetFraction = shiftFilter.update(targetShift, dtSeconds)
        )
    }
}
