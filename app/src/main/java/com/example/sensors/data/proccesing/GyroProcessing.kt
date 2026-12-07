package com.example.sensors.data.proccesing

import kotlin.math.atan2

class GyroProcessing {

    private val alphaFilter = 0.8f
    private var lastOutput: Float = 0f


    fun reset() {
        lastOutput = 0f
    }


    fun process(linAccX: Float, linAccZ: Float, gyroRate: Float, dT: Float): Float {

        val rawAngle = Math.toDegrees(atan2(-linAccX.toDouble(), -linAccZ.toDouble())).toFloat()
        val gyroAngel = lastOutput + (gyroRate * dT)

        lastOutput = (alphaFilter * rawAngle) + ((1 - alphaFilter) * gyroAngel)

        return lastOutput
    }


}