package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Settings
import com.example.ui.tr
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.PerformanceProfile
import com.example.ui.components.CircularMetricGauge
import com.example.ui.components.DeveloperBrandingBar
import com.example.ui.theme.DeveloperGold
import com.example.ui.theme.SophisticatedHighlight
import com.example.ui.theme.SophisticatedHighlightOn
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@Composable
fun DashboardScreen(
  viewModel: HyperCoreViewModel,
  onOpenThemePicker: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cpu by viewModel.cpuInfo.collectAsStateWithLifecycle()
  val ram by viewModel.ramInfo.collectAsStateWithLifecycle()
  val storage by viewModel.storageInfo.collectAsStateWithLifecycle()
  val battery by viewModel.batteryInfo.collectAsStateWithLifecycle()
  val thermal by viewModel.thermalInfo.collectAsStateWithLifecycle()
  val profile by viewModel.performanceProfile.collectAsStateWithLifecycle()
  val audit by viewModel.securityAudit.collectAsStateWithLifecycle()
  val superPanelUnlocked by viewModel.superPanelUnlocked.collectAsStateWithLifecycle()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .testTag("dashboard_screen"),
    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {

    // 1. Prominent Developer Branding
    item {
      DeveloperBrandingBar(
        onAboutClick = { viewModel.navigateTo(AppScreen.ABOUT_DEVELOPER) },
        onThemeClick = onOpenThemePicker
      )
    }

    // 2. Product Philosophy & Sophisticated Dark Hero Card
    item {
      val overallOptimization = ((100 - cpu.loadPercent.coerceIn(0, 100)) + (100 - ram.usagePercent.coerceIn(0, 100)) + (100 - storage.usagePercent.coerceIn(0, 100))) / 3
      val animatedHeroProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = overallOptimization / 100f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 900),
        label = "hero_opt_anim"
      )

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hero_philosophy_card"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // Top metadata bar
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
              shape = RoundedCornerShape(8.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
              Text(
                text = "Android ${android.os.Build.VERSION.RELEASE}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }

            Surface(
              color = if (thermal.isThrottled) StatusRed.copy(alpha = 0.15f) else StatusGreen.copy(alpha = 0.15f),
              shape = RoundedCornerShape(12.dp)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (thermal.isThrottled) StatusRed else StatusGreen)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "${thermal.temperatureC}°C • ${if (thermal.isThrottled) "Throttled" else "Nominal"}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (thermal.isThrottled) StatusRed else StatusGreen
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          // Central Circular Status Ring
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(136.dp)
          ) {
            CircularProgressIndicator(
              progress = { 1f },
              modifier = Modifier.size(136.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              strokeWidth = 9.dp
            )
            CircularProgressIndicator(
              progress = { animatedHeroProgress },
              modifier = Modifier.size(136.dp),
              color = MaterialTheme.colorScheme.primary,
              strokeWidth = 9.dp
            )
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Row(verticalAlignment = Alignment.Bottom) {
                Text(
                  text = "$overallOptimization",
                  fontSize = 36.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = (-1).sp,
                  color = Color.White
                )
                Text(
                  text = "%",
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Normal,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(bottom = 3.dp)
                )
              }
              Text(
                text = "OPTIMIZED",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          // 3-Column Metrics Bar (Temp, Clock, Free RAM)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                RoundedCornerShape(16.dp)
              )
              .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "${thermal.temperatureC}°C",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "TEMP",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Box(
              modifier = Modifier
                .width(1.dp)
                .height(26.dp)
                .background(Color.White.copy(alpha = 0.08f))
            )

            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              val clockText = if (cpu.maxFreqKhz > 0) String.format("%.1f GHz", cpu.maxFreqKhz / 1_000_000f) else "${cpu.coreCount} Cores"
              Text(
                text = clockText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "CLOCK",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Box(
              modifier = Modifier
                .width(1.dp)
                .height(26.dp)
                .background(Color.White.copy(alpha = 0.08f))
            )

            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              val freeRamGb = (ram.totalBytes - ram.usedBytes).coerceAtLeast(0) / (1024 * 1024 * 1024f)
              Text(
                text = String.format("%.1f GB", freeRamGb),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "FREE",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Hardware Telemetry & Optimization Engine",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
          )
        }
      }
    }

    // 3. Live Hardware Telemetry Gauges (2x2 Grid for spacious readability)
    item {
      Column {
        Text(
          text = "Real-Time Device Telemetry",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          CircularMetricGauge(
            percentage = cpu.loadPercent,
            title = "CPU Load",
            valueText = "${cpu.coreCount} Cores",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
          )

          val ramMbUsed = ram.usedBytes / (1024 * 1024)
          val ramMbTotal = ram.totalBytes / (1024 * 1024)
          CircularMetricGauge(
            percentage = ram.usagePercent,
            title = "RAM Usage",
            valueText = "${ramMbUsed / 1024}G / ${ramMbTotal / 1024}G",
            color = if (ram.usagePercent > 85) StatusRed else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          CircularMetricGauge(
            percentage = storage.usagePercent,
            title = "Storage",
            valueText = "${storage.usagePercent}% Used",
            color = if (storage.usagePercent > 90) StatusYellow else MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
          )

          CircularMetricGauge(
            percentage = battery.level,
            title = "Battery",
            valueText = if (battery.isCharging) "Charging" else "${battery.temperatureC}°C",
            color = if (battery.level < 20) StatusRed else StatusGreen,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    // 4. One-Tap Boost Action Card (Sophisticated Highlight styling)
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("one_tap_boost_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
          containerColor = SophisticatedHighlight
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = SophisticatedHighlightOn,
                modifier = Modifier.size(24.dp)
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
              Text(
                text = "One-Tap Safe Boost",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SophisticatedHighlightOn
              )
              Text(
                text = "Inspects capabilities & frees memory caches safely.",
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = SophisticatedHighlightOn.copy(alpha = 0.75f)
              )
            }
          }

          Spacer(modifier = Modifier.width(10.dp))

          Button(
            onClick = { viewModel.openBoostPreview() },
            colors = ButtonDefaults.buttonColors(
              containerColor = SophisticatedHighlightOn,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.testTag("boost_now_button")
          ) {
            Text(
              text = "Boost Now",
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }
        }
      }
    }

    // 5. Active Performance Profile Quick Switch
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Performance Profile",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
              shape = RoundedCornerShape(8.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
              Text(
                text = profile.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PerformanceProfile.values().forEach { itemProfile ->
              val isSelected = itemProfile == profile
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { viewModel.setPerformanceProfile(itemProfile) }
                  .testTag("profile_${itemProfile.name.lowercase()}"),
                color = if (isSelected)
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                else
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                border = if (isSelected)
                  androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                else
                  androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.03f))
              ) {
                Text(
                  text = when (itemProfile) {
                    PerformanceProfile.ECO -> "Eco"
                    PerformanceProfile.BALANCED -> "Balanced"
                    PerformanceProfile.GAME_PERFORMANCE -> "Game Mode"
                  },
                  fontSize = 12.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  textAlign = TextAlign.Center,
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(vertical = 10.dp)
                )
              }
            }
          }
        }
      }
    }

    // 6. Smart Alerts Banner (Sophisticated Dark horizontal gradient)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.horizontalGradient(
                colors = listOf(
                  MaterialTheme.colorScheme.surface,
                  MaterialTheme.colorScheme.surfaceVariant
                )
              )
            )
            .padding(16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(
                    if (thermal.temperatureC > 40f || (audit?.score ?: 100) < 70)
                      StatusYellow.copy(alpha = 0.15f)
                    else
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                  ),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Filled.NotificationsActive,
                  contentDescription = null,
                  tint = if (thermal.temperatureC > 40f || (audit?.score ?: 100) < 70) StatusYellow else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column {
                val score = audit?.score ?: 100
                Text(
                  text = if (score >= 80) "System Status: Nominal" else "Performance Advisory",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = if (thermal.temperatureC > 40f) "Elevated temperature (${thermal.temperatureC}°C) detected." else "Background processes optimal. Memory stable.",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            TextButton(
              onClick = { viewModel.navigateTo(AppScreen.PERFORMANCE) }
            ) {
              Text(
                text = "VIEW",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }
    }

    // 7. Quick Navigation Grid
    item {
      Column {
        Text(
          text = "Suite Modules",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModuleCard(
            title = "Phone Info",
            subtitle = "Snapdragon / Tensor",
            icon = Icons.Filled.PhoneAndroid,
            iconBgColor = Color(0xFF3B82F6).copy(alpha = 0.15f),
            iconTint = Color(0xFF60A5FA),
            onClick = { viewModel.navigateTo(AppScreen.PHONE_INFO) },
            modifier = Modifier.weight(1f)
          )

          ModuleCard(
            title = "Security Center",
            subtitle = "${audit?.score ?: 100}/100 Safe",
            icon = Icons.Filled.Security,
            iconBgColor = Color(0xFF10B981).copy(alpha = 0.15f),
            iconTint = Color(0xFF34D399),
            onClick = { viewModel.navigateTo(AppScreen.SECURITY_CENTER) },
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModuleCard(
            title = "Performance",
            subtitle = "Live Monitoring",
            icon = Icons.Filled.Speed,
            iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = { viewModel.navigateTo(AppScreen.PERFORMANCE) },
            modifier = Modifier.weight(1f)
          )

          ModuleCard(
            title = "Super Panel",
            subtitle = if (superPanelUnlocked) "Unlocked" else "Advanced Control",
            icon = if (superPanelUnlocked) Icons.Filled.Tune else Icons.Filled.Lock,
            iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = { viewModel.startSuperPanelAccess() },
            isSpecial = true,
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModuleCard(
            title = "Benchmark",
            subtitle = "CPU & Memory Test",
            icon = Icons.Filled.Assessment,
            iconBgColor = Color(0xFFA855F7).copy(alpha = 0.15f),
            iconTint = Color(0xFFC084FC),
            onClick = { viewModel.navigateTo(AppScreen.BENCHMARK) },
            modifier = Modifier.weight(1f)
          )

          ModuleCard(
            title = "About Developer",
            subtitle = "Nabil Rahman",
            icon = Icons.Filled.Info,
            iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = { viewModel.navigateTo(AppScreen.ABOUT_DEVELOPER) },
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModuleCard(
            title = tr("Storage Cleaner", "স্টোরেজ ক্লিনার"),
            subtitle = tr("Big files & duplicates", "বড় ফাইল ও ডুপ্লিকেট"),
            icon = Icons.Filled.CleaningServices,
            iconBgColor = Color(0xFFF59E0B).copy(alpha = 0.15f),
            iconTint = Color(0xFFFBBF24),
            onClick = { viewModel.navigateTo(AppScreen.STORAGE_CLEANER) },
            modifier = Modifier.weight(1f)
          )
          ModuleCard(
            title = tr("App Manager", "অ্যাপ ম্যানেজার"),
            subtitle = tr("Size, usage, uninstall", "সাইজ, ব্যবহার, আনইনস্টল"),
            icon = Icons.Filled.Apps,
            iconBgColor = Color(0xFF3B82F6).copy(alpha = 0.15f),
            iconTint = Color(0xFF60A5FA),
            onClick = { viewModel.navigateTo(AppScreen.APP_MANAGER) },
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModuleCard(
            title = tr("Battery Health", "ব্যাটারি হেলথ"),
            subtitle = tr("Cycles & drain rate", "সাইকেল ও খরচের হার"),
            icon = Icons.Filled.BatteryChargingFull,
            iconBgColor = Color(0xFF10B981).copy(alpha = 0.15f),
            iconTint = Color(0xFF34D399),
            onClick = { viewModel.navigateTo(AppScreen.BATTERY_HEALTH) },
            modifier = Modifier.weight(1f)
          )
          ModuleCard(
            title = tr("Speed Test", "স্পিড টেস্ট"),
            subtitle = tr("Download & upload", "ডাউনলোড ও আপলোড"),
            icon = Icons.Filled.NetworkCheck,
            iconBgColor = Color(0xFFA855F7).copy(alpha = 0.15f),
            iconTint = Color(0xFFC084FC),
            onClick = { viewModel.navigateTo(AppScreen.SPEED_TEST) },
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModuleCard(
            title = tr("Live Charts", "লাইভ চার্ট"),
            subtitle = tr("CPU, RAM, temp graphs", "CPU, RAM, তাপমাত্রা গ্রাফ"),
            icon = Icons.Filled.ShowChart,
            iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = { viewModel.navigateTo(AppScreen.INSIGHTS) },
            modifier = Modifier.weight(1f)
          )
          ModuleCard(
            title = tr("Settings", "সেটিংস"),
            subtitle = tr("Theme, alerts, reports", "থিম, অ্যালার্ট, রিপোর্ট"),
            icon = Icons.Filled.Settings,
            iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}

@Composable
fun ModuleCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isSpecial: Boolean = false,
  iconBgColor: Color? = null,
  iconTint: Color? = null
) {
  Card(
    modifier = modifier
      .height(76.dp)
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag("module_card_${title.lowercase().replace(" ", "_")}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isSpecial)
        MaterialTheme.colorScheme.surfaceVariant
      else
        MaterialTheme.colorScheme.surface
    ),
    border = if (isSpecial)
      androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    else
      androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(
            iconBgColor ?: if (isSpecial) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = iconTint ?: MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.Center
      ) {
        Text(
          text = title,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          fontSize = 11.sp,
          color = if (isSpecial) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
      }
    }
  }
}
