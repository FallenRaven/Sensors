package com.example.sensors.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.sensors.data.dataclasses.GyroRotation
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

fun GyroScopeOutput (context: Context): Flow<GyroRotation> = callbackFlow {


    val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val sensor: Sensor? = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    val listener = object : SensorEventListener {
        override fun onSensorChanged(e: SensorEvent) {
            trySend(GyroRotation(e.values[0], e.values[1], e.values[2]))
        }

        override fun onAccuracyChanged(s: Sensor?, accuracy: Int) {}
    }

    sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    awaitClose { sm.unregisterListener(listener) }


}