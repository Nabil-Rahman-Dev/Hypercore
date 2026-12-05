package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.core.DeviceInspector

class StatsWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
    for (id in appWidgetIds) {
      appWidgetManager.updateAppWidget(id, buildViews(context))
    }
  }

  companion object {
    fun updateAll(context: Context) {
      try {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, StatsWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val views = buildViews(context)
        for (id in ids) mgr.updateAppWidget(id, views)
      } catch (_: Exception) {
      }
    }

    private fun buildViews(context: Context): RemoteViews {
      val views = RemoteViews(context.packageName, R.layout.widget_stats)
      try {
        val ram = DeviceInspector.getRamInfo(context)
        val bat = DeviceInspector.getBatteryInfo(context)
        val storage = DeviceInspector.getStorageInfo()
        views.setTextViewText(R.id.w_ram, "RAM ${ram.usagePercent}%")
        views.setTextViewText(R.id.w_battery, "Battery ${bat.level}%" + if (bat.isCharging) " ⚡" else "")
        views.setTextViewText(R.id.w_temp, "Temp ${bat.temperatureC}°C")
        views.setTextViewText(R.id.w_storage, "Storage ${storage.usagePercent}%")
      } catch (_: Exception) {
      }
      val open = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
      )
      views.setOnClickPendingIntent(R.id.widget_root, open)
      return views
    }
  }
}
