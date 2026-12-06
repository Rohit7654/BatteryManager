package com.example.batterymanager.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.widget.RemoteViews
import com.example.batterymanager.MainActivity
import com.example.batterymanager.R
import com.example.batterymanager.data.BatteryMonitor
import java.util.Locale

class BatteryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            action == ACTION_REFRESH_WIDGET ||
            action == Intent.ACTION_BATTERY_CHANGED ||
            action == Intent.ACTION_POWER_CONNECTED ||
            action == Intent.ACTION_POWER_DISCONNECTED ||
            action == Intent.ACTION_BOOT_COMPLETED
        ) {
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.batterymanager.ACTION_REFRESH_WIDGET"

        fun updateAllWidgets(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val componentName = ComponentName(context, BatteryWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
                for (appWidgetId in appWidgetIds) {
                    updateAppWidget(context, appWidgetManager, appWidgetId)
                }
            } catch (_: Exception) { }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val batteryMonitor = BatteryMonitor(context)
            val info = batteryMonitor.getBatteryInfo()

            val isDarkTheme = (context.resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

            val views = RemoteViews(context.packageName, R.layout.widget_battery)

            // Status chip: Show ONLY Charging or Discharging
            val statusChipText = if (info.isCharging) "⚡ Charging" else "🔋 Discharging"
            val statusColor = if (info.isCharging) Color.parseColor("#10B981") else Color.parseColor("#EF4444")

            views.setTextViewText(R.id.widget_status_chip, statusChipText)
            views.setTextColor(R.id.widget_status_chip, statusColor)

            // Current mA readout
            val currentText = if (info.isCharging && info.currentNowMa > 0) {
                "+${info.currentNowMa} mA"
            } else {
                "${info.currentNowMa} mA"
            }
            views.setTextViewText(R.id.widget_current, currentText)
            views.setTextColor(R.id.widget_current, statusColor)

            // Level %, Power W, Source, Average
            val levelText = String.format(Locale.US, "%.2f%%", info.preciseLevel)
            views.setTextViewText(R.id.widget_level, levelText)
            views.setTextViewText(R.id.widget_power, String.format(Locale.US, "%.1f W", info.powerWatts))
            views.setTextViewText(R.id.widget_source, info.pluggedSourceText)
            views.setTextViewText(R.id.widget_avg, "${info.currentAvgMa} mA")

            // Render Circular Gauge Arc Bitmap
            val gaugeBitmap = drawWidgetArcGauge(
                levelPct = info.level,
                isCharging = info.isCharging,
                isDarkTheme = isDarkTheme
            )
            views.setImageViewBitmap(R.id.widget_gauge_image, gaugeBitmap)

            // Click to open main app
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun drawWidgetArcGauge(
            levelPct: Int,
            isCharging: Boolean,
            isDarkTheme: Boolean
        ): Bitmap {
            val width = 300
            val height = 200
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val strokeWidth = 22f
            val diameter = width.toFloat() - strokeWidth - 16f
            val rect = RectF(
                (width - diameter) / 2f,
                (strokeWidth / 2f) + 12f,
                (width + diameter) / 2f,
                (strokeWidth / 2f) + 12f + diameter
            )

            // Track Paint
            val trackColor = if (isDarkTheme) Color.parseColor("#374151") else Color.parseColor("#E2E8F0")
            val trackPaint = Paint().apply {
                color = trackColor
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

            val startAngle = 150f
            val totalSweep = 240f
            val activeSweep = (levelPct / 100f) * totalSweep

            // Draw Background Track Arc
            canvas.drawArc(rect, startAngle, totalSweep, false, trackPaint)

            // Draw Active Progress Arc
            canvas.drawArc(rect, startAngle, activeSweep, false, progressPaint)

            return bitmap
        }
    }
}
