package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val displayName: String, val description: String) {
  DARK("Sophisticated Dark", "Deep obsidian slate with refined icy blue accents"),
  LIGHT("Light", "Clean high-contrast silver & sapphire"),
  CYBER("Cyber", "Matrix onyx with neon cyan & lime"),
  GLASS("Glass", "Frosted slate with translucent icy tones"),
  PERFORMANCE("Performance", "Aggressive carbon & blazing hyper-red"),
  AMOLED("AMOLED Black", "Pure black for OLED screens, saves battery")
}

private val DarkThemeColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF041E49),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF041E49),
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF003549),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
  )

private val LightThemeColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    secondary = LightSecondary,
    onSecondary = Color.White,
    tertiary = LightTertiary,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
  )

private val CyberThemeColorScheme =
  darkColorScheme(
    primary = CyberPrimary,
    onPrimary = Color.Black,
    secondary = CyberSecondary,
    onSecondary = Color.Black,
    tertiary = CyberTertiary,
    background = CyberBackground,
    onBackground = CyberOnBackground,
    surface = CyberSurface,
    onSurface = CyberOnSurface,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = CyberOnSurfaceVariant,
    outline = CyberOutline,
  )

private val GlassThemeColorScheme =
  darkColorScheme(
    primary = GlassPrimary,
    onPrimary = Color(0xFF031926),
    secondary = GlassSecondary,
    onSecondary = Color(0xFF0F172A),
    tertiary = GlassTertiary,
    background = GlassBackground,
    onBackground = GlassOnBackground,
    surface = GlassSurface,
    onSurface = GlassOnSurface,
    surfaceVariant = GlassSurfaceVariant,
    onSurfaceVariant = GlassOnSurfaceVariant,
    outline = GlassOutline,
  )

private val PerformanceThemeColorScheme =
  darkColorScheme(
    primary = PerfPrimary,
    onPrimary = Color.White,
    secondary = PerfSecondary,
    onSecondary = Color.Black,
    tertiary = PerfTertiary,
    background = PerfBackground,
    onBackground = PerfOnBackground,
    surface = PerfSurface,
    onSurface = PerfOnSurface,
    surfaceVariant = PerfSurfaceVariant,
    onSurfaceVariant = PerfOnSurfaceVariant,
    outline = PerfOutline,
  )

private val AmoledThemeColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF041E49),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF041E49),
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF003549),
    background = Color.Black,
    onBackground = DarkOnBackground,
    surface = Color(0xFF0C0C0E),
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF1A1A1D),
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
  )

@Composable
fun HyperCoreTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val colorScheme: ColorScheme =
    when (themeMode) {
      AppThemeMode.DARK -> DarkThemeColorScheme
      AppThemeMode.LIGHT -> LightThemeColorScheme
      AppThemeMode.CYBER -> CyberThemeColorScheme
      AppThemeMode.GLASS -> GlassThemeColorScheme
      AppThemeMode.PERFORMANCE -> PerformanceThemeColorScheme
      AppThemeMode.AMOLED -> AmoledThemeColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content,
  )
}
