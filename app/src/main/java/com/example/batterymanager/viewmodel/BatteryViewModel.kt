package com.example.batterymanager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.data.BatteryMonitor
import com.example.batterymanager.service.BatteryService
import com.example.batterymanager.widget.BatteryWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class BatteryUiState(
    val info: BatteryInfo = BatteryInfo(),
    val useFahrenheit: Boolean = false,
    val isServiceRunning: Boolean = false
)

class BatteryViewModel(application: Application) : AndroidViewModel(application) {

    private val batteryMonitor = BatteryMonitor(application)
    private val _batteryInfo = MutableStateFlow(BatteryInfo())
    private val _useFahrenheit = MutableStateFlow(false)

    val uiState: StateFlow<BatteryUiState> = combine(
        _batteryInfo,
        _useFahrenheit,
        BatteryService.isRunning
    ) { info, useFahrenheit, isRunning ->
        BatteryUiState(
            info = info,
            useFahrenheit = useFahrenheit,
            isServiceRunning = isRunning
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BatteryUiState()
    )

    init {
        startPolling()
    }

    private fun startPolling() {
        viewModelScope.launch {
            var minMa = 0
            var maxMa = 0

            while (isActive) {
                val currentInfo = batteryMonitor.getBatteryInfo(minMa, maxMa)
                minMa = currentInfo.minCurrentMa
                maxMa = currentInfo.maxCurrentMa
                _batteryInfo.value = currentInfo

                // Update home screen widget every tick
                BatteryWidgetProvider.updateAllWidgets(getApplication())

                delay(1000)
            }
        }
    }

    fun toggleTemperatureUnit() {
        _useFahrenheit.update { !it }
    }

    fun toggleService() {
        val context = getApplication<Application>()
        if (BatteryService.isRunning.value) {
            BatteryService.stopService(context)
        } else {
            BatteryService.startService(context)
        }
    }

    fun resetStats() {
        val resetInfo = batteryMonitor.getBatteryInfo(0, 0)
        _batteryInfo.value = resetInfo.copy(
            minCurrentMa = resetInfo.currentNowMa,
            maxCurrentMa = resetInfo.currentNowMa
        )
        BatteryWidgetProvider.updateAllWidgets(getApplication())
    }
}
