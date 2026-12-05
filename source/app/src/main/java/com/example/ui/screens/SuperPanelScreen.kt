package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.PerformanceProfile
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionCard
import com.example.ui.components.UnsupportedBadge
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperPanelScreen(
  viewModel: HyperCoreViewModel,
  modifier: Modifier = Modifier
) {
  val isUnlocked by viewModel.superPanelUnlocked.collectAsStateWithLifecycle()
  val cpu by viewModel.cpuInfo.collectAsStateWithLifecycle()
  val gpu by viewModel.gpuInfo.collectAsStateWithLifecycle()
  val thermal by viewModel.thermalInfo.collectAsStateWithLifecycle()
  val battery by viewModel.batteryInfo.collectAsStateWithLifecycle()
  val profile by viewModel.performanceProfile.collectAsStateWithLifecycle()
  val keepAwake by viewModel.keepScreenAwake.collectAsStateWithLifecycle()
  val highForceMode by viewModel.highForceMode.collectAsStateWithLifecycle()
  val highForceCpu by viewModel.highForceCpuBoost.collectAsStateWithLifecycle()
  val highForceGpu by viewModel.highForceGpuTurbo.collectAsStateWithLifecycle()
  val highForceThermal by viewModel.highForceThermalGuard.collectAsStateWithLifecycle()
  val controls = viewModel.getSuperPanelControls()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "SUPER PANEL",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
              )
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(4.dp)
              ) {
                Text(
                  text = "ADVANCED",
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Black,
                  color = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
              }
            }
            Text(
              text = "Hardware Control & Diagnostics",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            modifier = Modifier.testTag("super_panel_back_button")
          ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { viewModel.lockSuperPanel() },
            modifier = Modifier.testTag("super_panel_lock_action")
          ) {
            Icon(Icons.Filled.Lock, contentDescription = "Lock Panel", tint = StatusYellow)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = modifier.testTag("super_panel_screen")
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

      // 1. Safety & Kernel Sandboxing Notice
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = StatusGreen.copy(alpha = 0.08f)
          ),
          border = androidx.compose.foundation.BorderStroke(1.dp, StatusGreen.copy(alpha = 0.3f))
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Filled.Security,
              contentDescription = null,
              tint = StatusGreen,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Hardware Safety Enforcement Active",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "HyperCore operates strictly within certified Android kernel boundaries. This app never changes CPU/GPU clocks or voltage.",
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // 2. High Force Hardware Overdrive Master Panel
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (highForceMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
          ),
          border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (highForceMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
          )
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (highForceMode) StatusGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Filled.Speed,
                    contentDescription = null,
                    tint = if (highForceMode) StatusGreen else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "PERFORMANCE MODE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = if (highForceMode) "Performance mode requested" else "Sustained performance & max refresh rate",
                    fontSize = 11.sp,
                    color = if (highForceMode) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              Switch(
                checked = highForceMode,
                onCheckedChange = { viewModel.toggleHighForceMode(it) },
                modifier = Modifier.testTag("high_force_master_switch")
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = "Asks Android for sustained performance (steadier speed in long sessions) and the highest screen refresh rate while this app is open. No root or overclocking is used, so results depend on your device.",
              fontSize = 11.sp,
              lineHeight = 15.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                color = if (highForceCpu) StatusGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
              ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("SUSTAINED PERF", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(if (highForceCpu) "REQUESTED" else "DYNAMIC", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = if (highForceCpu) StatusGreen else MaterialTheme.colorScheme.onSurface)
                }
              }

              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                color = if (highForceGpu) StatusGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
              ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("REFRESH RATE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(if (highForceGpu) "MAX" else "STANDARD", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = if (highForceGpu) StatusGreen else MaterialTheme.colorScheme.onSurface)
                }
              }

              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                color = if (highForceThermal) StatusGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
              ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("THERMAL WATCH", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(if (highForceThermal) "ACTIVE" else "OFF", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = if (highForceThermal) StatusGreen else MaterialTheme.colorScheme.onSurface)
                }
              }
            }
          }
        }
      }

      // 3. CPU Performance & Frequency Monitoring
      item {
        SectionCard(title = "CPU Performance & Governors", icon = Icons.Filled.Memory) {
          InfoRow("CPU Chipset / Architecture", "${cpu.model} (${cpu.architecture})")
          InfoRow("Active CPU Cores", "${cpu.coreCount} Cores Online")
          InfoRow("Kernel Scaling Governor", cpu.governor)
          InfoRow("Real-Time Load", "${cpu.loadPercent}%", valueColor = MaterialTheme.colorScheme.primary)

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Core Frequencies:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(6.dp))

          // Frequency indicators
          for (i in 0 until cpu.coreCount.coerceAtMost(8)) {
            val freq = if (i < cpu.currentFreqs.size && cpu.currentFreqs[i] > 0)
              "${cpu.currentFreqs[i] / 1000} MHz"
            else
              "N/A (hidden by Android)"
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Core #$i", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(freq, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (highForceCpu) StatusGreen else MaterialTheme.colorScheme.onSurface)
            }
          }
        }
      }

      // 4. GPU Performance
      item {
        SectionCard(title = "GPU Performance", icon = Icons.Filled.Speed) {
          InfoRow("Renderer", gpu.renderer)
          InfoRow("GPU Vendor", gpu.vendor)
          InfoRow("Driver API", gpu.version)
          InfoRow("Max Refresh Rate Request", if (highForceGpu) "Requested" else "System Managed", valueColor = if (highForceGpu) StatusGreen else MaterialTheme.colorScheme.primary)
        }
      }

      // 5. Thermal Monitoring & Battery
      item {
        SectionCard(title = "Thermal Zone & Power Telemetry", icon = Icons.Filled.Thermostat) {
          InfoRow("SoC Temperature", "${thermal.temperatureC}°C")
          InfoRow("Thermal Zone Level", "${thermal.thermalLevel} (${thermal.thermalStatus})")
          InfoRow("Thermal Throttling Guard", if (highForceThermal) "Watching" else "Off", valueColor = StatusGreen)
          InfoRow("Battery Level", "${battery.level}%")
          InfoRow("Battery Voltage", "${battery.voltageMv} mV")
          InfoRow("Power Health", battery.health, valueColor = StatusGreen)
        }
      }

      // 6. Active Hardware Controls & Force Overrides
      item {
        Text(
          text = "Active Hardware Controls & Force Overrides",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(top = 6.dp)
        )
      }

      items(controls) { ctrl ->
        val isCtrlActive = when (ctrl.id) {
          "high_force_master" -> highForceMode
          "cpu_gov" -> highForceCpu
          "gpu_clock" -> highForceGpu
          "cpu_overclock" -> false
          "thermal_bypass" -> highForceThermal
          "keep_awake" -> keepAwake
          else -> true
        }

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = ctrl.name,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = ctrl.description,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isCtrlActive) StatusGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
              ) {
                Text(
                  text = ctrl.statusValue,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isCtrlActive) StatusGreen else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  maxLines = 1,
                  softWrap = false
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Row / Toggle for each control
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Status: ${if (isCtrlActive) "ACTIVE & ENABLED" else "AVAILABLE"}",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isCtrlActive) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant
              )

              when (ctrl.id) {
                "high_force_master" -> {
                  Switch(
                    checked = highForceMode,
                    onCheckedChange = { viewModel.toggleHighForceMode(it) },
                    modifier = Modifier.testTag("toggle_master_mode")
                  )
                }
                "cpu_gov" -> {
                  Switch(
                    checked = highForceCpu,
                    onCheckedChange = { viewModel.toggleHighForceCpuBoost(it) },
                    modifier = Modifier.testTag("toggle_cpu_${ctrl.id}")
                  )
                }
                "gpu_clock" -> {
                  Switch(
                    checked = highForceGpu,
                    onCheckedChange = { viewModel.toggleHighForceGpuTurbo(it) },
                    modifier = Modifier.testTag("toggle_gpu_clock")
                  )
                }
                "thermal_bypass" -> {
                  Switch(
                    checked = highForceThermal,
                    onCheckedChange = { viewModel.toggleHighForceThermalGuard(it) },
                    modifier = Modifier.testTag("toggle_thermal_guard")
                  )
                }
                "art_heap_trim" -> {
                  Button(
                    onClick = { viewModel.executeArtHeapTrim() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("heap_trim_button_item")
                  ) {
                    Text("Clean Memory", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
                "keep_awake" -> {
                  Switch(
                    checked = keepAwake,
                    onCheckedChange = { viewModel.toggleKeepScreenAwake(it) },
                    modifier = Modifier.testTag("toggle_keep_awake_item")
                  )
                }
                else -> {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusGreen.copy(alpha = 0.12f)
                  ) {
                    Text(
                      text = if (ctrl.isSupported) "SUPPORTED" else "READ-ONLY",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (ctrl.isSupported) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 8. Restore Defaults & Reset
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "Reset Hardware Settings",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Revert performance profile back to Balanced and turn off keep-awake and performance requests.",
              fontSize = 11.sp,
              textAlign = androidx.compose.ui.text.style.TextAlign.Center,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = { viewModel.restoreSuperPanelDefaults() },
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("super_panel_restore_defaults")
            ) {
              Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Restore Defaults", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
