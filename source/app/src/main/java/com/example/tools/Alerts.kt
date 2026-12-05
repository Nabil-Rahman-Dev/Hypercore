package com.example.tools

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.core.DeviceInspector
import java.util.concurrent.TimeUnit

object Alerts {
  const val PREFS = "hypercore_prefs"
  const val KEY_ENABLED = "alerts_enabled"
  const val KEY_TEMP = "alert_temp"
  const val KEY_BATTERY = "alert_battery"
  private const val KEY_LAST = "alert_last_time"
  private const val CHANNEL_ID = "hypercore_alerts"
  private const val WORK_NAME = "hypercore_alerts_work"
  private const val MIN_GAP_MS = 30L * 60 * 1000

  fun schedule(context: Context, enabled: Boolean) {
    val wm = WorkManager.getInstance(context)
    if (enabled) {
      val req = PeriodicWorkRequestBuilder<AlertWorker>(15, TimeUnit.MINUTES).build()
      wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, req)
    } else {
      wm.cancelUniqueWork(WORK_NAME)
    }
  }

  fun check(context: Context) {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    if (!prefs.getBoolean(KEY_ENABLED, false)) return
    val maxTemp = prefs.getInt(KEY_TEMP, 42)
    val lowBattery = prefs.getInt(KEY_BATTERY, 15)
    val now = System.currentTimeMillis()
    if (now - prefs.getLong(KEY_LAST, 0L) < MIN_GAP_MS) return

    val battery = DeviceInspector.getBatteryInfo(context)
    val title: String
    val text: String
    when {
      battery.temperatureC >= maxTemp -> {
        title = "Phone is hot"
        text = "Temperature is ${battery.temperatureC}°C. Close heavy apps and let it cool down."
      }
      !battery.isCharging && battery.level <= lowBattery -> {
        title = "Low battery"
        text = "Battery is at ${battery.level}%. Please charge your phone."
      }
      else -> return
    }
    if (notify(context, title, text)) {
      prefs.edit().putLong(KEY_LAST, now).apply()
    }
  }

  private fun notify(context: Context, title: String, text: String): Boolean {
    val nm = NotificationManagerCompat.from(context)
    if (!nm.areNotificationsEnabled()) return false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(CHANNEL_ID, "HyperCore Alerts", NotificationManager.IMPORTANCE_DEFAULT)
      (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
    }
    val open = PendingIntent.getActivity(
      context, 0, Intent(context, MainActivity::class.java),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )
    val n = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.stat_sys_warning)
      .setContentTitle(title)
      .setContentText(text)
      .setStyle(NotificationCompat.BigTextStyle().bigText(text))
      .setContentIntent(open)
      .setAutoCancel(true)
      .build()
    return try {
      nm.notify(1001, n)
      true
    } catch (_: SecurityException) {
      false
    }
  }
}

class AlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
  override suspend fun doWork(): Result {
    try {
      Alerts.check(applicationContext)
    } catch (_: Exception) {
    }
    return Result.success()
  }
}
