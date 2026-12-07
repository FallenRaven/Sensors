package com.example.sensors.data.proccesing

import kotlin.math.atan2

class LinearAccelerationProcessing {

    private val alphaFilter = 0.8f
    private var lastOutput: Float = 0f


    fun reset() {
        lastOutput = 0f
    }

    fun process (linAccX: Float, linAccZ: Float): Float {
        val rawAngle = Math.toDegrees(atan2(-linAccX.toDouble(), -linAccZ.toDouble())).toFloat()

        lastOutput = (alphaFilter * rawAngle) + ((1 - alphaFilter) * lastOutput)

        return lastOutput
    }

}