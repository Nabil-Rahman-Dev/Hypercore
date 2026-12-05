package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsHistoryScreen(
  viewModel: HyperCoreViewModel,
  modifier: Modifier = Modifier
) {
  val boosts by viewModel.boostHistory.collectAsStateWithLifecycle()
  val securityScans by viewModel.securityHistory.collectAsStateWithLifecycle()
  val benchmarks by viewModel.benchmarkHistory.collectAsStateWithLifecycle()

  var selectedTab by remember { mutableStateOf("Boosts") }
  val tabs = listOf("Boosts", "Security", "Benchmarks")
  val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Reports & History",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Diagnostics & Audit History",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            modifier = Modifier.testTag("history_back_button")
          ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { viewModel.clearAllHistory() },
            modifier = Modifier.testTag("clear_history_button")
          ) {
            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear History")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = modifier.testTag("reports_history_screen")
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(tabs) { tab ->
            FilterChip(
              selected = selectedTab == tab,
              onClick = { selectedTab = tab },
              label = {
                Text(
                  text = when (tab) {
                    "Boosts" -> "Boosts (${boosts.size})"
                    "Security" -> "Security (${securityScans.size})"
                    else -> "Benchmarks (${benchmarks.size})"
                  },
                  fontSize = 12.sp
                )
              }
            )
          }
        }
      }

      when (selectedTab) {
        "Boosts" -> {
          if (boosts.isEmpty()) {
            item {
              EmptyHistoryView("No boost optimizations recorded yet.")
            }
          } else {
            items(boosts) { b ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Filled.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Safe Performance Boost",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                    }
                    Text(
                      text = dateFormat.format(Date(b.timestamp)),
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Spacer(modifier = Modifier.height(8.dp))
                  InfoRow("RAM Reclaimed", "+${b.ramFreedMb} MB", valueColor = StatusGreen)
                  InfoRow("Volatile Cache Purged", "+${"%.1f".format(b.cacheClearedMb)} MB", valueColor = StatusGreen)
                  InfoRow("RAM Load", "${b.beforeRamPercent}% -> ${b.afterRamPercent}%")
                  InfoRow("SoC Temp", "${b.deviceTemp}°C")
                }
              }
            }
          }
        }

        "Security" -> {
          if (securityScans.isEmpty()) {
            item {
              EmptyHistoryView("No security audits recorded yet.")
            }
          } else {
            items(securityScans) { s ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Security Audit",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                    }
                    Text(
                      text = dateFormat.format(Date(s.timestamp)),
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Spacer(modifier = Modifier.height(8.dp))
                  InfoRow("Score", "${s.securityScore}/100", valueColor = if (s.securityScore >= 80) StatusGreen else StatusYellow)
                  InfoRow("Risk Level", s.riskLevel)
                  InfoRow("Issues Flagged", "${s.issuesCount} findings")
                  InfoRow("Summary", s.detailsSummary)
                }
              }
            }
          }
        }

        "Benchmarks" -> {
          if (benchmarks.isEmpty()) {
            item {
              EmptyHistoryView("No benchmarks executed yet.")
            }
          } else {
            items(benchmarks) { bm ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Filled.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Benchmark Record",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                    }
                    Text(
                      text = dateFormat.format(Date(bm.timestamp)),
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Spacer(modifier = Modifier.height(8.dp))
                  InfoRow("Total Score", "${bm.totalScore} pts", valueColor = MaterialTheme.colorScheme.primary)
                  InfoRow("Single-Core Compute", "${bm.singleCoreScore} pts")
                  InfoRow("Multi-Core Compute", "${bm.multiCoreScore} pts")
                  InfoRow("Memory Bandwidth", "${bm.memoryScore} pts")
                  InfoRow("Peak Temp", "${bm.deviceTemp}°C")
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun EmptyHistoryView(message: String) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = message,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}
