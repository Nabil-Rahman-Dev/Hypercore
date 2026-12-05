package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tools.AppManager
import com.example.ui.components.InfoRow
import com.example.ui.components.OnResume
import com.example.ui.components.SectionCard
import com.example.ui.components.ToolScaffold
import com.example.ui.tr
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel
import com.example.viewmodel.ToolsViewModel
import java.util.Locale

private fun fmtDuration(ms: Long): String {
  val totalMin = ms / 60_000
  val h = totalMin / 60
  val m = totalMin % 60
  return if (h > 0) "${h}h ${m}m" else "${m}m"
}

@Composable
fun BatteryHealthScreen(
  viewModel: HyperCoreViewModel,
  tools: ToolsViewModel,
  modifier: Modifier = Modifier
) {
  val st by tools.battery.collectAsStateWithLifecycle()
  val liveBattery by viewModel.batteryInfo.collectAsStateWithLifecycle()
  val history by viewModel.history.collectAsStateWithLifecycle()
  val context = LocalContext.current

  OnResume { tools.refreshBattery() }
  LaunchedEffect(Unit) { tools.refreshBattery() }

  // Discharge rate from the live samples collected while the app is open.
  val discharge = remember(history) {
    val d = history.filter { !it.charging }
    if (d.size < 10) null else {
      val first = d.first()
      val last = d.last()
      val hours = (last.timeMs - first.timeMs) / 3_600_000.0
      val drop = first.batteryPercent - last.batteryPercent
      if (hours > 0.03 && drop > 0) drop / hours else null
    }
  }

  val na = tr("Not available on this phone", "এই ফোনে পাওয়া যায় না")

  ToolScaffold(
    title = tr("Battery Health", "ব্যাটারি হেলথ"),
    subtitle = tr("Real values from your battery", "আপনার ব্যাটারির আসল তথ্য"),
    onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
    modifier = modifier
  ) {
    item(key = "health") {
      val info = st.info
      SectionCard(
        title = tr("Health", "স্বাস্থ্য"),
        icon = Icons.Filled.BatteryChargingFull,
        trailingText = "${liveBattery.level}%"
      ) {
        InfoRow(tr("Condition", "অবস্থা"), liveBattery.health)
        InfoRow(
          tr("State of health", "ব্যাটারি হেলথ"),
          info?.stateOfHealthPercent?.let { "$it%" } ?: na
        )
        InfoRow(
          tr("Charge cycles", "চার্জ সাইকেল"),
          info?.cycleCount?.toString() ?: na
        )
        InfoRow(
          tr("Estimated full capacity", "আনুমানিক পূর্ণ ক্ষমতা"),
          info?.estimatedCapacityMah?.let { String.format(Locale.US, "%.0f mAh", it) } ?: na
        )
        InfoRow(
          tr("Current flow", "বর্তমান কারেন্ট"),
          info?.currentMa?.let {
            String.format(Locale.US, "%.0f mA ", it) + if (info?.isCharging == true) tr("(charging)", "(চার্জ হচ্ছে)") else tr("(using)", "(ব্যবহার হচ্ছে)")
          } ?: na
        )
        InfoRow(tr("Voltage", "ভোল্টেজ"), "${liveBattery.voltageMv} mV")
        InfoRow(tr("Temperature", "তাপমাত্রা"), "${liveBattery.temperatureC}°C")
        InfoRow(tr("Technology", "প্রযুক্তি"), liveBattery.technology)
        Spacer(Modifier.height(6.dp))
        Text(
          tr(
            "Capacity is estimated from the charge counter and may differ from the real value. Cycle count and health % need Android 14+ and a supporting phone.",
            "ক্ষমতা চার্জ কাউন্টার থেকে অনুমান করা, আসলের থেকে আলাদা হতে পারে। সাইকেল ও হেলথ % এর জন্য Android 14+ ও সমর্থিত ফোন লাগবে।"
          ),
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    item(key = "rate") {
      SectionCard(title = tr("Drain rate", "ব্যাটারি খরচের হার"), icon = Icons.Filled.BatteryChargingFull) {
        if (discharge != null) {
          InfoRow(tr("Draining at", "খরচ হচ্ছে"), String.format(Locale.US, "%.1f %%/h", discharge))
          InfoRow(
            tr("Time left (estimate)", "বাকি সময় (আনুমানিক)"),
            String.format(Locale.US, "%.1f h", liveBattery.level / discharge)
          )
        } else {
          Text(
            tr(
              "Keep the app open on battery for a few minutes to measure the drain rate.",
              "খরচের হার মাপতে কয়েক মিনিট ব্যাটারিতে অ্যাপ খোলা রাখুন।"
            ),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    item(key = "apps") {
      SectionCard(title = tr("Most used apps (last 24h)", "সবচেয়ে বেশি ব্যবহৃত অ্যাপ (২৪ ঘণ্টা)"), icon = Icons.Filled.BatteryChargingFull) {
        if (!st.usageAccess) {
          Text(
            tr("Usage Access is needed to list apps.", "অ্যাপ তালিকা দেখাতে Usage Access লাগবে।"),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(Modifier.height(8.dp))
          Button(onClick = { context.startActivity(AppManager.usageAccessIntent()) }) {
            Text(tr("Open Usage Access settings", "Usage Access সেটিংস খুলুন"))
          }
        } else if (st.screenTime.isEmpty()) {
          Text(tr("No data yet.", "এখনো তথ্য নেই।"), fontSize = 13.sp)
        } else {
          st.screenTime.forEach { InfoRow(it.label, fmtDuration(it.foregroundMs)) }
          Spacer(Modifier.height(6.dp))
          Text(
            tr(
              "Screen time shown. Android does not give apps exact per-app battery use.",
              "এটি স্ক্রিন টাইম। Android অ্যাপভিত্তিক সঠিক ব্যাটারি ব্যবহার জানতে দেয় না।"
            ),
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}
