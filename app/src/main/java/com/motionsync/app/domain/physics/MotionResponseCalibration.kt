package com.motionsync.app.domain.physics

object MotionResponseCalibration {
    const val SubtleAccelerationMetersPerSecondSquared = 0.05f
    const val NormalAccelerationMetersPerSecondSquared = 1.5f
    const val StrongAccelerationClampMetersPerSecondSquared = 3.0f

    const val BubbleForceAtNormalMotion = 1.65f
    const val BubbleMaxForce = 3.2f
    const val BubbleMaxVelocityFractionPerSecond = 1.65f
    const val BubbleMaxDisplacementFraction = 0.10f

    const val HorizonDegreesAtNormalLateralMotion = 5.5f
    const val HorizonMaxTiltDegrees = 12f
    const val HorizonShiftAtNormalForwardMotion = 0.032f
    const val HorizonMaxShiftFraction = 0.075f
}
