package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.DeviceHub
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionCard
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneInfoScreen(
  viewModel: HyperCoreViewModel,
  modifier: Modifier = Modifier
) {
  val cpu by viewModel.cpuInfo.collectAsStateWithLifecycle()
  val gpu by viewModel.gpuInfo.collectAsStateWithLifecycle()
  val ram by viewModel.ramInfo.collectAsStateWithLifecycle()
  val storage by viewModel.storageInfo.collectAsStateWithLifecycle()
  val display by viewModel.displayInfo.collectAsStateWithLifecycle()
  val battery by viewModel.batteryInfo.collectAsStateWithLifecycle()
  val thermal by viewModel.thermalInfo.collectAsStateWithLifecycle()
  val build by viewModel.buildInfo.collectAsStateWithLifecycle()
  val network by viewModel.networkInfo.collectAsStateWithLifecycle()
  val sensors by viewModel.sensors.collectAsStateWithLifecycle()

  var selectedFilter by remember { mutableStateOf("All") }
  val filters = listOf("All", "Hardware", "System", "Battery & Thermal", "Sensors")

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Phone Information",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "${build.manufacturer} ${build.model} • Android ${build.androidVersion}",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            modifier = Modifier.testTag("phone_info_back_button")
          ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = modifier.testTag("phone_info_screen")
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Filter row
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(filters) { f ->
            FilterChip(
              selected = selectedFilter == f,
              onClick = { selectedFilter = f },
              label = { Text(f, fontSize = 12.sp) }
            )
          }
        }
      }

      // 1. CPU
      if (selectedFilter in listOf("All", "Hardware")) {
        item {
          SectionCard(title = "CPU & Compute Architecture", icon = Icons.Filled.Memory) {
            InfoRow("Processor / Hardware", cpu.model)
            InfoRow("CPU Cores", "${cpu.coreCount} Active Threads")
            InfoRow("Instruction Architecture", cpu.architecture)
            InfoRow("Governor", cpu.governor)
            if (cpu.minFreqKhz > 0) InfoRow("Min Frequency", "${cpu.minFreqKhz / 1000} MHz")
            if (cpu.maxFreqKhz > 0) InfoRow("Max Frequency", "${cpu.maxFreqKhz / 1000} MHz")
            InfoRow("Real-Time Load", "${cpu.loadPercent}%")
          }
        }
      }

      // 2. GPU
      if (selectedFilter in listOf("All", "Hardware")) {
        item {
          SectionCard(title = "GPU & Graphical Pipeline", icon = Icons.Filled.Tv) {
            InfoRow("Graphics Engine", gpu.renderer)
            InfoRow("GPU Vendor", gpu.vendor)
            InfoRow("OpenGL ES API", gpu.version)
            InfoRow("Hardware Rasterization", if (gpu.isAvailable) "Active" else "Software")
          }
        }
      }

      // 3. RAM
      if (selectedFilter in listOf("All", "Hardware")) {
        item {
          SectionCard(title = "RAM & Memory Subsystem", icon = Icons.Filled.DeveloperBoard) {
            val totalMb = ram.totalBytes / (1024 * 1024)
            val availMb = ram.availableBytes / (1024 * 1024)
            val usedMb = ram.usedBytes / (1024 * 1024)
            val threshMb = ram.thresholdBytes / (1024 * 1024)
            InfoRow("Total Physical RAM", "${totalMb / 1024.0} GB ($totalMb MB)")
            InfoRow("Used RAM", "$usedMb MB (${ram.usagePercent}%)")
            InfoRow("Available Headroom", "$availMb MB")
            InfoRow("Low-Memory Threshold", "$threshMb MB")
            InfoRow(
              "Memory Status",
              if (ram.isLowMemory) "Low Memory Pressure" else "Normal Bandwidth",
              valueColor = if (ram.isLowMemory) StatusRed else StatusGreen
            )
          }
        }
      }

      // 4. Storage
      if (selectedFilter in listOf("All", "Hardware")) {
        item {
          SectionCard(title = "Internal Storage Volume", icon = Icons.Filled.Storage) {
            val totalGb = storage.totalBytes / (1024.0 * 1024 * 1024)
            val freeGb = storage.freeBytes / (1024.0 * 1024 * 1024)
            val usedGb = storage.usedBytes / (1024.0 * 1024 * 1024)
            InfoRow("Total Storage Capacity", String.format("%.2f GB", totalGb))
            InfoRow("Used Storage Space", String.format("%.2f GB (%d%%)", usedGb, storage.usagePercent))
            InfoRow("Available Free Space", String.format("%.2f GB", freeGb))
            InfoRow("File System Path", "/data")
          }
        }
      }

      // 5. Display
      if (selectedFilter in listOf("All", "Hardware")) {
        item {
          SectionCard(title = "Display & Screen Geometry", icon = Icons.Filled.Tv) {
            InfoRow("Resolution", display.resolution)
            InfoRow("Dynamic Refresh Rate", "${display.refreshRate.toInt()} Hz")
            InfoRow("Screen Density", "${display.densityDpi} DPI")
            InfoRow("HDR 10/HLG Support", if (display.isHdrSupported) "Supported" else "Standard SDR")
          }
        }
      }

      // 6. Battery & Temperature
      if (selectedFilter in listOf("All", "Battery & Thermal")) {
        item {
          SectionCard(title = "Battery & Power Subsystem", icon = Icons.Filled.BatteryChargingFull) {
            InfoRow("Charge Level", "${battery.level}%")
            InfoRow("Power State", battery.status)
            InfoRow("Health Condition", battery.health, valueColor = StatusGreen)
            InfoRow("Plugged Source", battery.pluggedType)
            InfoRow("Voltage", "${battery.voltageMv} mV")
            InfoRow("Battery Core Temp", "${battery.temperatureC}°C")
            InfoRow("Chemistry", battery.technology)
          }
        }

        item {
          SectionCard(title = "SoC Thermal Monitoring", icon = Icons.Filled.Thermostat) {
            InfoRow("Thermal Level", "${thermal.thermalLevel} / 6")
            InfoRow("Thermal Zone Status", thermal.thermalStatus)
            InfoRow("Reported Temperature", "${thermal.temperatureC}°C")
            InfoRow(
              "Hardware Throttling",
              if (thermal.isThrottled) "Active (Cooldown in progress)" else "Inactive (Peak clock allowed)",
              valueColor = if (thermal.isThrottled) StatusRed else StatusGreen
            )
          }
        }
      }

      // 7. System & Build & Network
      if (selectedFilter in listOf("All", "System")) {
        item {
          SectionCard(title = "Android OS & Platform Build", icon = Icons.Filled.PhoneAndroid) {
            InfoRow("Android Version", "Android ${build.androidVersion}")
            InfoRow("API Level", "SDK ${build.apiLevel}")
            InfoRow("Security Patch Level", build.securityPatch)
            InfoRow("Kernel Version", build.kernelVersion)
            InfoRow("Build Display ID", build.buildId)
            InfoRow("Device Model", build.model)
            InfoRow("Manufacturer", build.manufacturer)
            InfoRow("Hardware / Board", "${build.hardware} (${build.board})")
          }
        }

        item {
          SectionCard(title = "Network & Interfaces", icon = Icons.Filled.Wifi) {
            InfoRow("Connection Status", if (network.isConnected) "Online" else "Offline")
            InfoRow("Active Interface", network.typeName)
            InfoRow("Local IP Address", network.ipAddress)
            if (network.linkDownSpeedMbps > 0) InfoRow("Downstream Link", "${network.linkDownSpeedMbps} Mbps")
            if (network.linkUpSpeedMbps > 0) InfoRow("Upstream Link", "${network.linkUpSpeedMbps} Mbps")
            InfoRow("Metered Network", if (network.isMetered) "Metered Connection" else "Unmetered")
          }
        }
      }

      // 8. Sensors
      if (selectedFilter in listOf("All", "Sensors")) {
        item {
          SectionCard(title = "Hardware Sensor Array (${sensors.size})", icon = Icons.Filled.Sensors) {
            sensors.forEach { sensor ->
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp)
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Text(
                      text = sensor.typeName,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                      text = "${sensor.powerMa} mA",
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.primary
                    )
                  }
                  Text(
                    text = sensor.name,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = "Vendor: ${sensor.vendor}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
