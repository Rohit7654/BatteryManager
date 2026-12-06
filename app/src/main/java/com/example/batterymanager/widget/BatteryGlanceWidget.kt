package com.example.batterymanager.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.batterymanager.MainActivity
import com.example.batterymanager.data.BatteryInfo
import com.example.batterymanager.data.BatteryMonitor
import java.util.Locale

class BatteryGlanceWidget : GlanceAppWidget() {

    companion object {
        private val SMALL_SQUARE = DpSize(120.dp, 120.dp)
        private val HORIZONTAL_RECT = DpSize(220.dp, 120.dp)
        private val LARGE_SQUARE = DpSize(300.dp, 220.dp)

        private val chargingColor = androidx.compose.ui.graphics.Color(0xFF10B981)
        private val dischargingColor = androidx.compose.ui.graphics.Color(0xFFEF4444)
    }

    override val sizeMode = SizeMode.Responsive(
        setOf(SMALL_SQUARE, HORIZONTAL_RECT, LARGE_SQUARE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                val ctx = LocalContext.current
                val batteryMonitor = BatteryMonitor(ctx)
                val info = batteryMonitor.getBatteryInfo()

                val size = LocalSize.current

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.surface)
                        .padding(12.dp)
                        .clickable(actionStartActivity<MainActivity>())
                ) {
                    when {
                        size.width < 180.dp -> CompactWidgetContent(info)
                        size.width < 260.dp -> MediumWidgetContent(info)
                        else -> LargeWidgetContent(info)
                    }
                }
            }
        }
    }

    @Composable
    private fun CompactWidgetContent(info: BatteryInfo) {
        val statusColor = if (info.isCharging) chargingColor else dischargingColor

        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
        ) {
            Text(
                text = String.format(Locale.US, "%.2f%%", info.preciseLevel),
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlanceTheme.colors.onSurface
                )
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = if (info.isCharging) "+${info.currentNowMa} mA" else "${info.currentNowMa} mA",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorProvider(day = statusColor, night = statusColor)
                )
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Button(
                text = "↺ Refresh",
                onClick = actionRunCallback<RefreshWidgetAction>()
            )
        }
    }

    @Composable
    private fun MediumWidgetContent(info: BatteryInfo) {
        val statusColor = if (info.isCharging) chargingColor else dischargingColor

        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            // Top Header: Percentage on Left, Status + Tap-To-Refresh on Right
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "%.2f%%", info.preciseLevel),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlanceTheme.colors.onSurface
                    )
                )

                Spacer(modifier = GlanceModifier.defaultWeight())

                Text(
                    text = if (info.isCharging) "⚡ Charging" else "🔋 Discharging",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorProvider(day = statusColor, night = statusColor)
                    )
                )

                Spacer(modifier = GlanceModifier.width(8.dp))

                Text(
                    text = "↺",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlanceTheme.colors.primary
                    ),
                    modifier = GlanceModifier.clickable(actionRunCallback<RefreshWidgetAction>())
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Center Readings Row
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                val gaugeBitmap = drawWidgetGaugeBitmap(info.level, info.isCharging)
                Image(
                    provider = ImageProvider(gaugeBitmap),
                    contentDescription = "Battery Gauge",
                    modifier = GlanceModifier.size(60.dp)
                )

                Spacer(modifier = GlanceModifier.width(12.dp))

                Column {
                    Text(
                        text = if (info.isCharging) "+${info.currentNowMa} mA" else "${info.currentNowMa} mA",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorProvider(day = statusColor, night = statusColor)
                        )
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f W", info.powerWatts),
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = GlanceTheme.colors.secondary
                        )
                    )
                }
            }
        }
    }

    @Composable
    private fun LargeWidgetContent(info: BatteryInfo) {
        val statusColor = if (info.isCharging) chargingColor else dischargingColor

        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            // Top Header: Level % on Left, Status & Refresh on Right
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "%.2f%%", info.preciseLevel),
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlanceTheme.colors.onSurface
                    )
                )

                Spacer(modifier = GlanceModifier.defaultWeight())

                Text(
                    text = if (info.isCharging) "⚡ Charging" else "🔋 Discharging",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorProvider(day = statusColor, night = statusColor)
                    )
                )

                Spacer(modifier = GlanceModifier.width(12.dp))

                Text(
                    text = "↺ Refresh",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlanceTheme.colors.primary
                    ),
                    modifier = GlanceModifier.clickable(actionRunCallback<RefreshWidgetAction>())
                )
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Center Gauge & Readout
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                val gaugeBitmap = drawWidgetGaugeBitmap(info.level, info.isCharging)
                Image(
                    provider = ImageProvider(gaugeBitmap),
                    contentDescription = "Battery Gauge",
                    modifier = GlanceModifier.size(80.dp)
                )

                Spacer(modifier = GlanceModifier.width(16.dp))

                Column {
                    Text(
                        text = if (info.isCharging) "+${info.currentNowMa} mA" else "${info.currentNowMa} mA",
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorProvider(day = statusColor, night = statusColor)
                        )
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f W", info.powerWatts),
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = GlanceTheme.colors.secondary
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(12.dp))

            // Bottom Details Row: Source & Average
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Source",
                        style = TextStyle(fontSize = 11.sp, color = GlanceTheme.colors.secondary)
                    )
                    Text(
                        text = info.pluggedSourceText,
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlanceTheme.colors.onSurface)
                    )
                }

                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Average",
                        style = TextStyle(fontSize = 11.sp, color = GlanceTheme.colors.secondary)
                    )
                    Text(
                        text = "${info.currentAvgMa} mA",
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlanceTheme.colors.onSurface)
                    )
                }
            }
        }
    }

    private fun drawWidgetGaugeBitmap(levelPct: Int, isCharging: Boolean): Bitmap {
        val width = 200
        val height = 200
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val strokeWidth = 20f
        val diameter = width.toFloat() - strokeWidth - 12f
        val rect = RectF(
            (width - diameter) / 2f,
            (height - diameter) / 2f,
            (width + diameter) / 2f,
            (height + diameter) / 2f
        )

        // Track Paint
        val trackPaint = Paint().apply {
            color = Color.parseColor("#374151")
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        // Progress Arc Paint
        val progressColor = if (isCharging) Color.parseColor("#10B981") else Color.parseColor("#EF4444")
        val progressPaint = Paint().apply {
            color = progressColor
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val startAngle = 140f
        val totalSweep = 260f
        val activeSweep = (levelPct / 100f) * totalSweep

        canvas.drawArc(rect, startAngle, totalSweep, false, trackPaint)
        canvas.drawArc(rect, startAngle, activeSweep, false, progressPaint)

        return bitmap
    }
}
