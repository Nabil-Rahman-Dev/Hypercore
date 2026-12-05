package com.example.core

import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import com.example.model.SecurityAudit
import com.example.model.SecurityIssue

object SecurityAuditor {

  fun performAudit(context: Context): SecurityAudit {
    val pm = context.packageManager
    val issues = mutableListOf<SecurityIssue>()
    var score = 100

    // 1. Screen Lock Check
    val km = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    val isScreenLockSecure = km.isDeviceSecure
    if (!isScreenLockSecure) {
      score -= 30
      issues.add(
        SecurityIssue(
          title = "Device Lock Inactive",
          description = "No PIN, password, or biometric lock is configured on this device.",
          severity = "High",
          recommendation = "Configure a secure Screen Lock or Biometric fingerprint in Android Settings immediately."
        )
      )
    }

    // 2. USB Debugging / ADB Check
    val isAdbEnabled = try {
      Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
    } catch (_: Exception) {
      false
    }
    if (isAdbEnabled) {
      score -= 15
      issues.add(
        SecurityIssue(
          title = "USB Debugging Active",
          description = "ADB (Android Debug Bridge) is enabled, allowing command-line access over USB cables.",
          severity = "Medium",
          recommendation = "Disable USB Debugging in Developer Options when not actively testing software."
        )
      )
    }

    // 3. Developer Options Check
    val isDevOptionsEnabled = try {
      Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
    } catch (_: Exception) {
      false
    }
    if (isDevOptionsEnabled) {
      score -= 5
      issues.add(
        SecurityIssue(
          title = "Developer Options Unlocked",
          description = "Advanced system developer options are unlocked on this operating system.",
          severity = "Low",
          recommendation = "Ensure no unauthorized mock locations or root debugging bridges are enabled."
        )
      )
    }

    // 4. Device Encryption
    val isEncrypted = try {
      val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
      val st = dpm.storageEncryptionStatus
      st == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE ||
        st == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER ||
        st == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY
    } catch (_: Exception) {
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q // FBE is mandatory from Android 10
    }
    if (!isEncrypted) {
      score -= 25
      issues.add(
        SecurityIssue(
          title = "Storage Not Encrypted",
          description = "Device storage encryption is not active.",
          severity = "High",
          recommendation = "Enable device encryption in Android Settings > Security."
        )
      )
    }

    // 5. Application Permission Audit
    var totalAudited = 0
    var highRiskCount = 0
    val permMap = mutableMapOf<String, Int>(
      "Camera" to 0,
      "Microphone" to 0,
      "Location" to 0,
      "Storage" to 0,
      "Contacts" to 0
    )

    try {
      @Suppress("DEPRECATION")
      val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
      } else {
        pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
      }

      for (pkg in packages) {
        val isSystem = ((pkg.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM) != 0
        if (isSystem) continue
        totalAudited++
        val reqPerms = pkg.requestedPermissions ?: continue
        val flags = pkg.requestedPermissionsFlags
        val seen = mutableSetOf<String>()
        for ((idx, p) in reqPerms.withIndex()) {
          // Only count permissions that were actually GRANTED to the app.
          val granted = flags != null && idx < flags.size &&
            (flags[idx] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
          if (!granted) continue
          val group = when (p) {
            "android.permission.CAMERA" -> "Camera"
            "android.permission.RECORD_AUDIO" -> "Microphone"
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.ACCESS_BACKGROUND_LOCATION" -> "Location"
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.MANAGE_EXTERNAL_STORAGE",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO",
            "android.permission.READ_MEDIA_AUDIO" -> "Storage"
            "android.permission.READ_CONTACTS",
            "android.permission.WRITE_CONTACTS" -> "Contacts"
            else -> null
          } ?: continue
          if (seen.add(group)) {
            permMap[group] = (permMap[group] ?: 0) + 1
          }
        }
        if (seen.size >= 3) highRiskCount++
      }
    } catch (_: Exception) {}

    if (highRiskCount > 5) {
      score -= 10
      issues.add(
        SecurityIssue(
          title = "Excessive Broad App Permissions",
          description = "$highRiskCount user applications have been granted 3 or more sensitive permission groups (camera, microphone, location, storage, contacts).",
          severity = "Medium",
          recommendation = "Audit individual app permissions in Android Settings > Privacy > Permission Manager."
        )
      )
    }

    if (issues.isEmpty()) {
      issues.add(
        SecurityIssue(
          title = "System Integrity Verified",
          description = "No critical vulnerabilities or unauthorized debug bridges detected.",
          severity = "Notice",
          recommendation = "Keep Android security patches updated on schedule."
        )
      )
    }

    val finalScore = score.coerceIn(20, 100)
    val riskLevel = when {
      finalScore >= 85 -> "Low Risk (Secure)"
      finalScore >= 60 -> "Moderate Risk"
      else -> "High Risk Action Required"
    }

    return SecurityAudit(
      score = finalScore,
      riskLevel = riskLevel,
      screenLockSecure = isScreenLockSecure,
      deviceEncrypted = isEncrypted,
      adbEnabled = isAdbEnabled,
      developerOptionsEnabled = isDevOptionsEnabled,
      appsAuditedCount = totalAudited.coerceAtLeast(1),
      highRiskAppsCount = highRiskCount,
      permissionDistribution = permMap,
      issues = issues
    )
  }
}
