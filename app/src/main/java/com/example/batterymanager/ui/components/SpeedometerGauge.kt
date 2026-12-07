package com.example.batterymanager.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.ui.theme.BatteryManagerTheme
import com.example.batterymanager.ui.theme.ChargingGreen
import com.example.batterymanager.ui.theme.DischargingRed
import com.example.batterymanager.ui.theme.PrimaryBlue
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpeedometerGaugeCard(
    info: BatteryInfo,
    modifier: Modifier = Modifier
) {
    // Current mA scale: -1500 mA (180 deg) to +1500 mA (360 deg)
    val currentClamped = info.currentNowMa.coerceIn(-1500, 1500)
    val targetAngle = 180f + ((currentClamped + 1500f) / 3000f) * 180f

    val animatedNeedleAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "needleAngle"
    )

    val levelAccentColor = if (info.isCharging) ChargingGreen else DischargingRed

    val usageStatusText = when {
        info.isCharging -> "Charging"
        abs(info.currentNowMa) < 150 -> "Light use"
        abs(info.currentNowMa) < 600 -> "Moderate use"
        else -> "Heavy use"
    }

    val usageStatusColor = when {
        info.isCharging -> ChargingGreen
        abs(info.currentNowMa) < 150 -> ChargingGreen
        abs(info.currentNowMa) < 600 -> Color(0xFFF59E0B)
        else -> DischargingRed
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF161F2E)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row: Battery level with dynamic color decimal + share icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val integerPart = info.preciseLevel.toInt()
                    val decimalVal = (((info.preciseLevel - integerPart) * 100).toInt()).coerceIn(0, 99)
                    val decimalText = String.format(Locale.US, ".%02d%%", decimalVal)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BatteryStd,
                            contentDescription = null,
                            tint = levelAccentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$integerPart",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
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
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }

                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Speedometer Canvas Dial Container (70% scaled down size)
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
            ) {
                val dischargingColor = Color(0xFF8B1E1E)
                val chargingColor = Color(0xFF0F6E38)

                Canvas(modifier = Modifier.size(220.dp, 125.dp)) {
                    val strokeWidth = 26.dp.toPx()
                    val width = size.width
                    val height = size.height * 1.85f
                    val arcSize = Size(width - strokeWidth, height - strokeWidth)
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    val center = Offset(width / 2, height / 2.05f)

                    // Soft Radial Glow Backlight Behind Charge Meter
                    val glowBrush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            usageStatusColor.copy(alpha = 0.25f),
                            usageStatusColor.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = width / 1.3f
                    )
                    drawCircle(brush = glowBrush, radius = width / 1.3f, center = center)

                    // Metallic Outer Dial Ring Accent
                    drawArc(
                        color = Color(0xFF334155),
                        startAngle = 178f,
                        sweepAngle = 184f,
                        useCenter = false,
                        topLeft = Offset(strokeWidth / 2 - 3.dp.toPx(), strokeWidth / 2 - 3.dp.toPx()),
                        size = Size(arcSize.width + 6.dp.toPx(), arcSize.height + 6.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    // 1. Draw Solid Color Arcs (Discharging Red & Charging Green)
                    drawArc(
                        color = dischargingColor,
                        startAngle = 180f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    drawArc(
                        color = chargingColor,
                        startAngle = 270f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    // 2. Inner Radial Tick Lines
                    val innerRadius = (width - strokeWidth * 2) / 2f
                    val tickLengthMajor = 9.dp.toPx()
                    val tickLengthMinor = 4.dp.toPx()

                    for (deg in 180..360 step 5) {
                        val rad = Math.toRadians(deg.toDouble())
                        val isMajor = deg % 30 == 0
                        val isSemiMajor = deg % 15 == 0 && !isMajor
                        val len = if (isMajor) tickLengthMajor else if (isSemiMajor) tickLengthMajor * 0.7f else tickLengthMinor

                        val startX = center.x + (innerRadius * cos(rad)).toFloat()
                        val startY = center.y + (innerRadius * sin(rad)).toFloat()
                        val endX = center.x + ((innerRadius - len) * cos(rad)).toFloat()
                        val endY = center.y + ((innerRadius - len) * sin(rad)).toFloat()

                        drawLine(
                            color = Color.White.copy(alpha = if (isMajor) 0.65f else 0.35f),
                            start = Offset(startX, startY),
                            end = Offset(endX, endY),
                            strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx()
                        )
                    }

                    // 3. Radial Text Labels (-1k, -500, 0, 500, 1k)
                    val textPaint = Paint().apply {
                        color = android.graphics.Color.argb(180, 255, 255, 255)
                        textSize = 9.sp.toPx()
                        textAlign = Paint.Align.CENTER
                        isAntiAlias = true
                    }

                    val labelRadius = innerRadius - 16.dp.toPx()
                    val labels = listOf(
                        Pair(210f, "-1k"),
                        Pair(240f, "-500"),
                        Pair(270f, "0"),
                        Pair(300f, "500"),
                        Pair(330f, "1k")
                    )

                    for ((angle, text) in labels) {
                        val rad = Math.toRadians(angle.toDouble())
                        val lx = center.x + (labelRadius * cos(rad)).toFloat()
                        val ly = center.y + (labelRadius * sin(rad)).toFloat() + 3.dp.toPx()
                        drawContext.canvas.nativeCanvas.drawText(text, lx, ly, textPaint)
                    }

                    // 4. Draw Needle Pointer
                    val needleRad = Math.toRadians(animatedNeedleAngle.toDouble())
                    val needleLength = innerRadius + 10.dp.toPx()

                    val needleEnd = Offset(
                        x = center.x + (needleLength * cos(needleRad)).toFloat(),
                        y = center.y + (needleLength * sin(needleRad)).toFloat()
                    )

                    // Needle shaft line
                    drawLine(
                        color = Color.White,
                        start = center,
                        end = needleEnd,
                        strokeWidth = 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Outer & Inner Pivot Circles
                    drawCircle(
                        color = Color.White,
                        radius = 7.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFF161F2E),
                        radius = 4.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = center
                    )
                }

                // Discharging & Charging text on side
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 85.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Discharging",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444),
                            modifier = Modifier.padding(start = 18.dp)
                        )
                        Text(
                            text = "Charging",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.padding(end = 18.dp)
                        )
                    }
                }

                // Center Status Pill & Big mA Readout
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 112.dp)
                ) {
                    // Usage Pill Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(usageStatusColor.copy(alpha = 0.2f), shape = CircleShape)
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = usageStatusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = usageStatusColor
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Big Current mA text
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${info.currentNowMa}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "mA",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sub-row status buttons (Measuring & Clock)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(Color(0xFF3F1D24), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Measuring...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${info.statusText} ${String.format(Locale.US, "%.1f", info.powerWatts)} W",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(Color(0xFF1E293B), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (info.isCharging) "Estimated Time to Full Charge" else "Estimated Time to Empty",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = info.estimatedTimeText,
                            fontSize = 10.sp,
                            color = if (info.isCharging) ChargingGreen else Color(0xFFEF4444)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Lifetime max/min row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    Text(
                        text = "Lifetime max ",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${info.maxCurrentMa} mA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Row {
                    Text(
                        text = "Lifetime min ",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${info.minCurrentMa} mA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SpeedometerGaugeCardPreview() {
    BatteryManagerTheme {
        SpeedometerGaugeCard(
            info = BatteryInfo(
                level = 78,
                preciseLevel = 78.48f,
                isCharging = false,
                currentNowMa = -7,
                minCurrentMa = -901,
                maxCurrentMa = -75
            )
        )
    }
}
