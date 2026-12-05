package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tools.ReportBuilder
import com.example.ui.components.InfoRow
import com.example.ui.components.OnResume
import com.example.ui.components.SectionCard
import com.example.ui.components.ToolScaffold
import com.example.ui.theme.StatusRed
import com.example.ui.tr
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel
import com.example.viewmodel.ToolsViewModel

@Composable
fun SettingsScreen(
  viewModel: HyperCoreViewModel,
  tools: ToolsViewModel,
  onOpenThemePicker: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val theme by viewModel.currentTheme.collectAsStateWithLifecycle()
  val bangla by viewModel.bangla.collectAsStateWithLifecycle()
  val alertsOn by tools.alertsEnabled.collectAsStateWithLifecycle()
  val alertTemp by tools.alertTemp.collectAsStateWithLifecycle()
  val alertBattery by tools.alertBattery.collectAsStateWithLifecycle()
  val crashLog by tools.crashLog.collectAsStateWithLifecycle()

  val build by viewModel.buildInfo.collectAsStateWithLifecycle()
  val cpu by viewModel.cpuInfo.collectAsStateWithLifecycle()
  val gpu by viewModel.gpuInfo.collectAsStateWithLifecycle()
  val ram by viewModel.ramInfo.collectAsStateWithLifecycle()
  val storage by viewModel.storageInfo.collectAsStateWithLifecycle()
  val display by viewModel.displayInfo.collectAsStateWithLifecycle()
  val battery by viewModel.batteryInfo.collectAsStateWithLifecycle()
  val audit by viewModel.securityAudit.collectAsStateWithLifecycle()
  val bench by viewModel.latestBenchmark.collectAsStateWithLifecycle()

  OnResume { tools.refreshCrashLog() }

  val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    tools.setAlertsEnabled(true)
    if (!granted) {
      Toast.makeText(context, "Notifications are blocked — alerts will not be shown.", Toast.LENGTH_LONG).show()
    }
  }

  fun report(): String = ReportBuilder.buildText(build, cpu, gpu, ram, storage, display, battery, audit, bench)

  ToolScaffold(
    title = tr("Settings", "সেটিংস"),
    subtitle = tr("Theme, language, alerts, reports", "থিম, ভাষা, অ্যালার্ট, রিপোর্ট"),
    onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
    modifier = modifier
  ) {
    item(key = "appearance") {
      SectionCard(title = tr("Appearance", "চেহারা"), icon = Icons.Filled.Palette) {
        InfoRow(tr("Theme", "থিম"), theme.displayName)
        Spacer(Modifier.height(6.dp))
        Button(onClick = onOpenThemePicker) { Text(tr("Change theme (Light, AMOLED, ...)", "থিম বদলান (Light, AMOLED, ...)")) }
        Spacer(Modifier.height(14.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(Modifier.weight(1f)) {
            Text(tr("Bangla (বাংলা)", "বাংলা"), fontSize = 14.sp)
            Text(
              tr("Applies to menus and new tools", "মেনু ও নতুন টুলগুলোতে প্রযোজ্য"),
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Switch(checked = bangla, onCheckedChange = { viewModel.setBangla(it) })
        }
      }
    }

    item(key = "alerts") {
      SectionCard(title = tr("Alerts", "অ্যালার্ট"), icon = Icons.Filled.Notifications) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            tr("Notify when hot or battery low", "গরম বা ব্যাটারি কম হলে জানান"),
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
          )
          Switch(checked = alertsOn, onCheckedChange = { on ->
            if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
              ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
              notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
              tools.setAlertsEnabled(on)
            }
          })
        }
        Spacer(Modifier.height(10.dp))
        InfoRow(tr("Temperature limit", "তাপমাত্রা সীমা"), "$alertTemp°C")
        Slider(
          value = alertTemp.toFloat(),
          onValueChange = { tools.setAlertTemp(it.toInt()) },
          valueRange = 35f..50f,
          steps = 14,
          enabled = alertsOn
        )
        InfoRow(tr("Low battery level", "কম ব্যাটারি লেভেল"), "$alertBattery%")
        Slider(
          value = alertBattery.toFloat(),
          onValueChange = { tools.setAlertBattery(it.toInt()) },
          valueRange = 5f..30f,
          steps = 24,
          enabled = alertsOn
        )
        Text(
          tr(
            "Android checks about every 15 minutes in the background, so alerts can be slightly late. Battery-saver modes may delay them more.",
            "Android ব্যাকগ্রাউন্ডে প্রায় প্রতি ১৫ মিনিটে চেক করে, তাই অ্যালার্ট একটু দেরিতে আসতে পারে। ব্যাটারি সেভার মোডে আরও দেরি হতে পারে।"
          ),
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    item(key = "report") {
      SectionCard(title = tr("Share report", "রিপোর্ট শেয়ার"), icon = Icons.Filled.Share) {
        Text(
          tr(
            "Device info, security score and the latest benchmark in one report.",
            "ডিভাইস তথ্য, সিকিউরিটি স্কোর ও সর্বশেষ বেঞ্চমার্ক এক রিপোর্টে।"
          ),
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(onClick = {
            try {
              ReportBuilder.shareText(context, report())
            } catch (e: Exception) {
              Toast.makeText(context, e.message ?: "Share failed", Toast.LENGTH_SHORT).show()
            }
          }) { Text(tr("Text", "টেক্সট")) }
          Button(onClick = {
            try {
              val file = ReportBuilder.createPdf(context, report())
              ReportBuilder.sharePdf(context, file)
            } catch (e: Exception) {
              Toast.makeText(context, e.message ?: "PDF failed", Toast.LENGTH_SHORT).show()
            }
          }) { Text("PDF") }
        }
      }
    }

    item(key = "crash") {
      SectionCard(title = tr("Crash log", "ক্র্যাশ লগ"), icon = Icons.Filled.Info) {
        if (crashLog.isBlank()) {
          Text(tr("No crashes recorded. 🎉", "কোনো ক্র্যাশ রেকর্ড হয়নি। 🎉"), fontSize = 13.sp)
        } else {
          Text(
            crashLog.takeLast(1500),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { ReportBuilder.shareText(context, crashLog) }) { Text(tr("Share log", "লগ শেয়ার")) }
            OutlinedButton(onClick = { tools.clearCrashLog() }) {
              Text(tr("Clear", "মুছুন"), color = StatusRed)
            }
          }
        }
      }
    }

    item(key = "widget") {
      Text(
        tr(
          "Tip: long-press your home screen → Widgets → HyperCore to add the live stats widget.",
          "টিপ: হোম স্ক্রিনে লং-প্রেস → Widgets → HyperCore থেকে লাইভ স্ট্যাটস উইজেট যোগ করুন।"
        ),
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}
