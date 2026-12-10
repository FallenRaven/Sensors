package com.example.sensors.ui.screens

import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.sensors.ui.viewModel.SensorVM
import com.github.mikephil.charting.compose.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.launch

@Composable
fun MainScreen(vm: SensorVM) {

    var checked by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val sampleSize = vm.sampleSize.collectAsState()
    val gridColor = Color.Cyan.toArgb()
    var data = LineData(LineDataSet(
            vm.AngleDataList.map { Entry(it.milliseconds.toFloat(), it.angle, data = it) },
            "Angles").apply { lineWidth = 2f })

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
        onResult = { uri ->
            if (uri != null) {
                vm.export(uri)
            }
        }
    )

    LaunchedEffect(sampleSize.value) {

        data = LineData(LineDataSet(
            vm.AngleDataList.map { Entry(it.milliseconds.toFloat(), it.angle, data = it) },
            "Angles").apply { lineWidth = 2f })


    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(2.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        //Graph
        LineChart(
            data = data,
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(Color.DarkGray),
            setup = {
                description.isEnabled = false
                legend.isEnabled = false
            },
            update = {
                xAxis.textColor = gridColor
                axisLeft.textColor = gridColor
                axisRight.textColor = gridColor
                data.setValueTextColor(gridColor)
            }
        )


        Row(modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth()
        , horizontalArrangement = Arrangement.SpaceBetween) {
            ElevatedButton(
                onClick = {
                    coroutineScope.launch {
                        if(checked) {
                            vm.collectGyro()
                        }
                        else {
                            vm.collectLinear()
                        }
                    }
                    },
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Start")
            }

            ElevatedButton(
                onClick = {vm.stop()},
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Stop")
            }

            ElevatedButton(
                onClick = {
                    vm.reset()
                    data = LineData(LineDataSet(
                        vm.AngleDataList.map { Entry(it.milliseconds.toFloat(), it.angle, data = it) },
                        "Angles").apply { lineWidth = 2f })},
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Reset")
            }
        }



            Text("Advanced calculation"
            , modifier = Modifier.padding(4.dp))

            Switch(
                checked = checked,
                onCheckedChange = {
                    checked = it
                },
                modifier = Modifier.padding(4.dp))



        ElevatedButton(
            onClick = {csvLauncher.launch("data.csv")})
        {
            Text("Export")
        }
    }







}