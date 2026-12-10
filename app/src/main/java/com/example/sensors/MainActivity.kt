package com.example.sensors

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.sensors.ui.screens.MainScreen
import com.example.sensors.ui.theme.SensorsTheme
import com.example.sensors.ui.viewModel.SensorVM

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensorsTheme {
                val sensorVM = SensorVM(this.applicationContext)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(sensorVM)
                }
            }
        }
    }
}

