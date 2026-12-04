package com.example.gymlog.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.emptyFlow
import kotlin.math.sqrt

//what the live session needs from the hardware, a fake version of this is used in the tests
interface SensorSource {
    val accelerometerAvailable: Boolean
    val lightAvailable: Boolean

    //size of the acceleration in m/s2, about 9.8 when the phone is still because of gravity
    fun accelerometerMagnitude(): Flow<Float>

    //ambient light in lux
    fun lightLevel(): Flow<Float>
}

class AndroidSensorSource(context: Context) : SensorSource {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    //getDefaultSensor returns null when the device has no such sensor
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    override val accelerometerAvailable: Boolean = accelerometer != null
    override val lightAvailable: Boolean = lightSensor != null

    override fun accelerometerMagnitude(): Flow<Float> {
        val sensor = accelerometer ?: return emptyFlow()
        return sensorFlow(sensor, SensorManager.SENSOR_DELAY_GAME) { values ->
            sqrt(values[0] * values[0] + values[1] * values[1] + values[2] * values[2])
        }
    }

    override fun lightLevel(): Flow<Float> {
        val sensor = lightSensor ?: return emptyFlow()
        return sensorFlow(sensor, SensorManager.SENSOR_DELAY_NORMAL) { values -> values[0] }
    }

    //the listener is registered when the flow is collected and removed when the collector stops
    private fun sensorFlow(
        sensor: Sensor,
        delay: Int,
        transform: (FloatArray) -> Float
    ): Flow<Float> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(transform(event.values))
            }

            override fun onAccuracyChanged(changed: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensor, delay)
        awaitClose { sensorManager.unregisterListener(listener) }
    }.conflate()
}