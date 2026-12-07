package com.example.batterymanager.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.PowerInput
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.ui.theme.ChargingGreen
import com.example.batterymanager.ui.theme.DischargingOrange
import com.example.batterymanager.ui.theme.DischargingRed
import com.example.batterymanager.ui.theme.PrimaryBlue
import java.util.Locale

enum class MetricType {
    VOLTAGE, TEMPERATURE, LEVEL, POWER, STATUS, PLUGGED, HEALTH, TECHNOLOGY, CHARGE_CYCLES, ANDROID_VERSION, MANUFACTURER, MODEL
}

@Composable
fun MetricGridCard(
    info: BatteryInfo,
    useFahrenheit: Boolean,
    onMetricSelected: (MetricType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Battery",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "Tap any reading for details",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        // Row 1: Voltage, Temperature, Level
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ArcMetricItem(
                title = "Voltage",
                value = String.format(Locale.US, "%.2f V", info.voltageV),
                badge = "Normal",
                badgeColor = ChargingGreen,
                progress = 0.55f,
                onClick = { onMetricSelected(MetricType.VOLTAGE) },
                modifier = Modifier.weight(1f)
            )
            ArcMetricItem(
                title = "Temperature",
                value = if (useFahrenheit) String.format(Locale.US, "%.0f °F", info.temperatureF) else String.format(Locale.US, "%.1f °C", info.temperatureC),
                badge = "Normal",
                badgeColor = ChargingGreen,
                progress = 0.45f,
                onClick = { onMetricSelected(MetricType.TEMPERATURE) },
                modifier = Modifier.weight(1f)
            )
            ArcMetricItem(
                title = "Level",
                value = "${info.level}%",
                badge = "Good",
                badgeColor = ChargingGreen,
                progress = info.level / 100f,
                onClick = { onMetricSelected(MetricType.LEVEL) },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: Power, Status, Plugged
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ArcMetricItem(
                title = "Power",
                value = if (info.isCharging) "+${String.format(Locale.US, "%.2f", info.powerWatts)} W" else "-${String.format(Locale.US, "%.2f", info.powerWatts)} W",
                badge = "",
                badgeColor = ChargingGreen,
                progress = 0.35f,
                onClick = { onMetricSelected(MetricType.POWER) },
                modifier = Modifier.weight(1f)
            )
            IconMetricItem(
                icon = Icons.Default.PowerInput,
                iconTint = DischargingOrange,
                title = "Status",
                value = info.statusText,
                onClick = { onMetricSelected(MetricType.STATUS) },
                modifier = Modifier.weight(1f)
            )
            IconMetricItem(
                icon = Icons.Default.Power,
                iconTint = PrimaryBlue,
                title = "Plugged",
                value = info.pluggedSourceText,
                onClick = { onMetricSelected(MetricType.PLUGGED) },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: Health, Technology, Charge Cycles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconMetricItem(
                icon = Icons.Default.Favorite,
                iconTint = DischargingRed,
                title = "Health",
                value = "${info.healthPercentage}% ${info.health}",
                valueColor = ChargingGreen,
                onClick = { onMetricSelected(MetricType.HEALTH) },
                modifier = Modifier.weight(1f)
            )
            IconMetricItem(
                icon = Icons.Default.Memory,
                iconTint = PrimaryBlue,
                title = "Technology",
                value = info.technology,
                onClick = { onMetricSelected(MetricType.TECHNOLOGY) },
                modifier = Modifier.weight(1f)
            )
            IconMetricItem(
                icon = Icons.Default.Refresh,
                iconTint = PrimaryBlue,
                title = "Charge cycles",
                value = "${info.chargeCycles}",
                onClick = { onMetricSelected(MetricType.CHARGE_CYCLES) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Device Info Section
        Text(
            text = "Device",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconMetricItem(
                icon = Icons.Default.Android,
                iconTint = ChargingGreen,
                title = "Android version",
                value = info.androidVersion,
                onClick = { onMetricSelected(MetricType.ANDROID_VERSION) },
                modifier = Modifier.weight(1f)
            )
            IconMetricItem(
                icon = Icons.Default.Domain,
                iconTint = PrimaryBlue,
                title = "Manufacturer",
                value = info.deviceManufacturer,
                onClick = { onMetricSelected(MetricType.MANUFACTURER) },
                modifier = Modifier.weight(1f)
            )
            IconMetricItem(
                icon = Icons.Default.Smartphone,
                iconTint = PrimaryBlue,
                title = "Model",
                value = info.deviceModel,
                onClick = { onMetricSelected(MetricType.MODEL) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ArcMetricItem(
    title: String,
    value: String,
    badge: String,
    badgeColor: androidx.compose.ui.graphics.Color,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MiniArcGauge(progress = progress, gaugeWidth = 60.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (badge.isNotEmpty()) {
                Text(
                    text = badge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
            }
        }
    }
}

@Composable
private fun IconMetricItem(
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}
