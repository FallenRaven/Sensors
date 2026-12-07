package com.example.sensors.ui.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.sensors.data.dataclasses.GyroRotation
import com.example.sensors.data.dataclasses.LinearAcceleration
import com.example.sensors.data.dataclasses.TimestampedAngle
import com.example.sensors.data.proccesing.GyroProcessing
import com.example.sensors.data.proccesing.LinearAccelerationProcessing
import com.example.sensors.sensors.GyroScopeOutput
import com.example.sensors.sensors.LinearAcceleratorOutput
import kotlinx.coroutines.flow.Flow


class SensorVM(context: Context): ViewModel() {



    private val linearData: Flow<LinearAcceleration> = LinearAcceleratorOutput(context)
    private val gyroData: Flow<GyroRotation> = GyroScopeOutput(context)

    private val lp: LinearAccelerationProcessing = LinearAccelerationProcessing()
    private val gp: GyroProcessing = GyroProcessing()

    private val linearDataList: MutableList<TimestampedAngle> = mutableListOf<TimestampedAngle>()

    private fun reset() {
        lp.reset()
        gp.reset()
        linearDataList.clear()
    }



}