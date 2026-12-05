package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LineChart
import com.example.ui.components.SectionCard
import com.example.ui.components.ToolScaffold
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.ui.tr
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@Composable
fun InsightsScreen(
  viewModel: HyperCoreViewModel,
  modifier: Modifier = Modifier
) {
  val history by viewModel.history.collectAsStateWithLifecycle()
  val benchmarks by viewModel.benchmarkHistory.collectAsStateWithLifecycle()

  val cpu = history.map { it.cpuPercent.toFloat() }
  val ram = history.map { it.ramPercent.toFloat() }
  val temp = history.map { it.tempC }
  val bat = history.map { it.batteryPercent.toFloat() }
  val bench = benchmarks.sortedBy { it.timestamp }.map { it.totalScore.toFloat() }

  ToolScaffold(
    title = tr("Live Charts", "লাইভ চার্ট"),
    subtitle = tr("Last few minutes (updates every 2s)", "শেষ কয়েক মিনিট (প্রতি ২ সেকেন্ডে)"),
    onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
    modifier = modifier
  ) {
    item(key = "live") {
      SectionCard(title = tr("Live monitor", "লাইভ মনিটর"), icon = Icons.Filled.ShowChart) {
        if (history.size < 2) {
          Text(tr("Collecting data...", "তথ্য সংগ্রহ হচ্ছে..."), fontSize = 13.sp)
        } else {
          LineChart(cpu, tr("CPU load", "CPU লোড"), "${cpu.last().toInt()}%", StatusBlue, minValue = 0f, maxValue = 100f)
          Spacer(Modifier.height(14.dp))
          LineChart(ram, tr("RAM usage", "RAM ব্যবহার"), "${ram.last().toInt()}%", StatusGreen, minValue = 0f, maxValue = 100f)
          Spacer(Modifier.height(14.dp))
          LineChart(temp, tr("Temperature", "তাপমাত্রা"), "${temp.last()}°C", StatusRed)
          Spacer(Modifier.height(14.dp))
          LineChart(bat, tr("Battery", "ব্যাটারি"), "${bat.last().toInt()}%", StatusYellow, minValue = 0f, maxValue = 100f)
        }
      }
    }
    item(key = "bench") {
      SectionCard(title = tr("Benchmark history", "বেঞ্চমার্ক ইতিহাস"), icon = Icons.Filled.ShowChart) {
        if (bench.size < 2) {
          Text(
            tr("Run the benchmark at least twice to see a trend.", "ট্রেন্ড দেখতে কমপক্ষে দুইবার বেঞ্চমার্ক চালান।"),
            fontSize = 13.sp
          )
        } else {
          LineChart(bench, tr("Total score", "মোট স্কোর"), "${bench.last().toInt()}", Color(0xFFC084FC))
        }
      }
    }
  }
}
