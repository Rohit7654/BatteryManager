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
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.ui.theme.ChargingGreen
import com.example.batterymanager.ui.theme.DischargingOrange
import com.example.batterymanager.ui.theme.DischargingRed
import com.example.batterymanager.ui.theme.PrimaryBlue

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
            String.format("%.3f V", info.voltageV),
            "Normal",
            String.format("%.3f V", info.voltageV),
            String.format("%.3f V", info.voltageV),
            "3.4 – 4.4 V",
            "A healthy reading. Voltage rises while charging and falls as you use the phone."
        )
        MetricType.TEMPERATURE -> Tuple9(
            "Temperature",
            Icons.Default.Thermostat,
            DischargingOrange,
            if (useFahrenheit) String.format("%.1f °F", info.temperatureF) else String.format("%.1f °C", info.temperatureC),
            "Normal",
            if (useFahrenheit) String.format("%.1f °F", info.temperatureF) else String.format("%.1f °C", info.temperatureC),
            if (useFahrenheit) String.format("%.1f °F", info.temperatureF) else String.format("%.1f °C", info.temperatureC),
            if (useFahrenheit) "68 – 104 °F" else "20 – 40 °C",
            "Operating in standard temperature range. High heat reduces long-term battery lifespan."
        )
        MetricType.LEVEL -> Tuple9(
            "Battery Level",
            Icons.Default.ElectricMeter,
            ChargingGreen,
            "${info.level}%",
            "Good",
            "${info.level}%",
            "${info.level}%",
            "20 – 80 %",
            "Keeping your battery level between 20% and 80% extends overall cycle life."
        )
        MetricType.POWER -> Tuple9(
            "Power Output",
            Icons.Default.Speed,
            PrimaryBlue,
            if (info.isCharging) "+${String.format("%.2f", info.powerWatts)} W" else "-${String.format("%.2f", info.powerWatts)} W",
            "Normal use",
            if (info.isCharging) "+${String.format("%.2f", info.powerWatts)} W" else "-${String.format("%.2f", info.powerWatts)} W",
            if (info.isCharging) "+${String.format("%.2f", info.powerWatts)} W" else "-${String.format("%.2f", info.powerWatts)} W",
            "0.5 – 15.0 W",
            "Power indicates energy flow rate. Fast chargers provide higher wattage to fill battery quicker."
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
                        fontSize = 24.sp,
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
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Gradient scale bar with marker circle matching Screenshot 2
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val barHeight = 8.dp.toPx()
                val yCenter = size.height / 2

                // Segmented gradient bar: Orange -> Green -> Blue -> Red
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

                // White circle marker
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
                Text("3.4 V", fontSize = 11.sp, color = Color.Gray)
                Text("4.25 V", fontSize = 11.sp, color = Color.Gray)
                Text("4.5 V", fontSize = 11.sp, color = Color.Gray)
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
                    TableRow(label = "Lowest since opening the app", value = minVal)
                    Spacer(modifier = Modifier.height(12.dp))
                    TableRow(label = "Highest since opening the app", value = maxVal)
                    Spacer(modifier = Modifier.height(12.dp))
                    TableRow(label = "Typical range", value = rangeText)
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
