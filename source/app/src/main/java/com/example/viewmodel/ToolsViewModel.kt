package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tools.Alerts
import com.example.tools.AppItem
import com.example.tools.AppManager
import com.example.tools.AppScreenTime
import com.example.tools.BatteryHealth
import com.example.tools.BatteryHealthInfo
import com.example.tools.CrashLogger
import com.example.tools.SpeedResult
import com.example.tools.SpeedTest
import com.example.tools.StorageScanResult
import com.example.tools.StorageScanner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StorageUiState(
  val hasAccess: Boolean = false,
  val scanning: Boolean = false,
  val filesScanned: Int = 0,
  val result: StorageScanResult? = null,
  val selected: Set<String> = emptySet(),
  val message: String? = null
)

enum class AppSort { SIZE, NAME, LAST_USED }

data class AppsUiState(
  val loading: Boolean = false,
  val apps: List<AppItem> = emptyList(),
  val usageAccess: Boolean = false,
  val sort: AppSort = AppSort.SIZE,
  val query: String = ""
)

data class BatteryUiState(
  val info: BatteryHealthInfo? = null,
  val screenTime: List<AppScreenTime> = emptyList(),
  val usageAccess: Boolean = false
)

data class SpeedUiState(
  val running: Boolean = false,
  val phase: String = "",
  val liveMbps: Double = 0.0,
  val result: SpeedResult? = null,
  val error: String? = null
)

class ToolsViewModel(application: Application) : AndroidViewModel(application) {

  private val ctx: Context get() = getApplication<Application>().applicationContext
  private val prefs = ctx.getSharedPreferences(Alerts.PREFS, Context.MODE_PRIVATE)

  // ---------------- Storage cleaner ----------------
  private val _storage = MutableStateFlow(StorageUiState(hasAccess = StorageScanner.hasAccess(ctx)))
  val storage: StateFlow<StorageUiState> = _storage.asStateFlow()
  private var scanJob: Job? = null

  fun refreshStoragePermission() {
    _storage.update { it.copy(hasAccess = StorageScanner.hasAccess(ctx)) }
  }

  fun scanStorage() {
    if (scanJob?.isActive == true) return
    scanJob = viewModelScope.launch {
      _storage.update { it.copy(scanning = true, filesScanned = 0, selected = emptySet(), message = null) }
      try {
        val result = StorageScanner.scan { count -> _storage.update { s -> s.copy(filesScanned = count) } }
        _storage.update { it.copy(result = result, scanning = false, filesScanned = result.filesScanned) }
      } catch (e: CancellationException) {
        _storage.update { it.copy(scanning = false) }
        throw e
      } catch (e: Exception) {
        _storage.update { it.copy(scanning = false, message = e.message ?: "Scan failed") }
      }
    }
  }

  fun cancelScan() {
    scanJob?.cancel()
  }

  fun toggleSelected(path: String) {
    _storage.update {
      val s = it.selected.toMutableSet()
      if (!s.add(path)) s.remove(path)
      it.copy(selected = s)
    }
  }

  /** Keeps the oldest file of every duplicate group, selects the other copies. */
  fun selectDuplicateCopies() {
    val result = _storage.value.result ?: return
    val copies = result.duplicates.flatMap { group -> group.drop(1).map { it.path } }
    _storage.update { it.copy(selected = it.selected + copies) }
  }

  fun selectAllApks() {
    val result = _storage.value.result ?: return
    _storage.update { it.copy(selected = it.selected + result.apks.map { f -> f.path }) }
  }

  fun clearSelection() {
    _storage.update { it.copy(selected = emptySet()) }
  }

  fun deleteSelected() {
    val paths = _storage.value.selected
    if (paths.isEmpty()) return
    viewModelScope.launch {
      val (count, freed) = StorageScanner.delete(paths)
      _storage.update { st ->
        val r = st.result
        val newResult = r?.let { old ->
          StorageScanResult(
            large = old.large.filter { it.path !in paths || java.io.File(it.path).exists() },
            apks = old.apks.filter { it.path !in paths || java.io.File(it.path).exists() },
            duplicates = old.duplicates
              .map { g -> g.filter { it.path !in paths || java.io.File(it.path).exists() } }
              .filter { it.size > 1 },
            filesScanned = old.filesScanned
          )
        }
        st.copy(
          result = newResult,
          selected = emptySet(),
          message = "DELETED:$count:$freed"
        )
      }
    }
  }

  fun dismissStorageMessage() {
    _storage.update { it.copy(message = null) }
  }

  // ---------------- App manager ----------------
  private val _apps = MutableStateFlow(AppsUiState(usageAccess = AppManager.hasUsageAccess(ctx)))
  val apps: StateFlow<AppsUiState> = _apps.asStateFlow()

  fun loadApps() {
    viewModelScope.launch {
      _apps.update { it.copy(loading = true, usageAccess = AppManager.hasUsageAccess(ctx)) }
      val list = try { AppManager.loadApps(ctx) } catch (_: Exception) { emptyList() }
      _apps.update { it.copy(loading = false, apps = list) }
    }
  }

  fun setSort(sort: AppSort) = _apps.update { it.copy(sort = sort) }
  fun setQuery(q: String) = _apps.update { it.copy(query = q) }

  // ---------------- Battery health ----------------
  private val _battery = MutableStateFlow(BatteryUiState())
  val battery: StateFlow<BatteryUiState> = _battery.asStateFlow()

  fun refreshBattery() {
    viewModelScope.launch {
      val (info, usage, access) = withContext(Dispatchers.IO) {
        Triple(BatteryHealth.read(ctx), BatteryHealth.topScreenTime(ctx), AppManager.hasUsageAccess(ctx))
      }
      _battery.value = BatteryUiState(info, usage, access)
    }
  }

  // ---------------- Speed test ----------------
  private val _speed = MutableStateFlow(SpeedUiState())
  val speed: StateFlow<SpeedUiState> = _speed.asStateFlow()
  private var speedJob: Job? = null

  fun runSpeedTest() {
    if (speedJob?.isActive == true) return
    speedJob = viewModelScope.launch {
      _speed.value = SpeedUiState(running = true, phase = "ping")
      try {
        val result = SpeedTest.run { phase, live ->
          _speed.update { it.copy(phase = phase, liveMbps = live) }
        }
        _speed.value = SpeedUiState(result = result)
      } catch (e: CancellationException) {
        _speed.value = SpeedUiState()
        throw e
      } catch (e: Exception) {
        _speed.value = SpeedUiState(error = e.message ?: e.javaClass.simpleName)
      }
    }
  }

  fun cancelSpeedTest() {
    speedJob?.cancel()
  }

  // ---------------- Settings / alerts / crash log ----------------
  private val _alertsEnabled = MutableStateFlow(prefs.getBoolean(Alerts.KEY_ENABLED, false))
  val alertsEnabled: StateFlow<Boolean> = _alertsEnabled.asStateFlow()
  private val _alertTemp = MutableStateFlow(prefs.getInt(Alerts.KEY_TEMP, 42))
  val alertTemp: StateFlow<Int> = _alertTemp.asStateFlow()
  private val _alertBattery = MutableStateFlow(prefs.getInt(Alerts.KEY_BATTERY, 15))
  val alertBattery: StateFlow<Int> = _alertBattery.asStateFlow()

  fun setAlertsEnabled(enabled: Boolean) {
    _alertsEnabled.value = enabled
    prefs.edit().putBoolean(Alerts.KEY_ENABLED, enabled).apply()
    Alerts.schedule(ctx, enabled)
  }

  fun setAlertTemp(value: Int) {
    _alertTemp.value = value
    prefs.edit().putInt(Alerts.KEY_TEMP, value).apply()
  }

  fun setAlertBattery(value: Int) {
    _alertBattery.value = value
    prefs.edit().putInt(Alerts.KEY_BATTERY, value).apply()
  }

  private val _crashLog = MutableStateFlow(CrashLogger.read(ctx))
  val crashLog: StateFlow<String> = _crashLog.asStateFlow()

  fun refreshCrashLog() {
    _crashLog.value = CrashLogger.read(ctx)
  }

  fun clearCrashLog() {
    CrashLogger.clear(ctx)
    _crashLog.value = ""
  }
}
