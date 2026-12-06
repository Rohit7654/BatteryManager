package com.example.batterymanager.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.batterymanager.ui.theme.ChargingCyan
import com.example.batterymanager.ui.theme.ChargingGreen
import com.example.batterymanager.ui.theme.DischargingOrange
import com.example.batterymanager.ui.theme.DischargingRed
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MiniArcGauge(
    progress: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier,
    gaugeWidth: Dp = 60.dp
) {
    val gaugeHeight = gaugeWidth / 1.8f

    Canvas(
        modifier = modifier
            .width(gaugeWidth)
            .height(gaugeHeight)
    ) {
        val strokeWidth = 7.dp.toPx()
        val startAngle = 180f
        val totalSweep = 180f

        val w = size.width
        val diameter = w - strokeWidth
        val arcSize = Size(diameter, diameter)
        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
        val center = Offset(w / 2, w / 2)

        // Segment 1: Yellow/Orange (180° - 225°)
        drawArc(
            color = DischargingOrange,
            startAngle = 180f,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        // Segment 2: Green (225° - 270°)
        drawArc(
            color = ChargingGreen,
            startAngle = 225f,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        // Segment 3: Cyan/Blue (270° - 315°)
        drawArc(
            color = ChargingCyan,
            startAngle = 270f,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        // Segment 4: Red (315° - 360°)
        drawArc(
            color = DischargingRed,
            startAngle = 315f,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        // Needle Calculation
        val clampedProgress = progress.coerceIn(0f, 1f)
        val needleAngleRad = Math.toRadians((startAngle + clampedProgress * totalSweep).toDouble())
        val needleLength = (diameter / 2f) * 0.75f

        val needleEnd = Offset(
            x = center.x + (needleLength * cos(needleAngleRad)).toFloat(),
            y = center.y + (needleLength * sin(needleAngleRad)).toFloat()
        )

        // Draw Needle line & Center pivot dot
        drawLine(
            color = Color.White,
            start = center,
            end = needleEnd,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White,
            radius = 3.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color(0xFF161F2E),
            radius = 1.5.dp.toPx(),
            center = center
        )
    }
}
