package com.example.batterymanager.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ChargeGaugeMeter(
    currentMa: Int,
    maxRangeMa: Float = 1000f,
    modifier: Modifier = Modifier
) {
    val cardBackground = Color(0xFF161922)
    val dischargeArcColor = Color(0xFF7A2828)
    val chargeArcColor = Color(0xFF1A5E2A)
    val labelMutedColor = Color(0xFF9EA3AE)

    // Map current (-maxRangeMa..+maxRangeMa) to needle rotation (-90f..+90f)
    val clampedMa = currentMa.toFloat().coerceIn(-maxRangeMa, maxRangeMa)
    val targetAngle = (clampedMa / maxRangeMa) * 90f

    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "needle_rotation"
    )

    val textMeasurer = rememberTextMeasurer()

    val statusText = when {
        currentMa > 500 -> "Fast charging"
        currentMa > 0 -> "Charging"
        currentMa > -200 -> "Light use"
        else -> "Heavy use"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                val strokeWidth = 34.dp.toPx()
                val pivotX = size.width / 2f
                val pivotY = size.height - 16.dp.toPx()

                val maxRadiusX = (size.width / 2f) - strokeWidth / 2f - 8.dp.toPx()
                val maxRadiusY = pivotY - strokeWidth / 2f - 8.dp.toPx()
                val radius = min(maxRadiusX, maxRadiusY)

                val arcTopLeft = Offset(pivotX - radius, pivotY - radius)
                val arcSize = Size(radius * 2f, radius * 2f)

                // 1. Left half: Discharging arc (180 deg to 270 deg)
                drawArc(
                    color = dischargeArcColor,
                    startAngle = 180f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )

                // 2. Right half: Charging arc (270 deg to 360 deg)
                drawArc(
                    color = chargeArcColor,
                    startAngle = 270f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )

                // 3. Tick marks and scale labels inside the arc
                val innerArcRadius = radius - strokeWidth / 2f
                val totalSteps = 20
                val majorLabels = mapOf(
                    0 to "-1k",
                    5 to "-500",
                    10 to "0",
                    15 to "500",
                    20 to "1k"
                )

                for (i in 0..totalSteps) {
                    val isMajor = i % 5 == 0
                    val angleDeg = 180.0 + (i * (180.0 / totalSteps))
                    val angleRad = Math.toRadians(angleDeg)

                    val tickOuter = innerArcRadius - 4.dp.toPx()
                    val tickLength = if (isMajor) 12.dp.toPx() else 6.dp.toPx()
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
                        color = if (isMajor) Color(0xFFB0B5C0) else Color(0xFF5A606E),
                        start = start,
                        end = end,
                        strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx()
                    )

                    majorLabels[i]?.let { label ->
                        val textLayout = textMeasurer.measure(
                            text = label,
                            style = TextStyle(color = labelMutedColor, fontSize = 12.sp)
                        )
                        val labelRadius = tickInner - 18.dp.toPx()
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

                // 4. Tapered white needle rotated around the bottom-center pivot
                val needleTipY = pivotY - (radius + strokeWidth / 2f) + 2.dp.toPx()
                val needlePath = Path().apply {
                    moveTo(pivotX - 3.5.dp.toPx(), pivotY)
                    lineTo(pivotX - 1.2.dp.toPx(), needleTipY)
                    lineTo(pivotX + 1.2.dp.toPx(), needleTipY)
                    lineTo(pivotX + 3.5.dp.toPx(), pivotY)
                    close()
                }

                rotate(degrees = animatedAngle, pivot = Offset(pivotX, pivotY)) {
                    drawPath(path = needlePath, color = Color.White)
                }

                // 5. Hollow-ring pivot hub
                drawCircle(
                    color = Color.White,
                    radius = 10.dp.toPx(),
                    center = Offset(pivotX, pivotY)
                )
                drawCircle(
                    color = cardBackground,
                    radius = 5.dp.toPx(),
                    center = Offset(pivotX, pivotY)
                )
            }

            // 6. Status row: Discharging | Badge | Charging
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Discharging",
                    color = if (currentMa < 0) Color(0xFFEF5350) else labelMutedColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFF1E3A2A),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = Color(0xFF66BB6A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "Charging",
                    color = if (currentMa > 0) Color(0xFF66BB6A) else labelMutedColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 7. Large live mA readout
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$currentMa",
                    color = Color.White,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "mA",
                    color = labelMutedColor,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1015)
@Composable
private fun ChargeGaugeMeterPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        ChargeGaugeMeter(currentMa = -7)
    }
}