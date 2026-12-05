package com.example.core

import android.content.Context
import com.example.model.BoostResult
import com.example.model.OptimizationStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Android does not let a normal app kill other apps or touch the kernel, so this booster
 * only cleans what the app itself owns (cache directories, heap) and reports REAL measured
 * numbers before/after.
 */
object PerformanceBooster {

  private const val NOT_SUPPORTED =
    "Not Supported on This Device — requires root / system privileges that normal apps do not have."

  fun getSupportedOptimizations(): List<OptimizationStep> {
    return listOf(
      OptimizationStep(
        id = "cache_trim",
        title = "App Cache Cleanup",
        description = "Deletes temporary files from this app's internal and external cache folders.",
        isSupported = true
      ),
      OptimizationStep(
        id = "gc_reclaim",
        title = "Memory (Heap) Cleanup",
        description = "Requests garbage collection to release unused memory held by this app.",
        isSupported = true
      ),
      OptimizationStep(
        id = "measure",
        title = "Before / After Measurement",
        description = "Reads real system RAM usage before and after cleanup and reports the actual difference.",
        isSupported = true
      ),
      OptimizationStep(
        id = "kernel_overclock",
        title = "CPU Clock / Governor Override",
        description = "Changing CPU frequency or governor is blocked by Android without root.",
        isSupported = false,
        unsupportedReason = NOT_SUPPORTED
      ),
      OptimizationStep(
        id = "thermal_bypass",
        title = "Thermal Limit Bypass",
        description = "Disabling thermal throttling is blocked by Android and would be unsafe.",
        isSupported = false,
        unsupportedReason = NOT_SUPPORTED
      )
    )
  }

  suspend fun executeSafeBoost(
    context: Context,
    onProgress: (stepName: String, progress: Float) -> Unit
  ): BoostResult = withContext(Dispatchers.IO) {
    val beforeMem = DeviceInspector.getRamInfo(context)
    val beforeTemp = DeviceInspector.getThermalInfo(context).temperatureC
    val executed = mutableListOf<String>()

    onProgress("Measuring current memory state...", 0.15f)
    delay(300)

    onProgress("Cleaning app cache...", 0.40f)
    var freedBytes = 0L
    try {
      val dirs = listOfNotNull(context.cacheDir, context.externalCacheDir)
      for (dir in dirs) {
        freedBytes += getDirSize(dir)
        clearDirectory(dir)
      }
      executed.add("Cleaned app cache storage")
    } catch (_: Exception) {
    }
    delay(300)

    onProgress("Releasing unused memory...", 0.70f)
    try {
      System.gc()
      Runtime.getRuntime().gc()
      executed.add("Requested memory cleanup (GC)")
    } catch (_: Exception) {
    }
    delay(400)

    onProgress("Measuring result...", 0.90f)
    delay(300)
    val afterMem = DeviceInspector.getRamInfo(context)
    executed.add("Measured real RAM usage before and after")

    onProgress("Finalizing optimization summary...", 1.0f)

    val freedMb = ((beforeMem.usedBytes - afterMem.usedBytes) / (1024 * 1024)).coerceAtLeast(0L)
    val cacheMb = freedBytes / (1024f * 1024f)

    BoostResult(
      ramFreedMb = freedMb,
      cacheClearedMb = cacheMb,
      beforeRamPercent = beforeMem.usagePercent,
      afterRamPercent = afterMem.usagePercent,
      deviceTemp = beforeTemp,
      executedSteps = executed
    )
  }

  private fun getDirSize(dir: File): Long {
    var size = 0L
    dir.listFiles()?.forEach { file ->
      size += if (file.isDirectory) getDirSize(file) else file.length()
    }
    return size
  }

  private fun clearDirectory(dir: File) {
    dir.listFiles()?.forEach { file ->
      if (file.isDirectory) clearDirectory(file)
      file.delete()
    }
  }
}
