package com.example.batterymanager.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.ui.theme.ChargingCyan
import com.example.batterymanager.ui.theme.ChargingGreen
import com.example.batterymanager.ui.theme.DischargingOrange
import com.example.batterymanager.ui.theme.PrimaryBlue

@Composable
fun QuickStatsGrid(
    info: BatteryInfo,
    useFahrenheit: Boolean,
    modifier: Modifier = Modifier
) {
    val tempString = if (useFahrenheit) {
        String.format("%.1f °F", info.temperatureF)
    } else {
        String.format("%.1f °C", info.temperatureC)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = Icons.Default.ElectricMeter,
                iconTint = PrimaryBlue,
                title = "Voltage",
                value = String.format("%.2f V", info.voltageV),
                subtitle = "${info.voltageMv} mV",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Default.Thermostat,
                iconTint = DischargingOrange,
                title = "Temperature",
                value = tempString,
                subtitle = if (useFahrenheit) "${info.temperatureC}°C" else "${info.temperatureF}°F",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = Icons.Default.Favorite,
                iconTint = ChargingGreen,
                title = "Health",
                value = info.health,
                subtitle = "Battery Condition",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Default.Memory,
                iconTint = ChargingCyan,
                title = "Technology",
                value = info.technology,
                subtitle = if (info.chargeCounterMah > 0) "${info.chargeCounterMah} mAh" else "Standard Tech",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = Icons.Default.Speed,
                iconTint = PrimaryBlue,
                title = "Min Recorded",
                value = "${info.minCurrentMa} mA",
                subtitle = "Lowest Current",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Default.Thunderstorm,
                iconTint = ChargingGreen,
                title = "Max Recorded",
                value = "${info.maxCurrentMa} mA",
                subtitle = "Peak Current",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}
