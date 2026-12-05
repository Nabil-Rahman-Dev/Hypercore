package com.example.model

data class CpuInfo(
  val model: String,
  val coreCount: Int,
  val architecture: String,
  val minFreqKhz: Long,
  val maxFreqKhz: Long,
  val currentFreqs: List<Long>,
  val governor: String,
  val loadPercent: Int
)

data class GpuInfo(
  val renderer: String,
  val vendor: String,
  val version: String,
  val isAvailable: Boolean
)

data class RamInfo(
  val totalBytes: Long,
  val availableBytes: Long,
  val usedBytes: Long,
  val usagePercent: Int,
  val thresholdBytes: Long,
  val isLowMemory: Boolean
)

data class StorageInfo(
  val totalBytes: Long,
  val freeBytes: Long,
  val usedBytes: Long,
  val usagePercent: Int
)

data class DisplayInfo(
  val resolution: String,
  val refreshRate: Float,
  val densityDpi: Int,
  val isHdrSupported: Boolean
)

data class BatteryInfo(
  val level: Int,
  val isCharging: Boolean,
  val status: String,
  val health: String,
  val pluggedType: String,
  val voltageMv: Int,
  val temperatureC: Float,
  val technology: String
)

data class ThermalInfo(
  val thermalStatus: String,
  val thermalLevel: Int,
  val temperatureC: Float,
  val isThrottled: Boolean
)

data class SensorItem(
  val name: String,
  val typeName: String,
  val vendor: String,
  val powerMa: Float,
  val resolution: Float
)

data class BuildInfo(
  val manufacturer: String,
  val brand: String,
  val model: String,
  val device: String,
  val board: String,
  val hardware: String,
  val androidVersion: String,
  val apiLevel: Int,
  val securityPatch: String,
  val kernelVersion: String,
  val buildId: String
)

data class NetworkInfo(
  val isConnected: Boolean,
  val typeName: String,
  val linkDownSpeedMbps: Int,
  val linkUpSpeedMbps: Int,
  val ipAddress: String,
  val isMetered: Boolean
)

data class SecurityIssue(
  val title: String,
  val description: String,
  val severity: String, // "High", "Medium", "Low", "Notice"
  val recommendation: String
)

data class SecurityAudit(
  val score: Int,
  val riskLevel: String,
  val screenLockSecure: Boolean,
  val deviceEncrypted: Boolean,
  val adbEnabled: Boolean,
  val developerOptionsEnabled: Boolean,
  val appsAuditedCount: Int,
  val highRiskAppsCount: Int,
  val permissionDistribution: Map<String, Int>,
  val issues: List<SecurityIssue>
)

data class OptimizationStep(
  val id: String,
  val title: String,
  val description: String,
  val isSupported: Boolean,
  val unsupportedReason: String? = null
)

data class BoostResult(
  val ramFreedMb: Long,
  val cacheClearedMb: Float,
  val beforeRamPercent: Int,
  val afterRamPercent: Int,
  val deviceTemp: Float,
  val executedSteps: List<String>
)

enum class PerformanceProfile(val title: String, val description: String) {
  ECO("Eco Mode", "Restricts background activity and scales down animation overhead to maximize battery longevity"),
  BALANCED("Balanced Mode", "Dynamic system-managed performance balancing responsiveness with efficiency"),
  GAME_PERFORMANCE("Game / Performance Mode", "Locks screen wake, aggressive heap buffer allocation, and high-priority render scheduling")
}

data class SuperPanelControl(
  val id: String,
  val category: String,
  val name: String,
  val description: String,
  val isSupported: Boolean,
  val statusValue: String,
  val unsupportedReason: String? = null
)

data class BenchmarkResult(
  val singleCoreScore: Int,
  val multiCoreScore: Int,
  val memoryScore: Int,
  val totalScore: Int,
  val durationMs: Long,
  val peakTemp: Float
)
