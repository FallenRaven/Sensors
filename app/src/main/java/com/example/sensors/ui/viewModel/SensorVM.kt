package com.example.sensors.ui.viewModel

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import com.example.sensors.data.dataclasses.GyroRotation
import com.example.sensors.data.dataclasses.LinearAcceleration
import com.example.sensors.data.dataclasses.TimestampedAngle
import com.example.sensors.data.proccesing.GyroProcessing
import com.example.sensors.data.proccesing.LinearAccelerationProcessing
import com.example.sensors.sensors.GyroScopeOutput
import com.example.sensors.sensors.LinearAcceleratorOutput
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.time.Duration.Companion.milliseconds


class SensorVM(context: Context): ViewModel() {



    private val linearData: Flow<LinearAcceleration> = LinearAcceleratorOutput(context)
    private val gyroData: Flow<GyroRotation> = GyroScopeOutput(context)

    private val lp: LinearAccelerationProcessing = LinearAccelerationProcessing()
    private val gp: GyroProcessing = GyroProcessing()
    private var measuring: Boolean = false
    val linearDataList: MutableList<TimestampedAngle> = mutableListOf<TimestampedAngle>()

    fun reset() {
        lp.reset()
        gp.reset()
        linearDataList.clear()
    }

    fun stop(){
        measuring = false
    }


    suspend fun collectLinear(){
        measuring = true
        var loops: Int = 0

        while (measuring) {
            delay(500L.milliseconds)
            loops++
            linearData.collect { value -> linearDataList.add(TimestampedAngle(lp.process(value.x,value.z), loops * 500)) }
        }

    }

    suspend fun collectGyro(){
        measuring = true
        var loops: Int = 0

        while (measuring) {
            delay(500L.milliseconds)
            loops++
            linearData.collect { linearValue ->
                gyroData.collect { gyroValue ->
                    linearDataList.add(TimestampedAngle(gp.process(linearValue.x, linearValue.z,gyroValue.axisX, 0.5F), loops * 500))
                }
            }
        }
    }


    fun export() {
        FileOutputStream("data.csv").apply { toCSV(linearDataList) }
    }


    private fun OutputStream.toCSV(data: MutableList<TimestampedAngle>) {
        val writer = bufferedWriter()
        writer.write("Angle, Timestamp(milliseconds)")
        writer.newLine()
        data.forEach {
            writer.write("${it.angle}, ${it.milliseconds}")
            writer.newLine()
        }
        writer.flush()
    }


}