package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.BenchmarkEngine
import com.example.core.DeviceInspector
import com.example.core.PerformanceBooster
import com.example.core.SecurityAuditor
import com.example.data.HyperCoreDatabase
import com.example.data.HyperCoreRepository
import com.example.data.entity.BenchmarkRecordEntity
import com.example.data.entity.BoostRecordEntity
import com.example.data.entity.SecurityScanEntity
import com.example.model.BatteryInfo
import com.example.model.BenchmarkResult
import com.example.model.BoostResult
import com.example.model.BuildInfo
import com.example.model.CpuInfo
import com.example.model.DisplayInfo
import com.example.model.GpuInfo
import com.example.model.NetworkInfo
import com.example.model.PerformanceProfile
import com.example.model.RamInfo
import com.example.model.SecurityAudit
import com.example.model.SensorItem
import com.example.model.StorageInfo
import com.example.model.SuperPanelControl
import com.example.model.ThermalInfo
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppScreen(val title: String) {
  DASHBOARD("Dashboard"),
  PHONE_INFO("Phone Info"),
  SECURITY_CENTER("Security Center"),
  PERFORMANCE("Performance"),
  SUPER_PANEL("SUPER PANEL"),
  BENCHMARK("Benchmark"),
  REPORTS_HISTORY("History & Reports"),
  ABOUT_DEVELOPER("About & Developer"),
  STORAGE_CLEANER("Storage Cleaner"),
  APP_MANAGER("App Manager"),
  BATTERY_HEALTH("Battery Health"),
  SPEED_TEST("Speed Test"),
  INSIGHTS("Live Charts"),
  SETTINGS("Settings")
}

/** One live-monitor sample used for charts. */
data class LiveSample(
  val timeMs: Long,
  val cpuPercent: Int,
  val ramPercent: Int,
  val tempC: Float,
  val batteryPercent: Int,
  val charging: Boolean
)

enum class BoostState {
  IDLE,
  PREVIEW,
  RUNNING,
  SUCCESS
}

class HyperCoreViewModel(application: Application) : AndroidViewModel(application) {

  private val context: Context get() = getApplication<Application>().applicationContext
  private val repository: HyperCoreRepository
  private val prefs = context.getSharedPreferences("hypercore_prefs", Context.MODE_PRIVATE)

  // Current Screen
  private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
  val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

  // Language (Bangla for new screens + navigation)
  private val _bangla = MutableStateFlow(prefs.getBoolean("lang_bn", false))
  val bangla: StateFlow<Boolean> = _bangla.asStateFlow()

  fun setBangla(enabled: Boolean) {
    _bangla.value = enabled
    prefs.edit().putBoolean("lang_bn", enabled).apply()
  }

  // Live history for charts (last ~3 minutes at 2s interval)
  private val _history = MutableStateFlow<List<LiveSample>>(emptyList())
  val history: StateFlow<List<LiveSample>> = _history.asStateFlow()

  // Theme
  private val _currentTheme = MutableStateFlow(loadSavedTheme())
  val currentTheme: StateFlow<AppThemeMode> = _currentTheme.asStateFlow()

  // Hardware state
  private val _cpuInfo = MutableStateFlow(DeviceInspector.getCpuInfo())
  val cpuInfo: StateFlow<CpuInfo> = _cpuInfo.asStateFlow()

  private val _ramInfo = MutableStateFlow(DeviceInspector.getRamInfo(context))
  val ramInfo: StateFlow<RamInfo> = _ramInfo.asStateFlow()

  private val _storageInfo = MutableStateFlow(DeviceInspector.getStorageInfo())
  val storageInfo: StateFlow<StorageInfo> = _storageInfo.asStateFlow()

  private val _displayInfo = MutableStateFlow(DeviceInspector.getDisplayInfo(context))
  val displayInfo: StateFlow<DisplayInfo> = _displayInfo.asStateFlow()

  private val _batteryInfo = MutableStateFlow(DeviceInspector.getBatteryInfo(context))
  val batteryInfo: StateFlow<BatteryInfo> = _batteryInfo.asStateFlow()

  private val _thermalInfo = MutableStateFlow(DeviceInspector.getThermalInfo(context))
  val thermalInfo: StateFlow<ThermalInfo> = _thermalInfo.asStateFlow()

  private val _networkInfo = MutableStateFlow(DeviceInspector.getNetworkInfo(context))
  val networkInfo: StateFlow<NetworkInfo> = _networkInfo.asStateFlow()

  private val _buildInfo = MutableStateFlow(DeviceInspector.getBuildInfo())
  val buildInfo: StateFlow<BuildInfo> = _buildInfo.asStateFlow()

  private val _sensors = MutableStateFlow(DeviceInspector.getSensorsList(context))
  val sensors: StateFlow<List<SensorItem>> = _sensors.asStateFlow()

  private val _gpuInfo = MutableStateFlow(DeviceInspector.getGpuInfo(context))
  val gpuInfo: StateFlow<GpuInfo> = _gpuInfo.asStateFlow()

  // Performance Profile
  private val _performanceProfile = MutableStateFlow(PerformanceProfile.BALANCED)
  val performanceProfile: StateFlow<PerformanceProfile> = _performanceProfile.asStateFlow()

  // Security Audit
  private val _securityAudit = MutableStateFlow<SecurityAudit?>(null)
  val securityAudit: StateFlow<SecurityAudit?> = _securityAudit.asStateFlow()

  private val _isSecurityScanning = MutableStateFlow(false)
  val isSecurityScanning: StateFlow<Boolean> = _isSecurityScanning.asStateFlow()

  // Boost Flow
  private val _boostState = MutableStateFlow(BoostState.IDLE)
  val boostState: StateFlow<BoostState> = _boostState.asStateFlow()

  private val _boostProgress = MutableStateFlow(0f)
  val boostProgress: StateFlow<Float> = _boostProgress.asStateFlow()

  private val _boostStepText = MutableStateFlow("")
  val boostStepText: StateFlow<String> = _boostStepText.asStateFlow()

  private val _lastBoostResult = MutableStateFlow<BoostResult?>(null)
  val lastBoostResult: StateFlow<BoostResult?> = _lastBoostResult.asStateFlow()

  private val _canRestoreBoost = MutableStateFlow(false)
  val canRestoreBoost: StateFlow<Boolean> = _canRestoreBoost.asStateFlow()

  // Super Panel
  private val _superPanelUnlocked = MutableStateFlow(false)
  val superPanelUnlocked: StateFlow<Boolean> = _superPanelUnlocked.asStateFlow()

  private val _superPanelWarningStage = MutableStateFlow(0) // 0: not started, 1: W1, 2: W2, 3: Final W3, 4: Unlocked
  val superPanelWarningStage: StateFlow<Int> = _superPanelWarningStage.asStateFlow()

  private val _countdownSeconds = MutableStateFlow(10)
  val countdownSeconds: StateFlow<Int> = _countdownSeconds.asStateFlow()

  private val _keepScreenAwake = MutableStateFlow(false)
  val keepScreenAwake: StateFlow<Boolean> = _keepScreenAwake.asStateFlow()

  // High Force Overdrive Engine State
  private val _highForceMode = MutableStateFlow(false)
  val highForceMode: StateFlow<Boolean> = _highForceMode.asStateFlow()

  private val _highForceCpuBoost = MutableStateFlow(false)
  val highForceCpuBoost: StateFlow<Boolean> = _highForceCpuBoost.asStateFlow()

  private val _highForceGpuTurbo = MutableStateFlow(false)
  val highForceGpuTurbo: StateFlow<Boolean> = _highForceGpuTurbo.asStateFlow()

  private val _highForceThermalGuard = MutableStateFlow(true)
  val highForceThermalGuard: StateFlow<Boolean> = _highForceThermalGuard.asStateFlow()

  // Benchmark
  private val _isBenchmarking = MutableStateFlow(false)
  val isBenchmarking: StateFlow<Boolean> = _isBenchmarking.asStateFlow()

  private val _benchmarkPhase = MutableStateFlow("")
  val benchmarkPhase: StateFlow<String> = _benchmarkPhase.asStateFlow()

  private val _benchmarkProgress = MutableStateFlow(0f)
  val benchmarkProgress: StateFlow<Float> = _benchmarkProgress.asStateFlow()

  private val _latestBenchmark = MutableStateFlow<BenchmarkResult?>(null)
  val latestBenchmark: StateFlow<BenchmarkResult?> = _latestBenchmark.asStateFlow()

  private val _previousBenchmark = MutableStateFlow<BenchmarkResult?>(null)
  val previousBenchmark: StateFlow<BenchmarkResult?> = _previousBenchmark.asStateFlow()

  // Database Flow streams
  val boostHistory: StateFlow<List<BoostRecordEntity>>
  val securityHistory: StateFlow<List<SecurityScanEntity>>
  val benchmarkHistory: StateFlow<List<BenchmarkRecordEntity>>

  private var countdownJob: Job? = null
  private var liveMonitorJob: Job? = null
  private var tick = 0
  private var boostJob: Job? = null
  private var benchmarkJob: Job? = null
  private var securityJob: Job? = null

  init {
    val db = HyperCoreDatabase.getDatabase(context)
    repository = HyperCoreRepository(db.hyperCoreDao())

    // Restore saved hardware settings (defaults to High Force ACTIVE)
    _highForceMode.value = prefs.getBoolean("high_force_mode", true)
    _highForceCpuBoost.value = prefs.getBoolean("high_force_cpu", true)
    _highForceGpuTurbo.value = prefs.getBoolean("high_force_gpu", true)
    _highForceThermalGuard.value = prefs.getBoolean("high_force_thermal", true)
    _keepScreenAwake.value = prefs.getBoolean("keep_awake", false)
    // Super Panel always starts locked in a new app session so the 3-step warning is shown.
    _superPanelUnlocked.value = false

    val savedProfileName = prefs.getString("perf_profile", PerformanceProfile.GAME_PERFORMANCE.name)
    _performanceProfile.value = try {
      PerformanceProfile.valueOf(savedProfileName ?: PerformanceProfile.GAME_PERFORMANCE.name)
    } catch (_: Exception) {
      PerformanceProfile.GAME_PERFORMANCE
    }

    boostHistory = repository.boostRecords
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    securityHistory = repository.securityScans
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    benchmarkHistory = repository.benchmarkRecords
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Initial scan (not saved to history); live monitoring is started by the Activity (onStart).
    refreshSecurityAudit(save = false)
  }

  fun navigateTo(screen: AppScreen) {
    _currentScreen.value = screen
  }

  fun changeTheme(mode: AppThemeMode) {
    _currentTheme.value = mode
    prefs.edit().putString("theme_mode", mode.name).apply()
  }

  private fun loadSavedTheme(): AppThemeMode {
    val saved = prefs.getString("theme_mode", AppThemeMode.DARK.name)
    return try {
      AppThemeMode.valueOf(saved ?: AppThemeMode.DARK.name)
    } catch (_: Exception) {
      AppThemeMode.DARK
    }
  }

  /** Called from Activity.onStart — monitoring must not run while the app is in the background. */
  fun startLiveMonitoring() {
    if (liveMonitorJob?.isActive == true) return
    liveMonitorJob = viewModelScope.launch {
      while (isActive) {
        withContext(Dispatchers.IO) {
          try {
            _cpuInfo.value = DeviceInspector.getCpuInfo()
            _ramInfo.value = DeviceInspector.getRamInfo(context)
            _batteryInfo.value = DeviceInspector.getBatteryInfo(context)
            _thermalInfo.value = DeviceInspector.getThermalInfo(context)
            _networkInfo.value = DeviceInspector.getNetworkInfo(context)

            val sample = LiveSample(
              timeMs = System.currentTimeMillis(),
              cpuPercent = _cpuInfo.value.loadPercent,
              ramPercent = _ramInfo.value.usagePercent,
              tempC = _batteryInfo.value.temperatureC,
              batteryPercent = _batteryInfo.value.level,
              charging = _batteryInfo.value.isCharging
            )
            _history.value = (_history.value + sample).takeLast(90)

            tick++
            if (tick % 15 == 1) com.example.widget.StatsWidgetProvider.updateAll(context)
          } catch (_: Exception) {
          }
        }
        delay(2000)
      }
    }
  }

  /** Called from Activity.onStop. */
  fun stopLiveMonitoring() {
    liveMonitorJob?.cancel()
    liveMonitorJob = null
  }

  fun refreshSecurityAudit(save: Boolean = true) {
    if (securityJob?.isActive == true) return
    securityJob = viewModelScope.launch {
      _isSecurityScanning.value = true
      try {
        val audit = withContext(Dispatchers.IO) { SecurityAuditor.performAudit(context) }
        _securityAudit.value = audit

        if (save) {
          repository.saveSecurityScan(
            SecurityScanEntity(
              securityScore = audit.score,
              riskLevel = audit.riskLevel,
              issuesCount = audit.issues.size,
              detailsSummary = "${audit.appsAuditedCount} apps audited • Lock: ${if (audit.screenLockSecure) "Secure" else "Open"}"
            )
          )
        }
      } catch (_: Exception) {
      } finally {
        _isSecurityScanning.value = false
      }
    }
  }

  // One-Tap Boost Protocol (7 steps)
  fun openBoostPreview() {
    _boostState.value = BoostState.PREVIEW
  }

  fun dismissBoost() {
    // Cancelling a running boost prevents the dialog from re-opening when it finishes.
    boostJob?.cancel()
    boostJob = null
    _boostState.value = BoostState.IDLE
  }

  fun executeBoostNow() {
    if (boostJob?.isActive == true) return
    boostJob = viewModelScope.launch {
      _boostState.value = BoostState.RUNNING
      _boostProgress.value = 0f

      try {
        val result = PerformanceBooster.executeSafeBoost(context) { stepText, progress ->
          _boostStepText.value = stepText
          _boostProgress.value = progress
        }

        _lastBoostResult.value = result
        _canRestoreBoost.value = true
        _boostState.value = BoostState.SUCCESS
        _ramInfo.value = DeviceInspector.getRamInfo(context)

        repository.saveBoost(
          BoostRecordEntity(
            ramFreedMb = result.ramFreedMb,
            cacheClearedMb = result.cacheClearedMb,
            optimizationsApplied = result.executedSteps.joinToString(", "),
            beforeRamPercent = result.beforeRamPercent,
            afterRamPercent = result.afterRamPercent,
            deviceTemp = result.deviceTemp
          )
        )
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (_: Exception) {
        _boostState.value = BoostState.IDLE
      }
    }
  }

  fun restoreBoostDefaults() {
    _canRestoreBoost.value = false
    _lastBoostResult.value = null
    _boostState.value = BoostState.IDLE
    _ramInfo.value = DeviceInspector.getRamInfo(context)
  }

  // Super Panel Warning System
  fun startSuperPanelAccess() {
    if (_superPanelUnlocked.value) {
      navigateTo(AppScreen.SUPER_PANEL)
      return
    }
    _superPanelWarningStage.value = 1
  }

  fun confirmWarning1() {
    _superPanelWarningStage.value = 2
  }

  fun confirmWarning2() {
    _superPanelWarningStage.value = 3
    _countdownSeconds.value = 10
    countdownJob?.cancel()
    countdownJob = viewModelScope.launch {
      for (i in 10 downTo 1) {
        _countdownSeconds.value = i
        delay(1000)
      }
      _countdownSeconds.value = 0
    }
  }

  fun confirmFinalWarning() {
    if (_countdownSeconds.value == 0) {
      _superPanelUnlocked.value = true
      _superPanelWarningStage.value = 4
      navigateTo(AppScreen.SUPER_PANEL)
    }
  }

  fun cancelSuperPanelAccess() {
    countdownJob?.cancel()
    _superPanelWarningStage.value = 0
    _countdownSeconds.value = 10
  }

  fun lockSuperPanel() {
    _superPanelUnlocked.value = false
    _superPanelWarningStage.value = 0
    navigateTo(AppScreen.DASHBOARD)
  }

  fun setPerformanceProfile(profile: PerformanceProfile) {
    _performanceProfile.value = profile
    prefs.edit().putString("perf_profile", profile.name).apply()
  }

  fun toggleKeepScreenAwake(enabled: Boolean) {
    _keepScreenAwake.value = enabled
    prefs.edit().putBoolean("keep_awake", enabled).apply()
  }

  fun toggleHighForceMode(enabled: Boolean) {
    _highForceMode.value = enabled
    _highForceCpuBoost.value = enabled
    _highForceGpuTurbo.value = enabled
    prefs.edit()
      .putBoolean("high_force_mode", enabled)
      .putBoolean("high_force_cpu", enabled)
      .putBoolean("high_force_gpu", enabled)
      .apply()

    if (enabled) {
      setPerformanceProfile(PerformanceProfile.GAME_PERFORMANCE)
      System.gc()
    } else {
      setPerformanceProfile(PerformanceProfile.BALANCED)
    }
  }

  private fun syncMasterFlag() {
    val all = _highForceCpuBoost.value && _highForceGpuTurbo.value
    _highForceMode.value = all
    prefs.edit().putBoolean("high_force_mode", all).apply()
    setPerformanceProfile(
      if (_highForceCpuBoost.value || _highForceGpuTurbo.value) PerformanceProfile.GAME_PERFORMANCE
      else PerformanceProfile.BALANCED
    )
  }

  fun toggleHighForceCpuBoost(enabled: Boolean) {
    _highForceCpuBoost.value = enabled
    prefs.edit().putBoolean("high_force_cpu", enabled).apply()
    syncMasterFlag()
  }

  fun toggleHighForceGpuTurbo(enabled: Boolean) {
    _highForceGpuTurbo.value = enabled
    prefs.edit().putBoolean("high_force_gpu", enabled).apply()
    syncMasterFlag()
  }

  fun toggleHighForceThermalGuard(enabled: Boolean) {
    _highForceThermalGuard.value = enabled
    prefs.edit().putBoolean("high_force_thermal", enabled).apply()
  }

  fun getSuperPanelControls(): List<SuperPanelControl> {
    val cpuBoost = _highForceCpuBoost.value
    val gpuTurbo = _highForceGpuTurbo.value
    val thermalActive = _highForceThermalGuard.value
    val thermal = _thermalInfo.value
    val master = _highForceMode.value

    return listOf(
      SuperPanelControl(
        id = "high_force_master",
        category = "Performance Mode",
        name = "Performance Mode (Master)",
        description = "Turns on Sustained Performance and Max Refresh Rate together and frees this app's memory. No root, no overclocking.",
        isSupported = true,
        statusValue = if (master) "PERFORMANCE ON" else "Standard Profile"
      ),
      SuperPanelControl(
        id = "cpu_gov",
        category = "CPU",
        name = "Sustained Performance Mode",
        description = "Asks Android to keep performance steady for long sessions (fewer sudden throttling drops). Works only on devices that support it.",
        isSupported = true,
        statusValue = if (cpuBoost) "REQUESTED" else "System Managed"
      ),
      SuperPanelControl(
        id = "cpu_overclock",
        category = "CPU",
        name = "CPU Clock (Read-only)",
        description = "Live CPU frequency as reported by the system. Changing clocks needs root and is not done by this app.",
        isSupported = false,
        statusValue = if (_cpuInfo.value.maxFreqKhz > 0) "Max ${_cpuInfo.value.maxFreqKhz / 1000} MHz" else "N/A",
        unsupportedReason = "Read-only on non-rooted devices"
      ),
      SuperPanelControl(
        id = "gpu_clock",
        category = "Display",
        name = "Max Refresh Rate",
        description = "Requests the highest refresh rate your screen supports while this app is open.",
        isSupported = true,
        statusValue = if (gpuTurbo) "MAX REFRESH" else "System Managed"
      ),
      SuperPanelControl(
        id = "gpu_status",
        category = "Display",
        name = "Graphics Renderer",
        description = "GPU reported by the device",
        isSupported = true,
        statusValue = _gpuInfo.value.renderer
      ),
      SuperPanelControl(
        id = "thermal_bypass",
        category = "Thermal",
        name = "Thermal Watch",
        description = "Shows a warning status when Android reports the device is hot or throttling. It does not bypass thermal limits.",
        isSupported = true,
        statusValue = if (thermalActive) {
          if (thermal.isThrottled) "THROTTLING!" else "WATCHING"
        } else "Off"
      ),
      SuperPanelControl(
        id = "thermal_status",
        category = "Thermal",
        name = "Battery / Device Temperature",
        description = "Live temperature from the battery sensor",
        isSupported = true,
        statusValue = "${thermal.temperatureC}°C (${thermal.thermalStatus})"
      ),
      SuperPanelControl(
        id = "art_heap_trim",
        category = "Memory & System",
        name = "App Memory Cleanup",
        description = "Requests garbage collection to release unused memory held by this app",
        isSupported = true,
        statusValue = "Available"
      ),
      SuperPanelControl(
        id = "keep_awake",
        category = "Memory & System",
        name = "Keep Screen Awake",
        description = "Prevents display timeout while running continuous diagnostics",
        isSupported = true,
        statusValue = if (_keepScreenAwake.value) "Active" else "Disabled"
      )
    )
  }

  fun executeArtHeapTrim() {
    System.gc()
    _ramInfo.value = DeviceInspector.getRamInfo(context)
  }

  fun restoreSuperPanelDefaults() {
    _performanceProfile.value = PerformanceProfile.BALANCED
    _keepScreenAwake.value = false
    _highForceMode.value = false
    _highForceCpuBoost.value = false
    _highForceGpuTurbo.value = false
    _highForceThermalGuard.value = true
    prefs.edit()
      .putString("perf_profile", PerformanceProfile.BALANCED.name)
      .putBoolean("keep_awake", false)
      .putBoolean("high_force_mode", false)
      .putBoolean("high_force_cpu", false)
      .putBoolean("high_force_gpu", false)
      .putBoolean("high_force_thermal", true)
      .apply()
    System.gc()
    _ramInfo.value = DeviceInspector.getRamInfo(context)
  }

  // Benchmark
  fun runBenchmarkTest() {
    if (benchmarkJob?.isActive == true) return
    benchmarkJob = viewModelScope.launch {
      _isBenchmarking.value = true
      _benchmarkProgress.value = 0f
      _benchmarkPhase.value = "Initializing Compute Threads..."

      try {
        val result = BenchmarkEngine.runBenchmark(context) { phase, prog ->
          _benchmarkPhase.value = phase
          _benchmarkProgress.value = prog
        }

        _previousBenchmark.value = _latestBenchmark.value
        _latestBenchmark.value = result

        repository.saveBenchmark(
          BenchmarkRecordEntity(
            singleCoreScore = result.singleCoreScore,
            multiCoreScore = result.multiCoreScore,
            memoryScore = result.memoryScore,
            totalScore = result.totalScore,
            durationMs = result.durationMs,
            deviceTemp = result.peakTemp
          )
        )
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (_: Exception) {
      } finally {
        _isBenchmarking.value = false
      }
    }
  }

  fun clearAllHistory() {
    viewModelScope.launch {
      repository.clearBoosts()
      repository.clearSecurityScans()
      repository.clearBenchmarks()
    }
  }
}
