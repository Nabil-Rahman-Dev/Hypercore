package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.PerformanceProfile
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionCard
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceScreen(
  viewModel: HyperCoreViewModel,
  modifier: Modifier = Modifier
) {
  val cpu by viewModel.cpuInfo.collectAsStateWithLifecycle()
  val gpu by viewModel.gpuInfo.collectAsStateWithLifecycle()
  val ram by viewModel.ramInfo.collectAsStateWithLifecycle()
  val storage by viewModel.storageInfo.collectAsStateWithLifecycle()
  val thermal by viewModel.thermalInfo.collectAsStateWithLifecycle()
  val profile by viewModel.performanceProfile.collectAsStateWithLifecycle()
  val lastBoost by viewModel.lastBoostResult.collectAsStateWithLifecycle()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Performance Center",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Live Optimization & Monitoring",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            modifier = Modifier.testTag("perf_back_button")
          ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = modifier.testTag("performance_screen")
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

      // 1. Live Performance Bars
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Real-Time Resource Load",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            // CPU
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("CPU Load (${cpu.coreCount} Cores)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("${cpu.loadPercent}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { cpu.loadPercent / 100f },
              modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // RAM
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("RAM Subsystem (${ram.usedBytes / (1024 * 1024)} MB Used)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("${ram.usagePercent}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { ram.usagePercent / 100f },
              modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = MaterialTheme.colorScheme.secondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Storage
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Storage Capacity", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("${storage.usagePercent}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { storage.usagePercent / 100f },
              modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = MaterialTheme.colorScheme.tertiary
            )
          }
        }
      }

      // 2. Performance Profiles (Eco, Balanced, Game Mode)
      item {
        SectionCard(title = "Performance Modes", icon = Icons.Filled.Tune) {
          PerformanceProfile.values().forEach { itemProfile ->
            val isSelected = itemProfile == profile
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable { viewModel.setPerformanceProfile(itemProfile) }
                .testTag("perf_mode_${itemProfile.name.lowercase()}"),
              colors = CardDefaults.cardColors(
                containerColor = if (isSelected)
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                else
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
              ),
              shape = RoundedCornerShape(12.dp),
              border = if (isSelected)
                androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
              else null
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = itemProfile.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                  )
                  if (isSelected) {
                    Surface(
                      color = MaterialTheme.colorScheme.primary,
                      shape = RoundedCornerShape(6.dp)
                    ) {
                      Text(
                        text = "Active",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = itemProfile.description,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }

      // 3. Thermal Status & GPU
      item {
        SectionCard(title = "Thermal & Graphic Pipeline", icon = Icons.Filled.Thermostat) {
          InfoRow("SoC Temperature", "${thermal.temperatureC}°C")
          InfoRow("Thermal Zone", thermal.thermalStatus)
          InfoRow("GPU Pipeline", gpu.renderer)
          InfoRow("OpenGL API", gpu.version)
          InfoRow("Thermal Throttling", if (thermal.isThrottled) "Active" else "Nominal", valueColor = if (thermal.isThrottled) StatusRed else StatusGreen)
        }
      }

      // 4. Before / After Comparison
      item {
        SectionCard(title = "Before / After Optimization Test", icon = Icons.Filled.CompareArrows) {
          if (lastBoost != null) {
            Column {
              InfoRow("RAM Usage Before", "${lastBoost?.beforeRamPercent}%", valueColor = StatusYellow)
              InfoRow("RAM Usage After", "${lastBoost?.afterRamPercent}%", valueColor = StatusGreen)
              InfoRow("Memory Reclaimed", "+${lastBoost?.ramFreedMb} MB", valueColor = StatusGreen)
              InfoRow("Cache Flushed", "+${"%.1f".format(lastBoost?.cacheClearedMb ?: 0f)} MB", valueColor = StatusGreen)
              InfoRow("SoC Temperature", "${lastBoost?.deviceTemp}°C")

              Spacer(modifier = Modifier.height(10.dp))
              Button(
                onClick = { viewModel.openBoostPreview() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
              ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Run New Boost Optimization", fontWeight = FontWeight.Bold)
              }
            }
          } else {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "No optimization has been recorded in this session yet.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(8.dp))
              Button(
                onClick = { viewModel.openBoostPreview() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
              ) {
                Text("Execute Initial Boost", fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      // 5. Benchmark quick action
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Hardware Benchmark Suite",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Run multi-threaded mathematical and memory throughput benchmarks to measure device index.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = { viewModel.navigateTo(AppScreen.BENCHMARK) },
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
              Text("Benchmark", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
