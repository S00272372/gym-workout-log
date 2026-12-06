package com.example.gymlog

import com.example.gymlog.sensors.SensorSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow

//a fake sensor that plays back the values it was given, or acts like a device without the sensor
class FakeSensorSource(
    override val accelerometerAvailable: Boolean = true,
    override val lightAvailable: Boolean = true,
    private val accelerometerValues: List<Float> = emptyList(),
    private val lightValues: List<Float> = emptyList()
) : SensorSource {

    override fun accelerometerMagnitude(): Flow<Float> = accelerometerValues.asFlow()

    override fun lightLevel(): Flow<Float> = lightValues.asFlow()
}