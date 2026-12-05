package com.example.tools

import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AppItem(
  val label: String,
  val packageName: String,
  val sizeBytes: Long,
  val sizeIsExact: Boolean,
  val lastUsedMs: Long, // 0 = unknown
  val grantedPermissions: Int,
  val versionName: String
)

object AppManager {

  fun hasUsageAccess(context: Context): Boolean {
    return try {
      val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
      val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
      } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
      }
      mode == AppOpsManager.MODE_ALLOWED
    } catch (_: Exception) {
      false
    }
  }

  fun usageAccessIntent(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

  fun appInfoIntent(pkg: String): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

  fun uninstallIntent(pkg: String): Intent =
    Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

  suspend fun loadApps(context: Context): List<AppItem> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val usageAccess = hasUsageAccess(context)

    val lastUsed: Map<String, Long> = if (usageAccess) {
      try {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        usm.queryAndAggregateUsageStats(end - 180L * 24 * 3600 * 1000, end)
          .mapValues { it.value.lastTimeUsed }
      } catch (_: Exception) {
        emptyMap()
      }
    } else emptyMap()

    @Suppress("DEPRECATION")
    val packages: List<PackageInfo> = try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
      } else {
        pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
      }
    } catch (_: Exception) {
      emptyList()
    }

    val result = mutableListOf<AppItem>()
    for (pkg in packages) {
      val info = pkg.applicationInfo ?: continue
      val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
        (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
      if (isSystem) continue

      var size = 0L
      var exact = false
      if (usageAccess && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        try {
          val ssm = context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
          val st = ssm.queryStatsForPackage(StorageManager.UUID_DEFAULT, pkg.packageName, Process.myUserHandle())
          size = st.appBytes + st.dataBytes + st.cacheBytes
          exact = true
        } catch (_: Exception) {
        }
      }
      if (!exact) {
        size = try { File(info.sourceDir).length() } catch (_: Exception) { 0L }
      }

      var granted = 0
      val perms = pkg.requestedPermissions
      val flags = pkg.requestedPermissionsFlags
      if (perms != null && flags != null) {
        for (i in perms.indices) {
          if (i < flags.size && (flags[i] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0) granted++
        }
      }

      result.add(
        AppItem(
          label = try { pm.getApplicationLabel(info).toString() } catch (_: Exception) { pkg.packageName },
          packageName = pkg.packageName,
          sizeBytes = size,
          sizeIsExact = exact,
          lastUsedMs = lastUsed[pkg.packageName] ?: 0L,
          grantedPermissions = granted,
          versionName = pkg.versionName ?: ""
        )
      )
    }
    result
  }
}
