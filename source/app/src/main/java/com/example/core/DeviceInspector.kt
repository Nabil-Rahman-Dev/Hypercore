package com.example.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.display.DisplayManager
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.Process
import android.os.SystemClock
import android.view.Display
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.util.DisplayMetrics
import com.example.model.BatteryInfo
import com.example.model.BuildInfo
import com.example.model.CpuInfo
import com.example.model.DisplayInfo
import com.example.model.GpuInfo
import com.example.model.NetworkInfo
import com.example.model.RamInfo
import com.example.model.SensorItem
import com.example.model.StorageInfo
import com.example.model.ThermalInfo
import java.io.File
import java.io.RandomAccessFile
import java.net.NetworkInterface
import java.util.Collections

object DeviceInspector {

  fun getCpuInfo(): CpuInfo {
    val cores = Runtime.getRuntime().availableProcessors()
    val arch = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"
    var model = Build.HARDWARE
    if (model.isBlank() || model.equals("unknown", ignoreCase = true)) {
      model = Build.BOARD
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
      Build.SOC_MODEL.isNotBlank() && !Build.SOC_MODEL.equals("unknown", ignoreCase = true)
    ) {
      model = Build.SOC_MODEL
    }

    // Try reading /proc/cpuinfo for model name
    try {
      val cpuInfoFile = File("/proc/cpuinfo")
      if (cpuInfoFile.exists() && cpuInfoFile.canRead()) {
        cpuInfoFile.forEachLine { line ->
          if (line.startsWith("Hardware", ignoreCase = true) || line.startsWith("model name", ignoreCase = true)) {
            val parts = line.split(":")
            if (parts.size > 1 && parts[1].isNotBlank()) {
              model = parts[1].trim()
            }
          }
        }
      }
    } catch (_: Exception) {}

    // Read frequencies per core
    val currentFreqs = mutableListOf<Long>()
    var minFreq: Long = 0
    var maxFreq: Long = 0

    for (i in 0 until cores) {
      val freqFile = File("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")
      if (freqFile.exists() && freqFile.canRead()) {
        try {
          val freq = freqFile.readText().trim().toLongOrNull() ?: 0L
          currentFreqs.add(freq)
        } catch (_: Exception) {
          currentFreqs.add(0L)
        }
      } else {
        currentFreqs.add(0L)
      }
    }

    try {
      val minFile = File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_min_freq")
      if (minFile.exists() && minFile.canRead()) {
        minFreq = minFile.readText().trim().toLongOrNull() ?: 0L
      }
      val maxFile = File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")
      if (maxFile.exists() && maxFile.canRead()) {
        maxFreq = maxFile.readText().trim().toLongOrNull() ?: 0L
      }
    } catch (_: Exception) {}

    var governor = "N/A"
    try {
      val govFile = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor")
      if (govFile.exists() && govFile.canRead()) {
        governor = govFile.readText().trim()
      }
    } catch (_: Exception) {}

    val load = estimateCpuLoad()

    return CpuInfo(
      model = model,
      coreCount = cores,
      architecture = arch,
      minFreqKhz = minFreq,
      maxFreqKhz = maxFreq,
      currentFreqs = currentFreqs,
      governor = governor,
      loadPercent = load
    )
  }

  // Previous samples, used to compute a real delta instead of "since boot" totals.
  private var prevTotal = -1L
  private var prevIdle = -1L
  private var prevCpuMs = -1L
  private var prevWallMs = -1L

  @Synchronized
  private fun estimateCpuLoad(): Int {
    // 1) Whole-system load from /proc/stat (readable on Android 7 and some devices).
    try {
      RandomAccessFile("/proc/stat", "r").use { reader ->
        val line = reader.readLine()
        val toks = line.trim().split("\\s+".toRegex())
        if (toks.size >= 8 && toks[0] == "cpu") {
          val idle = toks[4].toLong() + (toks.getOrNull(5)?.toLongOrNull() ?: 0L)
          val total = toks.subList(1, minOf(toks.size, 9)).sumOf { it.toLongOrNull() ?: 0L }
          if (prevTotal >= 0 && total > prevTotal) {
            val dTotal = total - prevTotal
            val dIdle = (idle - prevIdle).coerceAtLeast(0)
            prevTotal = total
            prevIdle = idle
            return (((dTotal - dIdle) * 100) / dTotal).toInt().coerceIn(0, 100)
          }
          prevTotal = total
          prevIdle = idle
          if (prevTotal > 0) return 0
        }
      }
    } catch (_: Exception) {
    }

    // 2) Fallback: this app's own CPU usage (system-wide stats are blocked on Android 8+).
    val cpuMs = Process.getElapsedCpuTime()
    val wallMs = SystemClock.elapsedRealtime()
    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    val result = if (prevCpuMs >= 0 && wallMs > prevWallMs) {
      (((cpuMs - prevCpuMs) * 100f) / ((wallMs - prevWallMs) * cores)).toInt().coerceIn(0, 100)
    } else 0
    prevCpuMs = cpuMs
    prevWallMs = wallMs
    return result
  }

  @Volatile private var cachedGpu: Pair<String, String>? = null

  /** Reads the real GPU name/vendor from an off-screen EGL context. */
  private fun queryGpu(): Pair<String, String> {
    cachedGpu?.let { return it }
    var display = EGL14.EGL_NO_DISPLAY
    var ctx = EGL14.EGL_NO_CONTEXT
    var surface = EGL14.EGL_NO_SURFACE
    var result = Pair("Unknown GPU", Build.MANUFACTURER)
    try {
      display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
      val ver = IntArray(2)
      if (display != EGL14.EGL_NO_DISPLAY && EGL14.eglInitialize(display, ver, 0, ver, 1)) {
        val attribs = intArrayOf(
          EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
          EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
          EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val num = IntArray(1)
        EGL14.eglChooseConfig(display, attribs, 0, configs, 0, 1, num, 0)
        if (num[0] > 0 && configs[0] != null) {
          ctx = EGL14.eglCreateContext(
            display, configs[0], EGL14.EGL_NO_CONTEXT,
            intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0
          )
          surface = EGL14.eglCreatePbufferSurface(
            display, configs[0],
            intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0
          )
          if (EGL14.eglMakeCurrent(display, surface, surface, ctx)) {
            val renderer = GLES20.glGetString(GLES20.GL_RENDERER)
            val vendor = GLES20.glGetString(GLES20.GL_VENDOR)
            if (!renderer.isNullOrBlank()) {
              result = Pair(renderer, vendor ?: Build.MANUFACTURER)
            }
          }
        }
      }
    } catch (_: Throwable) {
    } finally {
      try {
        if (display != EGL14.EGL_NO_DISPLAY) {
          EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
          if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface)
          if (ctx != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, ctx)
          EGL14.eglTerminate(display)
        }
      } catch (_: Throwable) {
      }
    }
    cachedGpu = result
    return result
  }

  fun getGpuInfo(context: Context): GpuInfo {
    val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val glVersion = actManager.deviceConfigurationInfo.glEsVersion
    val (renderer, vendor) = queryGpu()
    return GpuInfo(
      renderer = renderer,
      vendor = vendor,
      version = "OpenGL ES $glVersion",
      isAvailable = renderer != "Unknown GPU"
    )
  }

  fun getRamInfo(context: Context): RamInfo {
    val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    actManager.getMemoryInfo(memInfo)

    val rawTotal = memInfo.totalMem
    val rawAvail = memInfo.availMem
    val total = rawTotal.coerceAtLeast(0L)
    val avail = rawAvail.coerceIn(0L, total)
    val used = (total - avail).coerceAtLeast(0)
    val percent = if (total > 0) (((used.toDouble() / total.toDouble())) * 100).toInt() else 0

    return RamInfo(
      totalBytes = total,
      availableBytes = avail,
      usedBytes = used,
      usagePercent = percent.coerceIn(0, 100),
      thresholdBytes = memInfo.threshold,
      isLowMemory = memInfo.lowMemory
    )
  }

  fun getStorageInfo(): StorageInfo {
    var blockSize = 0L
    var totalBlocks = 0L
    var availBlocks = 0L
    try {
      val stat = StatFs(Environment.getDataDirectory().path)
      blockSize = stat.blockSizeLong
      totalBlocks = stat.blockCountLong
      availBlocks = stat.availableBlocksLong
    } catch (_: Exception) {
    }

    val rawTotal = totalBlocks * blockSize
    val rawFree = availBlocks * blockSize
    val total = rawTotal.coerceAtLeast(0L)
    val free = rawFree.coerceIn(0L, total)
    val used = (total - free).coerceAtLeast(0)
    val percent = if (total > 0) (((used.toDouble() / total.toDouble())) * 100).toInt() else 0

    return StorageInfo(
      totalBytes = total,
      freeBytes = free,
      usedBytes = used,
      usagePercent = percent.coerceIn(0, 100)
    )
  }

  fun getDisplayInfo(context: Context): DisplayInfo {
    val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    val display = dm.getDisplay(Display.DEFAULT_DISPLAY)
    val metrics = DisplayMetrics()
    var refreshRate = 60f
    var isHdr = false
    if (display != null) {
      @Suppress("DEPRECATION")
      display.getRealMetrics(metrics)
      refreshRate = display.refreshRate
      isHdr = try {
        if (Build.VERSION.SDK_INT >= 34) {
          display.mode.supportedHdrTypes.isNotEmpty()
        } else {
          @Suppress("DEPRECATION")
          display.hdrCapabilities?.supportedHdrTypes?.isNotEmpty() == true
        }
      } catch (_: Exception) {
        false
      }
    } else {
      metrics.setTo(context.resources.displayMetrics)
    }
    return DisplayInfo(
      resolution = "${metrics.widthPixels} x ${metrics.heightPixels}",
      refreshRate = refreshRate,
      densityDpi = metrics.densityDpi,
      isHdrSupported = isHdr
    )
  }

  fun getBatteryInfo(context: Context): BatteryInfo {
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    val intent = context.registerReceiver(null, filter)

    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 50
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: 100
    val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 50

    val statusVal = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = statusVal == BatteryManager.BATTERY_STATUS_CHARGING ||
        statusVal == BatteryManager.BATTERY_STATUS_FULL

    val statusStr = when (statusVal) {
      BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
      BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
      BatteryManager.BATTERY_STATUS_FULL -> "Full"
      BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
      else -> "Normal"
    }

    val healthVal = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
    val healthStr = when (healthVal) {
      BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
      BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
      BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
      BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
      BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
      BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
      else -> "Good"
    }

    val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: 0
    val pluggedStr = when (plugged) {
      BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast Charger"
      BatteryManager.BATTERY_PLUGGED_USB -> "USB Cable"
      BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Dock"
      else -> "Battery Discharging"
    }

    val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 3800
    val tempRaw = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 295
    val tempC = tempRaw / 10.0f
    val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Li-ion"

    return BatteryInfo(
      level = batteryPct,
      isCharging = isCharging,
      status = statusStr,
      health = healthStr,
      pluggedType = pluggedStr,
      voltageMv = voltage,
      temperatureC = tempC,
      technology = tech
    )
  }

  fun getThermalInfo(context: Context): ThermalInfo {
    val batteryInfo = getBatteryInfo(context)
    var thermalStatus = "Normal"
    var thermalLevel = 0
    var isThrottled = false

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
      pm?.let {
        thermalLevel = it.currentThermalStatus
        thermalStatus = when (thermalLevel) {
          PowerManager.THERMAL_STATUS_NONE -> "Nominal (Cool)"
          PowerManager.THERMAL_STATUS_LIGHT -> "Light Warmth"
          PowerManager.THERMAL_STATUS_MODERATE -> "Moderate Warmth"
          PowerManager.THERMAL_STATUS_SEVERE -> "Severe Throttle Active"
          PowerManager.THERMAL_STATUS_CRITICAL -> "Critical Heat"
          PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency Cooldown"
          PowerManager.THERMAL_STATUS_SHUTDOWN -> "Hardware Shutdown Imminent"
          else -> "Standard"
        }
        isThrottled = thermalLevel >= PowerManager.THERMAL_STATUS_MODERATE
      }
    } else {
      if (batteryInfo.temperatureC > 42.0f) {
        thermalStatus = "Elevated Heat"
        thermalLevel = 2
        isThrottled = true
      }
    }

    return ThermalInfo(
      thermalStatus = thermalStatus,
      thermalLevel = thermalLevel,
      temperatureC = batteryInfo.temperatureC,
      isThrottled = isThrottled
    )
  }

  fun getSensorsList(context: Context): List<SensorItem> {
    val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val sensors = sm.getSensorList(Sensor.TYPE_ALL)
    return sensors.take(30).map { sensor ->
      val typeName = when (sensor.type) {
        Sensor.TYPE_ACCELEROMETER -> "Accelerometer"
        Sensor.TYPE_GYROSCOPE -> "Gyroscope"
        Sensor.TYPE_MAGNETIC_FIELD -> "Magnetometer"
        Sensor.TYPE_LIGHT -> "Light Sensor"
        Sensor.TYPE_PRESSURE -> "Barometer"
        Sensor.TYPE_PROXIMITY -> "Proximity"
        Sensor.TYPE_GRAVITY -> "Gravity"
        Sensor.TYPE_LINEAR_ACCELERATION -> "Linear Acceleration"
        Sensor.TYPE_ROTATION_VECTOR -> "Rotation Vector"
        Sensor.TYPE_RELATIVE_HUMIDITY -> "Humidity"
        Sensor.TYPE_AMBIENT_TEMPERATURE -> "Ambient Temp"
        Sensor.TYPE_STEP_COUNTER -> "Step Counter"
        else -> "Sensor #${sensor.type}"
      }
      SensorItem(
        name = sensor.name,
        typeName = typeName,
        vendor = sensor.vendor,
        powerMa = sensor.power,
        resolution = sensor.resolution
      )
    }
  }

  fun getBuildInfo(): BuildInfo {
    return BuildInfo(
      manufacturer = Build.MANUFACTURER,
      brand = Build.BRAND,
      model = Build.MODEL,
      device = Build.DEVICE,
      board = Build.BOARD,
      hardware = Build.HARDWARE,
      androidVersion = Build.VERSION.RELEASE,
      apiLevel = Build.VERSION.SDK_INT,
      securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Build.VERSION.SECURITY_PATCH else "N/A",
      kernelVersion = System.getProperty("os.version") ?: "Linux Kernel",
      buildId = Build.DISPLAY
    )
  }

  fun getNetworkInfo(context: Context): NetworkInfo {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork
    val caps = if (network != null) cm.getNetworkCapabilities(network) else null

    var typeName = "Disconnected"
    var downSpeed = 0
    var upSpeed = 0
    var isMetered = false

    if (caps != null) {
      typeName = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular (Mobile Data)"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN Tunnel"
        else -> "Active Network"
      }
      downSpeed = caps.linkDownstreamBandwidthKbps / 1000
      upSpeed = caps.linkUpstreamBandwidthKbps / 1000
      isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    return NetworkInfo(
      isConnected = caps != null,
      typeName = typeName,
      linkDownSpeedMbps = downSpeed,
      linkUpSpeedMbps = upSpeed,
      ipAddress = getLocalIpAddress(cm, network),
      isMetered = isMetered
    )
  }

  private fun getLocalIpAddress(cm: ConnectivityManager, network: android.net.Network?): String {
    // Prefer the address of the ACTIVE network.
    try {
      if (network != null) {
        val props = cm.getLinkProperties(network)
        val v4 = props?.linkAddresses?.map { it.address }?.firstOrNull {
          !it.isLoopbackAddress && it.hostAddress?.contains(':') == false
        }
        if (v4 != null) return v4.hostAddress ?: "N/A"
      }
    } catch (_: Exception) {
    }
    try {
      val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
      for (intf in interfaces) {
        for (addr in Collections.list(intf.inetAddresses)) {
          if (!addr.isLoopbackAddress) {
            val sAddr = addr.hostAddress ?: ""
            if (sAddr.indexOf(':') < 0) return sAddr
          }
        }
      }
    } catch (_: Exception) {
    }
    return "N/A"
  }
}
