package com.example

import android.os.Bundle
import android.os.PowerManager
import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BoostDialog
import com.example.ui.components.SuperPanelWarningDialog
import com.example.ui.components.ThemePickerDialog
import com.example.ui.LocalBangla
import com.example.ui.tr
import com.example.ui.screens.StorageCleanerScreen
import com.example.ui.screens.AppManagerScreen
import com.example.ui.screens.BatteryHealthScreen
import com.example.ui.screens.SpeedTestScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.SettingsScreen
import com.example.viewmodel.ToolsViewModel
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.screens.AboutDeveloperScreen
import com.example.ui.screens.BenchmarkScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.PhoneInfoScreen
import com.example.ui.screens.ReportsHistoryScreen
import com.example.ui.screens.SecurityCenterScreen
import com.example.ui.screens.SuperPanelScreen
import com.example.ui.theme.HyperCoreTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.BoostState
import com.example.viewmodel.HyperCoreViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: HyperCoreViewModel by viewModels()
  private val toolsViewModel: ToolsViewModel by viewModels()

  override fun onStart() {
    super.onStart()
    viewModel.startLiveMonitoring()
  }

  override fun onStop() {
    viewModel.stopLiveMonitoring()
    super.onStop()
  }

  private fun applyMaxRefreshRate(enabled: Boolean) {
    try {
      @Suppress("DEPRECATION")
      val display = windowManager.defaultDisplay
      val attrs = window.attributes
      if (enabled) {
        val cur = display.mode
        val best = display.supportedModes
          .filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
          .maxByOrNull { it.refreshRate }
        attrs.preferredDisplayModeId = best?.modeId ?: 0
      } else {
        attrs.preferredDisplayModeId = 0
      }
      window.attributes = attrs
    } catch (_: Exception) {
    }
  }

  private fun applySustainedPerformance(enabled: Boolean) {
    try {
      val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
      if (pm.isSustainedPerformanceModeSupported) {
        window.setSustainedPerformanceMode(enabled)
      }
    } catch (_: Exception) {
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
      val keepAwake by viewModel.keepScreenAwake.collectAsStateWithLifecycle()
      val cpuBoost by viewModel.highForceCpuBoost.collectAsStateWithLifecycle()
      val gpuBoost by viewModel.highForceGpuTurbo.collectAsStateWithLifecycle()
      val bangla by viewModel.bangla.collectAsStateWithLifecycle()

      LaunchedEffect(cpuBoost) { applySustainedPerformance(cpuBoost) }
      LaunchedEffect(gpuBoost) { applyMaxRefreshRate(gpuBoost) }

      // Handle window keep-screen-awake flag
      LaunchedEffect(keepAwake) {
        if (keepAwake) {
          window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
          window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
      }

      CompositionLocalProvider(LocalBangla provides bangla) {
        HyperCoreTheme(themeMode = currentTheme) {
          HyperCoreApp(viewModel = viewModel, tools = toolsViewModel)
        }
      }
    }
  }
}

@Composable
fun HyperCoreApp(viewModel: HyperCoreViewModel, tools: ToolsViewModel) {
  val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
  val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
  val boostState by viewModel.boostState.collectAsStateWithLifecycle()
  val boostProgress by viewModel.boostProgress.collectAsStateWithLifecycle()
  val boostStepText by viewModel.boostStepText.collectAsStateWithLifecycle()
  val lastBoostResult by viewModel.lastBoostResult.collectAsStateWithLifecycle()

  val warningStage by viewModel.superPanelWarningStage.collectAsStateWithLifecycle()
  val countdownSeconds by viewModel.countdownSeconds.collectAsStateWithLifecycle()

  var showThemePicker by remember { mutableStateOf(false) }

  // Handle system back navigation to Dashboard
  BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
    viewModel.navigateTo(AppScreen.DASHBOARD)
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      NavigationBar(
        modifier = Modifier
          .testTag("app_navigation_bar")
          .drawWithContent {
            drawContent()
            drawLine(
              color = Color.White.copy(alpha = 0.05f),
              start = Offset(0f, 0f),
              end = Offset(size.width, 0f),
              strokeWidth = 1.dp.toPx()
            )
          },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
      ) {
        val navItems = listOf(
          Triple(AppScreen.DASHBOARD, "Dash", Icons.Filled.Dashboard),
          Triple(AppScreen.PHONE_INFO, "Info", Icons.Filled.PhoneAndroid),
          Triple(AppScreen.SECURITY_CENTER, "Security", Icons.Filled.Security),
          Triple(AppScreen.PERFORMANCE, "Perf", Icons.Filled.Speed),
          Triple(AppScreen.SUPER_PANEL, "Super", Icons.Filled.Tune),
          Triple(AppScreen.REPORTS_HISTORY, "Reports", Icons.Filled.Assessment)
        )

        navItems.forEach { (screen, label, icon) ->
          val isSelected = currentScreen == screen ||
            (screen == AppScreen.PERFORMANCE && currentScreen == AppScreen.BENCHMARK) ||
            (screen == AppScreen.DASHBOARD && currentScreen in listOf(
              AppScreen.ABOUT_DEVELOPER, AppScreen.STORAGE_CLEANER, AppScreen.APP_MANAGER,
              AppScreen.BATTERY_HEALTH, AppScreen.SPEED_TEST, AppScreen.INSIGHTS, AppScreen.SETTINGS
            ))
          NavigationBarItem(
            selected = isSelected,
            onClick = {
              if (screen == AppScreen.SUPER_PANEL) {
                viewModel.startSuperPanelAccess()
              } else {
                viewModel.navigateTo(screen)
              }
            },
            icon = {
              Icon(
                imageVector = icon,
                contentDescription = label
              )
            },
            label = {
              val shown = when (label) {
                "Dash" -> tr("Dash", "ড্যাশ")
                "Info" -> tr("Info", "তথ্য")
                "Security" -> tr("Security", "নিরাপত্তা")
                "Perf" -> tr("Perf", "পারফ")
                "Super" -> tr("Super", "সুপার")
                "Reports" -> tr("Reports", "রিপোর্ট")
                else -> label
              }
              Text(
                text = shown,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Clip
              )
            },
            modifier = Modifier.testTag("nav_${label.lowercase()}"),
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (currentScreen) {
        AppScreen.DASHBOARD -> DashboardScreen(
          viewModel = viewModel,
          onOpenThemePicker = { showThemePicker = true }
        )
        AppScreen.PHONE_INFO -> PhoneInfoScreen(
          viewModel = viewModel
        )
        AppScreen.SECURITY_CENTER -> SecurityCenterScreen(
          viewModel = viewModel
        )
        AppScreen.PERFORMANCE -> PerformanceScreen(
          viewModel = viewModel
        )
        AppScreen.SUPER_PANEL -> SuperPanelScreen(
          viewModel = viewModel
        )
        AppScreen.BENCHMARK -> BenchmarkScreen(
          viewModel = viewModel
        )
        AppScreen.REPORTS_HISTORY -> ReportsHistoryScreen(
          viewModel = viewModel
        )
        AppScreen.ABOUT_DEVELOPER -> AboutDeveloperScreen(
          viewModel = viewModel,
          onOpenThemePicker = { showThemePicker = true }
        )
        AppScreen.STORAGE_CLEANER -> StorageCleanerScreen(viewModel = viewModel, tools = tools)
        AppScreen.APP_MANAGER -> AppManagerScreen(viewModel = viewModel, tools = tools)
        AppScreen.BATTERY_HEALTH -> BatteryHealthScreen(viewModel = viewModel, tools = tools)
        AppScreen.SPEED_TEST -> SpeedTestScreen(viewModel = viewModel, tools = tools)
        AppScreen.INSIGHTS -> InsightsScreen(viewModel = viewModel)
        AppScreen.SETTINGS -> SettingsScreen(
          viewModel = viewModel,
          tools = tools,
          onOpenThemePicker = { showThemePicker = true }
        )
      }
    }
  }

  // One-Tap Boost Dialog
  if (boostState != BoostState.IDLE) {
    BoostDialog(
      boostState = boostState,
      boostProgress = boostProgress,
      boostStepText = boostStepText,
      lastResult = lastBoostResult,
      onDismiss = { viewModel.dismissBoost() },
      onExecute = { viewModel.executeBoostNow() },
      onRestore = { viewModel.restoreBoostDefaults() }
    )
  }

  // Super Panel 3-Stage Warning Dialog
  SuperPanelWarningDialog(
    stage = warningStage,
    countdownSeconds = countdownSeconds,
    onConfirmW1 = { viewModel.confirmWarning1() },
    onConfirmW2 = { viewModel.confirmWarning2() },
    onConfirmFinal = { viewModel.confirmFinalWarning() },
    onCancel = { viewModel.cancelSuperPanelAccess() }
  )

  // Theme Picker Modal
  if (showThemePicker) {
    ThemePickerDialog(
      currentTheme = currentTheme,
      onThemeSelected = { mode ->
        viewModel.changeTheme(mode)
        showThemePicker = false
      },
      onDismiss = { showThemePicker = false }
    )
  }
}
