package com.motionsync.app.domain.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.motionsync.app.domain.math.Vector3
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.mapNotNull

interface SensorRepository {
    fun motionSamples(): Flow<MotionSample>
}

@Singleton
class AndroidSensorRepository @Inject constructor(
    @ApplicationContext context: Context
) : SensorRepository {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    override fun motionSamples(): Flow<MotionSample> {
        val motionProcessor = MotionProcessor()
        return rawFrames(motionProcessor).mapNotNull { frame ->
            if (frame.accelerometer == null) null else motionProcessor.process(frame)
        }
    }

    private fun rawFrames(motionProcessor: MotionProcessor): Flow<RawSensorFrame> = callbackFlow {
        var latestAcceleration: Vector3? = null
        var latestGyro: Vector3? = null
        var latestGravity: Vector3? = null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val vector = Vector3(event.values[0], event.values[1], event.values[2])
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> latestAcceleration = vector
                    Sensor.TYPE_GYROSCOPE -> latestGyro = vector
                    Sensor.TYPE_GRAVITY -> latestGravity = vector
                }
                trySend(
                    RawSensorFrame(
                        timestampNanos = event.timestamp,
                        accelerometer = latestAcceleration,
                        gyroscope = latestGyro,
                        gravity = latestGravity
                    )
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val rate = SensorManager.SENSOR_DELAY_GAME
        val sensors = listOfNotNull(
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE),
            sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
        )

        sensors.forEach { sensor ->
            sensorManager.registerListener(listener, sensor, rate)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
            motionProcessor.reset()
        }
    }
}
