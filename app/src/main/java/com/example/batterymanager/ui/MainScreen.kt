package com.example.batterymanager.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.batterymanager.ui.components.BatteryCapacityCard
import com.example.batterymanager.ui.components.ChargeMeterHeader
import com.example.batterymanager.ui.components.MetricDetailBottomSheet
import com.example.batterymanager.ui.components.MetricGridCard
import com.example.batterymanager.ui.components.MetricType
import com.example.batterymanager.ui.components.ServiceControlCard
import com.example.batterymanager.ui.components.ChargingGaugeCard
import com.example.batterymanager.viewmodel.BatteryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: BatteryViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedMetric by remember { mutableStateOf<MetricType?>(null) }
    var showSettingsScreen by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.toggleService()
        }
    }

    if (showSettingsScreen) {
        SettingsScreen(
            onBackClick = { showSettingsScreen = false }
        )
        return
    }

    Scaffold(
        topBar = {
            ChargeMeterHeader(
                info = uiState.info,
                onSettingsClick = { showSettingsScreen = true }
            )
        },
        containerColor = Color(0xFF0F172A)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            // 1. Hero Speedometer Gauge Card (Screenshot 3)
            ChargingGaugeCard(
                info = uiState.info
            )

            // 2. Battery Capacity Card (Screenshot 3)
            BatteryCapacityCard(info = uiState.info)

            // 3. Grid of Metric Cards with Mini Speedometer Arcs + Device Info (Screenshot 3)
            MetricGridCard(
                info = uiState.info,
                useFahrenheit = uiState.useFahrenheit,
                onMetricSelected = { metric -> selectedMetric = metric }
            )

            // 4. Live Service & Settings Controls Card
            ServiceControlCard(
                isServiceRunning = uiState.isServiceRunning,
                useFahrenheit = uiState.useFahrenheit,
                onToggleService = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

                        if (!hasPermission && !uiState.isServiceRunning) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            return@ServiceControlCard
                        }
                    }
                    viewModel.toggleService()
                },
                onToggleFahrenheit = { viewModel.toggleTemperatureUnit() },
                onResetStats = { viewModel.resetStats() }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Metric Detail Bottom Sheet (Screenshot 2)
    selectedMetric?.let { metric ->
        MetricDetailBottomSheet(
            metricType = metric,
            info = uiState.info,
            useFahrenheit = uiState.useFahrenheit,
            sheetState = sheetState,
            onDismiss = { selectedMetric = null }
        )
    }
}
