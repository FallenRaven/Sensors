package com.example.sensors.ui.viewModel

import android.content.Context
import android.net.Uri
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.io.BufferedWriter
import java.io.FileOutputStream
import java.io.OutputStream
import java.io.OutputStreamWriter
import kotlin.time.Duration.Companion.milliseconds


class SensorVM(context: Context): ViewModel() {



    private val linearData: Flow<LinearAcceleration> = LinearAcceleratorOutput(context)
    private val gyroData: Flow<GyroRotation> = GyroScopeOutput(context)

    private val lp: LinearAccelerationProcessing = LinearAccelerationProcessing()
    private val gp: GyroProcessing = GyroProcessing()
    private val context = context
    private var measuring: Boolean = false

    private val _sampleSize: MutableStateFlow<Int> = MutableStateFlow(0)
    val sampleSize: StateFlow<Int> = _sampleSize.asStateFlow()
    val AngleDataList: MutableList<TimestampedAngle> = mutableListOf<TimestampedAngle>()

    fun reset() {
        lp.reset()
        gp.reset()
        AngleDataList.clear()
    }

    fun stop(){
        measuring = false
    }


    suspend fun collectLinear(){
        measuring = true
        var loops: Int = 0
        var tmp: LinearAcceleration

        while (measuring) {
            delay(100L.milliseconds)
            loops++
            _sampleSize.value++
            tmp = linearData.first()
            AngleDataList.add(TimestampedAngle(lp.process(tmp.x, tmp.z), 100 * loops))
        }

    }

    suspend fun collectGyro(){
        measuring = true
        var loops: Int = 0
        var tmpLinear: LinearAcceleration
        var tmpGyro: GyroRotation

        while (measuring) {
            delay(100L.milliseconds)
            loops++
            _sampleSize.value++
            tmpLinear = linearData.first()
            tmpGyro = gyroData.first()
            AngleDataList.add(TimestampedAngle(gp.process(tmpLinear.x, tmpLinear.z,tmpGyro.axisX, 0.5F), loops * 100))
        }
    }


    fun export(uri: Uri) {
        context.contentResolver.openOutputStream(uri).use { output ->
            BufferedWriter(OutputStreamWriter(output)).use { writer ->
                writer.appendLine("Angle, Timestamp(milliseconds)")
                AngleDataList.forEach {
                    writer.appendLine("${it.angle}, ${it.milliseconds}")
                }
            }
        }


    }



}