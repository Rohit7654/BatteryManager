package com.example.batterymanager.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.ui.theme.BatteryManagerTheme
import com.example.batterymanager.ui.theme.ChargingGreen
import com.example.batterymanager.ui.theme.DischargingOrange
import com.example.batterymanager.ui.theme.DischargingRed
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ChargingGaugeCard(
    info: BatteryInfo,
    modifier: Modifier = Modifier,
    onResetStats: () -> Unit = {}
) {
    val isCharging = info.isCharging
    val currentMa = info.currentNowMa

    val statusColor by animateColorAsState(
        targetValue = when {
            isCharging -> ChargingGreen
            info.level <= 15 -> DischargingRed
            else -> DischargingOrange
        },
        label = "statusColor"
    )

    val levelAccentColor = if (isCharging) ChargingGreen else DischargingRed

    // Auto-scale range so fast chargers do not pin the needle at 1k
    val maxRangeMa = when {
        abs(currentMa) <= 1000 -> 1000f
        abs(currentMa) <= 2000 -> 2000f
        abs(currentMa) <= 3000 -> 3000f
        else -> 5000f
    }

    // Map -maxRangeMa..+maxRangeMa to -90deg..+90deg
    val clampedMa = currentMa.toFloat().coerceIn(-maxRangeMa, maxRangeMa)
    val targetAngle = (clampedMa / maxRangeMa) * 90f

    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "needleAngle"
    )

    val cardColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedColor = onSurface.copy(alpha = 0.65f)
    val dischargeArcColor = Color(0xFF7A2828)
    val chargeArcColor = Color(0xFF1A5E2A)
    val textMeasurer = rememberTextMeasurer()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top header: Battery percentage with dynamic color decimal + Wattage on right
            val integerPart = info.preciseLevel.toInt()
            val decimalVal = (((info.preciseLevel - integerPart) * 100).toInt()).coerceIn(0, 99)
            val decimalText = String.format(Locale.US, ".%02d%%", decimalVal)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCharging) Icons.Default.Bolt else Icons.Default.BatteryStd,
                            contentDescription = null,
                            tint = levelAccentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$integerPart",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                        Text(
                            text = decimalText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = levelAccentColor
                        )
                    }
                    Text(
                        text = "Battery",
                        fontSize = 10.sp,
                        color = mutedColor
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = String.format(Locale.US, "%.1f W", info.powerWatts),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = onSurface
                    )
                    Text(
                        text = info.statusText,
                        fontSize = 10.sp,
                        color = mutedColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Semi-circular Discharging / Charging Needle Gauge (70% scaled down size)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val strokeWidth = 22.dp.toPx()
                val pivotX = size.width / 2f
                val pivotY = size.height - 10.dp.toPx()

                val maxRadiusX = (size.width / 2f) - strokeWidth / 2f - 6.dp.toPx()
                val maxRadiusY = pivotY - strokeWidth / 2f - 6.dp.toPx()
                val radius = min(maxRadiusX, maxRadiusY)

                val arcTopLeft = Offset(pivotX - radius, pivotY - radius)
                val arcSize = Size(radius * 2f, radius * 2f)

                // Left half: Discharging (red)
                drawArc(
                    color = dischargeArcColor,
                    startAngle = 180f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )

                // Right half: Charging (green)
                drawArc(
                    color = chargeArcColor,
                    startAngle = 270f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )

                // Tick marks and scale labels
                val innerArcRadius = radius - strokeWidth / 2f
                val totalSteps = 20
                val majorLabels = mapOf(
                    0 to formatScaleLabel(-maxRangeMa),
                    5 to formatScaleLabel(-maxRangeMa / 2f),
                    10 to "0",
                    15 to formatScaleLabel(maxRangeMa / 2f),
                    20 to formatScaleLabel(maxRangeMa)
                )

                for (i in 0..totalSteps) {
                    val isMajor = i % 5 == 0
                    val angleDeg = 180.0 + (i * (180.0 / totalSteps))
                    val angleRad = Math.toRadians(angleDeg)

                    val tickOuter = innerArcRadius - 3.dp.toPx()
                    val tickLength = if (isMajor) 9.dp.toPx() else 4.dp.toPx()
                    val tickInner = tickOuter - tickLength

                    val start = Offset(
                        x = pivotX + (tickOuter * cos(angleRad)).toFloat(),
                        y = pivotY + (tickOuter * sin(angleRad)).toFloat()
                    )
                    val end = Offset(
                        x = pivotX + (tickInner * cos(angleRad)).toFloat(),
                        y = pivotY + (tickInner * sin(angleRad)).toFloat()
                    )

                    drawLine(
                        color = if (isMajor) onSurface.copy(alpha = 0.7f) else onSurface.copy(alpha = 0.3f),
                        start = start,
                        end = end,
                        strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx()
                    )

                    majorLabels[i]?.let { label ->
                        val textLayout = textMeasurer.measure(
                            text = label,
                            style = TextStyle(color = mutedColor, fontSize = 9.sp)
                        )
                        val labelRadius = tickInner - 12.dp.toPx()
                        val labelX = pivotX + (labelRadius * cos(angleRad)).toFloat()
                        val labelY = pivotY + (labelRadius * sin(angleRad)).toFloat()

                        drawText(
                            textLayoutResult = textLayout,
                            topLeft = Offset(
                                x = labelX - textLayout.size.width / 2f,
                                y = labelY - textLayout.size.height / 2f
                            )
                        )
                    }
                }

                // Needle & Pivot Hub
                val needleLength = radius - strokeWidth / 2f - 4.dp.toPx()
                rotate(degrees = animatedAngle, pivot = Offset(pivotX, pivotY)) {
                    val path = Path().apply {
                        moveTo(pivotX - 4.dp.toPx(), pivotY)
                        lineTo(pivotX, pivotY - needleLength)
                        lineTo(pivotX + 4.dp.toPx(), pivotY)
                        close()
                    }
                    drawPath(path = path, color = Color.White)
                }

                // Pivot Hub
                drawCircle(color = cardColor, radius = 7.dp.toPx(), center = Offset(pivotX, pivotY))
                drawCircle(color = statusColor, radius = 4.dp.toPx(), center = Offset(pivotX, pivotY))
                drawCircle(color = Color.White, radius = 1.5.dp.toPx(), center = Offset(pivotX, pivotY))
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main mA readout
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isCharging && currentMa > 0) "+$currentMa" else "$currentMa",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "mA",
                    fontSize = 14.sp,
                    color = mutedColor,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Lifetime min & max row (Corrected values mapping: maxCurrentMa for Max, minCurrentMa for Min)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row {
                        Text(
                            text = "Lifetime max ",
                            fontSize = 11.sp,
                            color = onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${info.maxCurrentMa} mA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                    }
                    Row {
                        Text(
                            text = "Lifetime min  ",
                            fontSize = 11.sp,
                            color = onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${info.minCurrentMa} mA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                    }
                }

                Text(
                    text = "Reset",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onResetStats() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Subtle divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(onSurface.copy(alpha = 0.1f))
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Plugged source & average current details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickDetailBadge(label = "Source", value = info.pluggedSourceText)
                QuickDetailBadge(label = "Average", value = "${info.currentAvgMa} mA")
            }
        }
    }
}

private fun formatScaleLabel(value: Float): String {
    if (value == 0f) return "0"
    val sign = if (value < 0f) "-" else ""
    val absVal = abs(value)
    return if (absVal >= 1000f) {
        val k = absVal / 1000f
        if (k % 1f == 0f) "${sign}${k.toInt()}k" else "${sign}${k}k"
    } else {
        "${sign}${absVal.toInt()}"
    }
}

@Composable
private fun QuickDetailBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChargingGaugeCardPreview() {
    BatteryManagerTheme {
        ChargingGaugeCard(
            info = BatteryInfo(
                level = 78,
                preciseLevel = 78.48f,
                isCharging = false,
                chargePlug = 0,
                statusText = "Discharging",
                currentNowMa = -7,
                currentAvgMa = -120,
                voltageMv = 4050,
                temperatureC = 30.5f,
                health = "Good",
                technology = "Li-ion",
                minCurrentMa = -901,
                maxCurrentMa = -75
            ),
            onResetStats = {}
        )
    }
}
