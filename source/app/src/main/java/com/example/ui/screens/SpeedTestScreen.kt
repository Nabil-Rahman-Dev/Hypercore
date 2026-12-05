package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionCard
import com.example.ui.components.ToolScaffold
import com.example.ui.theme.StatusRed
import com.example.ui.tr
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel
import com.example.viewmodel.ToolsViewModel
import java.util.Locale

@Composable
fun SpeedTestScreen(
  viewModel: HyperCoreViewModel,
  tools: ToolsViewModel,
  modifier: Modifier = Modifier
) {
  val st by tools.speed.collectAsStateWithLifecycle()
  val network by viewModel.networkInfo.collectAsStateWithLifecycle()

  val phaseText = when (st.phase) {
    "ping" -> tr("Measuring latency...", "লেটেন্সি মাপা হচ্ছে...")
    "download" -> tr("Testing download...", "ডাউনলোড টেস্ট...")
    "upload" -> tr("Testing upload...", "আপলোড টেস্ট...")
    else -> ""
  }

  ToolScaffold(
    title = tr("Speed Test", "স্পিড টেস্ট"),
    subtitle = tr("Real download & upload measurement", "আসল ডাউনলোড ও আপলোড মাপ"),
    onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
    modifier = modifier
  ) {
    item(key = "run") {
      SectionCard(title = tr("Internet speed", "ইন্টারনেট স্পিড"), icon = Icons.Filled.Speed, trailingText = network.typeName) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          if (st.running) {
            Text(
              String.format(Locale.US, "%.1f", st.liveMbps),
              fontSize = 44.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary
            )
            Text("Mbps", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(phaseText, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { tools.cancelSpeedTest() }) { Text(tr("Stop", "থামান")) }
          } else {
            Button(
              onClick = { tools.runSpeedTest() },
              enabled = network.isConnected,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(if (st.result == null) tr("Start test", "টেস্ট শুরু") else tr("Test again", "আবার টেস্ট"))
            }
            if (!network.isConnected) {
              Spacer(Modifier.height(8.dp))
              Text(tr("No internet connection.", "ইন্টারনেট সংযোগ নেই।"), fontSize = 13.sp, color = StatusRed)
            }
          }
        }
      }
    }

    val err = st.error
    if (err != null) {
      item(key = "err") {
        Text(
          tr(
            "Test failed: $err. Check your connection and try again.",
            "টেস্ট ব্যর্থ: $err। সংযোগ দেখে আবার চেষ্টা করুন।"
          ),
          fontSize = 13.sp,
          color = StatusRed
        )
      }
    }

    st.result?.let { r ->
      item(key = "result") {
        SectionCard(title = tr("Result", "ফলাফল"), icon = Icons.Filled.Speed) {
          InfoRow(tr("Ping (latency)", "পিং (লেটেন্সি)"), "${r.pingMs} ms")
          InfoRow(tr("Download", "ডাউনলোড"), String.format(Locale.US, "%.1f Mbps", r.downloadMbps))
          InfoRow(tr("Upload", "আপলোড"), String.format(Locale.US, "%.1f Mbps", r.uploadMbps))
          Spacer(Modifier.height(6.dp))
          Text(
            tr(
              "Measured against Cloudflare's speed servers. Results vary with signal and server load.",
              "Cloudflare-এর স্পিড সার্ভারে মাপা। সিগন্যাল ও সার্ভার লোডে ফল বদলাতে পারে।"
            ),
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}
