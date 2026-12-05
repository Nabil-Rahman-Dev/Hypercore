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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionCard
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BenchmarkScreen(
  viewModel: HyperCoreViewModel,
  modifier: Modifier = Modifier
) {
  val isTesting by viewModel.isBenchmarking.collectAsStateWithLifecycle()
  val phase by viewModel.benchmarkPhase.collectAsStateWithLifecycle()
  val progress by viewModel.benchmarkProgress.collectAsStateWithLifecycle()
  val latest by viewModel.latestBenchmark.collectAsStateWithLifecycle()
  val previous by viewModel.previousBenchmark.collectAsStateWithLifecycle()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Benchmark Suite",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "CPU & Memory Index",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            modifier = Modifier.testTag("benchmark_back_button")
          ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = modifier.testTag("benchmark_screen")
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

      // 1. Action Card / In Progress Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            if (isTesting) {
              CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(72.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 6.dp
              )
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = phase,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(10.dp))
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary
              )
            } else {
              if (latest != null) {
                Surface(
                  color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                  shape = RoundedCornerShape(12.dp)
                ) {
                  Text(
                    text = "LATEST BENCHMARK INDEX",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                  text = "${latest?.totalScore}",
                  fontSize = 42.sp,
                  fontWeight = FontWeight.Black,
                  color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                  text = "Composite Compute & Bandwidth Score",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))
              } else {
                Icon(
                  imageVector = Icons.Filled.Assessment,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "Ready to Run Benchmark",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Executes prime calculations, multithreaded matrix ops, and RAM allocation pipelines.",
                  fontSize = 12.sp,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
              }

              Button(
                onClick = { viewModel.runBenchmarkTest() },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("run_benchmark_button"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary
                )
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (latest != null) "Re-Run Benchmark" else "Start Benchmark",
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      // 2. Score Breakdown
      if (latest != null) {
        item {
          SectionCard(title = "Benchmark Score Breakdown", icon = Icons.Filled.Speed) {
            InfoRow("Single-Core Compute", "${latest?.singleCoreScore} pts")
            InfoRow("Multi-Core Parallelism", "${latest?.multiCoreScore} pts")
            InfoRow("Memory Bandwidth", "${latest?.memoryScore} pts")
            InfoRow("Duration", "${latest?.durationMs} ms")
            InfoRow("Peak Temperature", "${latest?.peakTemp}°C")
          }
        }

        // 3. Before / After Comparison
        if (previous != null) {
          item {
            SectionCard(title = "Before vs. After Comparison", icon = Icons.Filled.CompareArrows) {
              val diff = (latest?.totalScore ?: 0) - (previous?.totalScore ?: 0)
              val diffColor = if (diff >= 0) StatusGreen else StatusRed

              InfoRow("Previous Total Score", "${previous?.totalScore} pts")
              InfoRow("Current Total Score", "${latest?.totalScore} pts", valueColor = MaterialTheme.colorScheme.primary)
              InfoRow(
                "Performance Delta",
                if (diff >= 0) "+$diff pts (+${String.format("%.1f", (diff * 100.0) / (previous?.totalScore ?: 1))}%)" else "$diff pts",
                valueColor = diffColor
              )
              InfoRow("Single-Core Delta", "${(latest?.singleCoreScore ?: 0) - (previous?.singleCoreScore ?: 0)} pts")
              InfoRow("Multi-Core Delta", "${(latest?.multiCoreScore ?: 0) - (previous?.multiCoreScore ?: 0)} pts")
            }
          }
        }
      }
    }
  }
}
