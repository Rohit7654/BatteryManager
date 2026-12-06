package com.example.batterymanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.batterymanager.ui.MainScreen
import com.example.batterymanager.ui.theme.BatteryManagerTheme
import com.example.batterymanager.viewmodel.BatteryViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: BatteryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BatteryManagerTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
