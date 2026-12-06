package com.example.batterymanager.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.batterymanager.MainActivity
import com.example.batterymanager.R
import com.example.batterymanager.data.BatteryMonitor
import com.example.batterymanager.widget.BatteryWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

class BatteryService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private lateinit var batteryMonitor: BatteryMonitor

    companion object {
        const val CHANNEL_ID = "battery_meter_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"

        private val _isRunning = MutableStateFlow(value = false)
        val isRunning = _isRunning.asStateFlow()

        fun startService(context: Context) {
            val intent = Intent(context, BatteryService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, BatteryService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        batteryMonitor = BatteryMonitor(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelfService()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                startForegroundWithNotification()
                startMonitoringLoop()
            }
            else -> {
                startForegroundWithNotification()
                startMonitoringLoop()
            }
        }
        return START_STICKY
    }

    private fun startForegroundWithNotification() {
        _isRunning.value = true
        val notification = buildNotification("Measuring battery data...", "Starting monitor...")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startMonitoringLoop() {
        serviceScope.launch {
            var minMa = 0
            var maxMa = 0

            while (isActive) {
                val info = batteryMonitor.getBatteryInfo(minMa, maxMa)
                minMa = info.minCurrentMa
                maxMa = info.maxCurrentMa

                val title = if (info.isCharging) {
                    "⚡ +${info.currentNowMa} mA • ${info.level}% (${String.format(Locale.US, "%.1f", info.powerWatts)} W)"
                } else {
                    "🔋 ${info.currentNowMa} mA • ${info.level}%"
                }

                val content = "Status: ${info.statusText} • ${info.voltageV}V • ${info.temperatureC}°C • Health: ${info.health}"

                val updatedNotification = buildNotification(title, content)
                val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(NOTIFICATION_ID, updatedNotification)

                // Dynamically update home screen widget every tick
                BatteryWidgetProvider.updateAllWidgets(this@BatteryService)

                delay(1000)
            }
        }
    }

    private fun buildNotification(title: String, content: String): android.app.Notification {
        val openAppIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, BatteryService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setOnlyAlertOnce(true)
            .addAction(R.drawable.ic_launcher_foreground, "Stop Service", stopPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Charge Meter Monitor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows real-time battery current, voltage, temperature, and charging status in notification bar."
                setShowBadge(false)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun stopSelfService() {
        _isRunning.value = false
        serviceJob.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        _isRunning.value = false
        serviceJob.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
