package com.example.batterymanager.data

import android.os.BatteryManager
import java.util.Locale
import kotlin.math.abs

data class BatteryInfo(
    val level: Int = 78,
    val preciseLevel: Float = 78.48f,
    val isCharging: Boolean = false,
    val chargePlug: Int = 0, // BatteryManager.BATTERY_PLUGGED_...
    val statusText: String = "Discharging",
    val currentNowMa: Int = -587,
    val currentAvgMa: Int = -520,
    val voltageMv: Int = 4122,
    val temperatureC: Float = 31.1f,
    val health: String = "Good",
    val healthPercentage: Int = 100,
    val technology: String = "Li-ion",
    val chargeCounterMah: Int = 3649,
    val designCapacityMah: Int = 5000,
    val minCurrentMa: Int = -835,
    val maxCurrentMa: Int = -141,
    val chargeCycles: Int = 622,
    val deviceManufacturer: String = "samsung",
    val deviceModel: String = "SM-M166P",
    val androidVersion: String = "16"
) {
    val voltageV: Float
        get() = voltageMv / 1000f

    val temperatureF: Float
        get() = (temperatureC * 9 / 5) + 32

    val powerWatts: Float
        get() = (voltageV * abs(currentNowMa)) / 1000f

    val currentCapacityMah: Float
        get() = if (chargeCounterMah > 0) chargeCounterMah.toFloat() else (designCapacityMah * (preciseLevel / 100f))

    val integerPartText: String
        get() = preciseLevel.toInt().toString()

    val decimalPartText: String
        get() {
            val decimals = String.format(Locale.US, "%.2f", preciseLevel - preciseLevel.toInt())
            return if (decimals.startsWith("0")) decimals.substring(1) else ".00"
        }

    val formattedPreciseLevel: String
        get() = String.format(Locale.US, "%.2f%%", preciseLevel)

    val pluggedSourceText: String
        get() = when (chargePlug) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Wall Charger"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Port"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Charger"
            else -> if (isCharging) "Plugged In" else "On battery"
        }

    val chargingCategoryText: String
        get() = when {
            !isCharging -> "Discharging"
            powerWatts >= 15f -> "Fast Charging"
            powerWatts >= 7.5f -> "Standard Charging"
            else -> "Slow Charging"
        }

    val estimatedTimeText: String
        get() {
            val ma = abs(currentNowMa)
            if (ma <= 0) return "Calculating..."
            val hours = if (isCharging) {
                ((designCapacityMah - currentCapacityMah) / ma.toFloat())
            } else {
                (currentCapacityMah / ma.toFloat())
            }
            val totalMinutes = (hours * 60).toInt()
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            return if (h > 0) "${h}h ${m}m" else "${m}m"
        }

    val totalFullChargeTimeText: String
        get() {
            val ma = abs(currentNowMa)
            if (ma <= 0) return "Calculating..."
            val totalHours = designCapacityMah / ma.toFloat()
            val totalMinutes = (totalHours * 60).toInt()
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            return if (h > 0) "${h}h ${m}m" else "${m}m"
        }
}
