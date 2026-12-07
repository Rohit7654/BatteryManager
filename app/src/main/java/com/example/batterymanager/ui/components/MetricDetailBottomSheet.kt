package com.example.batterymanager.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.PowerInput
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.ui.theme.ChargingGreen
import com.example.batterymanager.ui.theme.DischargingOrange
import com.example.batterymanager.ui.theme.DischargingRed
import com.example.batterymanager.ui.theme.PrimaryBlue
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricDetailBottomSheet(
    metricType: MetricType,
    info: BatteryInfo,
    useFahrenheit: Boolean,
    sheetState: SheetState,
    onDismiss: () -> Unit
) {
    val (title, icon, iconTint, readingText, statusText, minVal, maxVal, rangeText, explanation) = when (metricType) {
        MetricType.VOLTAGE -> Tuple9(
            "Voltage",
            Icons.Default.ElectricMeter,
            PrimaryBlue,
            String.format(Locale.US, "%.3f V", info.voltageV),
            "Normal",
            String.format(Locale.US, "%.3f V", info.voltageV),
            String.format(Locale.US, "%.3f V", info.voltageV),
            "3.4 – 4.4 V",
            "A healthy reading. Voltage rises while charging and falls as you use the phone."
        )
        MetricType.TEMPERATURE -> Tuple9(
            "Temperature",
            Icons.Default.Thermostat,
            DischargingOrange,
            if (useFahrenheit) String.format(Locale.US, "%.1f °F", info.temperatureF) else String.format(Locale.US, "%.1f °C", info.temperatureC),
            "Normal",
            if (useFahrenheit) String.format(Locale.US, "%.1f °F", info.temperatureF) else String.format(Locale.US, "%.1f °C", info.temperatureC),
            if (useFahrenheit) String.format(Locale.US, "%.1f °F", info.temperatureF) else String.format(Locale.US, "%.1f °C", info.temperatureC),
            if (useFahrenheit) "68 – 104 °F" else "20 – 40 °C",
            "Operating in standard temperature range. High heat reduces long-term battery lifespan."
        )
        MetricType.LEVEL -> Tuple9(
            "Battery Level",
            Icons.Default.BatteryFull,
            ChargingGreen,
            String.format(Locale.US, "%.2f%%", info.preciseLevel),
            "Good",
            String.format(Locale.US, "%.2f%%", info.preciseLevel),
            String.format(Locale.US, "%.2f%%", info.preciseLevel),
            "20 – 80 %",
            "Keeping your battery level between 20% and 80% extends overall chemical cycle life."
        )
        MetricType.POWER -> Tuple9(
            "Power Output",
            Icons.Default.Speed,
            PrimaryBlue,
            if (info.isCharging) "+${String.format(Locale.US, "%.2f", info.powerWatts)} W" else "-${String.format(Locale.US, "%.2f", info.powerWatts)} W",
            "Active",
            if (info.isCharging) "+${String.format(Locale.US, "%.2f", info.powerWatts)} W" else "-${String.format(Locale.US, "%.2f", info.powerWatts)} W",
            if (info.isCharging) "+${String.format(Locale.US, "%.2f", info.powerWatts)} W" else "-${String.format(Locale.US, "%.2f", info.powerWatts)} W",
            "0.5 – 15.0 W",
            "Power indicates real-time energy flow rate. Fast chargers provide higher wattage to fill the battery quicker."
        )
        MetricType.STATUS -> Tuple9(
            "Charging Status",
            Icons.Default.PowerInput,
            DischargingOrange,
            info.statusText,
            "State",
            info.statusText,
            info.statusText,
            "Charging / Discharging",
            "Indicates whether the battery is actively receiving external power or discharging to power the device."
        )
        MetricType.PLUGGED -> Tuple9(
            "Plugged Source",
            Icons.Default.Power,
            PrimaryBlue,
            info.pluggedSourceText,
            "Connected",
            info.pluggedSourceText,
            info.pluggedSourceText,
            "AC / USB / Wireless",
            "Shows current charging connection: AC Wall Charger (fast high-current charging), USB Port (computer/car slow charging), or Wireless Pad."
        )
        MetricType.HEALTH -> Tuple9(
            "Battery Health",
            Icons.Default.Favorite,
            DischargingRed,
            "${info.healthPercentage}% ${info.health}",
            "Healthy",
            "${info.healthPercentage}%",
            "${info.healthPercentage}%",
            "80 – 100 %",
            "Battery health reflects overall chemical condition. 'Good' means internal cell resistance and capacity meet manufacturer bounds."
        )
        MetricType.TECHNOLOGY -> Tuple9(
            "Battery Technology",
            Icons.Default.Memory,
            PrimaryBlue,
            info.technology,
            "Standard",
            info.technology,
            info.technology,
            "Li-ion / Li-poly",
            "Lithium-ion and Lithium-polymer cells offer high energy density without memory effect."
        )
        MetricType.CHARGE_CYCLES -> Tuple9(
            "Charge Cycles",
            Icons.Default.Refresh,
            PrimaryBlue,
            "${info.chargeCycles} cycles",
            "Tracked",
            "${info.chargeCycles}",
            "${info.chargeCycles}",
            "0 – 1000 cycles",
            "One charge cycle is completed when 100% of battery capacity is consumed and recharged. Modern mobile batteries are rated for 500-1000 full cycles."
        )
        MetricType.ANDROID_VERSION -> Tuple9(
            "Android OS Version",
            Icons.Default.Android,
            ChargingGreen,
            "Android ${info.androidVersion}",
            "System",
            info.androidVersion,
            info.androidVersion,
            "SDK ${info.androidVersion}",
            "Your phone's Android OS version. Modern Android releases include optimized background Doze mode power management."
        )
        MetricType.MANUFACTURER -> Tuple9(
            "Manufacturer",
            Icons.Default.Domain,
            PrimaryBlue,
            info.deviceManufacturer.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() },
            "Hardware",
            info.deviceManufacturer,
            info.deviceManufacturer,
            "Device OEM",
            "Device hardware manufacturer. OEMs customize kernel battery drivers and charging thermal limits."
        )
        MetricType.MODEL -> Tuple9(
            "Device Model",
            Icons.Default.Smartphone,
            PrimaryBlue,
            info.deviceModel,
            "Registered",
            info.deviceModel,
            info.deviceModel,
            "Phone Model",
            "Specific hardware model identifier registered with the system kernel."
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF111827)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header Row: Icon + Title + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(iconTint.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .background(ChargingGreen.copy(alpha = 0.15f), shape = CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChargingGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Big Reading
            Text(
                text = readingText,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Gradient scale bar with marker circle
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val barHeight = 8.dp.toPx()
                val yCenter = size.height / 2

                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            DischargingOrange,
                            ChargingGreen,
                            ChargingGreen,
                            PrimaryBlue,
                            DischargingRed
                        )
                    ),
                    topLeft = Offset(0f, yCenter - barHeight / 2),
                    size = androidx.compose.ui.geometry.Size(size.width, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                )

                val markerX = size.width * 0.58f
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = Offset(markerX, yCenter)
                )
                drawCircle(
                    color = ChargingGreen,
                    radius = 5.dp.toPx(),
                    center = Offset(markerX, yCenter)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Min", fontSize = 11.sp, color = Color.Gray)
                Text("Normal", fontSize = 11.sp, color = Color.Gray)
                Text("Max", fontSize = 11.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Table Card: Lowest, Highest, Typical range
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1F2937)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TableRow(label = "Current Value", value = minVal)
                    Spacer(modifier = Modifier.height(12.dp))
                    TableRow(label = "Peak Recorded", value = maxVal)
                    Spacer(modifier = Modifier.height(12.dp))
                    TableRow(label = "Typical Range", value = rangeText)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // "What this means" explanation card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF16252C)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "What this means",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = explanation,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TableRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

private data class Tuple9<A, B, C, D, E, F, G, H, I>(
    val a: A, val b: B, val c: C, val d: D, val e: E, val f: F, val g: G, val h: H, val i: I
)
