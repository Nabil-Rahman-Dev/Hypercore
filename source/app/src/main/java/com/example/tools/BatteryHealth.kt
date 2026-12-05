package com.example.tools

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import kotlin.math.abs

data class BatteryHealthInfo(
  val cycleCount: Int?,
  val stateOfHealthPercent: Int?,
  val estimatedCapacityMah: Float?,
  val currentMa: Float?,
  val chargeCounterMah: Float?,
  val levelPercent: Int,
  val isCharging: Boolean
)

data class AppScreenTime(val label: String, val packageName: String, val foregroundMs: Long)

object BatteryHealth {

  fun read(context: Context): BatteryHealthInfo {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

    val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).let { if (it in 0..100) it else 0 }
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

    var cycles: Int? = null
    if (Build.VERSION.SDK_INT >= 34) {
      val c = intent?.getIntExtra("android.os.extra.CYCLE_COUNT", -1) ?: -1
      if (c >= 0) cycles = c
    }

    var soh: Int? = null
    if (Build.VERSION.SDK_INT >= 34) {
      val v = try { bm.getIntProperty(10) } catch (_: Exception) { -1 } // 10 = BATTERY_PROPERTY_STATE_OF_HEALTH
      if (v in 1..100) soh = v
    }

    val counterUah = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
    val counterMah = if (counterUah > 0 && counterUah != Long.MIN_VALUE) counterUah / 1000f else null
    val estimated = if (counterMah != null && level in 5..100) counterMah / (level / 100f) else null

    val nowUa = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
    val currentMa = if (nowUa != Long.MIN_VALUE && nowUa != 0L) {
      // Some phones report µA, some mA; values below 20000 are almost certainly already mA.
      val a = abs(nowUa.toFloat())
      if (a > 20000f) a / 1000f else a
    } else null

    return BatteryHealthInfo(
      cycleCount = cycles,
      stateOfHealthPercent = soh,
      estimatedCapacityMah = estimated,
      currentMa = currentMa,
      chargeCounterMah = counterMah,
      levelPercent = level,
      isCharging = charging
    )
  }

  /** Foreground screen time per app over the last 24h (needs Usage Access). Not exact battery use. */
  fun topScreenTime(context: Context, limit: Int = 8): List<AppScreenTime> {
    if (!AppManager.hasUsageAccess(context)) return emptyList()
    return try {
      val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
      val end = System.currentTimeMillis()
      val stats = usm.queryAndAggregateUsageStats(end - 24L * 3600 * 1000, end)
      val pm = context.packageManager
      stats.values
        .filter { it.totalTimeInForeground > 60_000 }
        .sortedByDescending { it.totalTimeInForeground }
        .take(limit)
        .map {
          val label = try {
            pm.getApplicationLabel(pm.getApplicationInfo(it.packageName, 0)).toString()
          } catch (_: Exception) {
            it.packageName
          }
          AppScreenTime(label, it.packageName, it.totalTimeInForeground)
        }
    } catch (_: Exception) {
      emptyList()
    }
  }
}
