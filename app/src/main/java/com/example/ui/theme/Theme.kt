package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.local.AppThemeMode

private val NightColorScheme =
  darkColorScheme(
    primary = StudioGold,
    onPrimary = Color(0xFF1A1200),
    primaryContainer = Color(0xFF4D3400),
    onPrimaryContainer = StudioGoldLight,
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF28354D),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF2DD4BF),
    background = StudioCanvasDark,
    onBackground = Color(0xFFF1F5F9),
    surface = StudioSurfaceDark,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = StudioSurfaceDark,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFF334155),
  )

private val WarmDayColorScheme =
  lightColorScheme(
    primary = WarmDayPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFB59E),
    onPrimaryContainer = WarmDayText,
    secondary = WarmDaySecondary,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFFFFE0B2),
    onSecondaryContainer = WarmDayText,
    tertiary = StudioIndigo,
    background = WarmDayBackground,
    onBackground = WarmDayText,
    surface = WarmDayNavSurface,
    onSurface = WarmDayText,
    surfaceVariant = WarmDayPanelSurface,
    onSurfaceVariant = WarmDayTextMuted,
    outlineVariant = WarmDayPanelBorder,
  )

private val KoiPondColorScheme =
  darkColorScheme(
    primary = KoiPondPrimary,
    onPrimary = Color(0xFF1C1600),
    primaryContainer = KoiPondPrimaryContainer,
    onPrimaryContainer = Color(0xFFFEF08A),
    secondary = KoiPondSecondary,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF124138),
    onSecondaryContainer = KoiPondText,
    tertiary = KoiPondTertiary,
    background = KoiPondBackground,
    onBackground = KoiPondText,
    surface = KoiPondNavSurface,
    onSurface = KoiPondText,
    surfaceVariant = KoiPondPanelSurface,
    onSurfaceVariant = KoiPondTextMuted,
    outlineVariant = KoiPondPanelBorder,
  )

private val BloodEclipseColorScheme =
  darkColorScheme(
    primary = BloodEclipsePrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = BloodEclipsePrimaryContainer,
    onPrimaryContainer = Color(0xFFFFD6DC),
    secondary = BloodEclipseSecondary,
    onSecondary = Color(0xFF2B0E12),
    secondaryContainer = Color(0xFF3A1824),
    onSecondaryContainer = Color(0xFFFCE7E3),
    tertiary = BloodEclipseTertiary,
    background = BloodEclipseBackground,
    onBackground = BloodEclipseText,
    surface = BloodEclipseNavSurface,
    onSurface = BloodEclipseText,
    surfaceVariant = BloodEclipsePanelSurface,
    onSurfaceVariant = BloodEclipseTextMuted,
    outlineVariant = BloodEclipsePanelBorder,
  )

@Composable
fun FlipOfFateTheme(
  themeMode: AppThemeMode = AppThemeMode.NIGHT,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when (themeMode) {
      AppThemeMode.NIGHT -> NightColorScheme
      AppThemeMode.DAY -> WarmDayColorScheme
      AppThemeMode.KOI_POND -> KoiPondColorScheme
      AppThemeMode.BLOOD_ECLIPSE -> BloodEclipseColorScheme
    }
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
