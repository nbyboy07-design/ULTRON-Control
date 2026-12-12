package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val UltronDarkColorScheme =
  darkColorScheme(
    primary = PrimaryBlueStart,
    onPrimary = PureWhite,
    primaryContainer = SlateCardElevated,
    onPrimaryContainer = ElectricCyan,
    secondary = ElectricCyan,
    onSecondary = ObsidianBackground,
    secondaryContainer = SlateButtonDark,
    onSecondaryContainer = PureWhite,
    tertiary = EmeraldActive,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = PureWhite,
    surface = SlateCardSurface,
    onSurface = PureWhite,
    surfaceVariant = SlateCardElevated,
    onSurfaceVariant = MutedSlate,
    outline = CyanBorder,
    outlineVariant = CyanBorderStrong,
    error = RoseOffline,
    onError = PureWhite,
  )

private val UltronShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
  )

@Composable
fun UltronControlTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = false
          isAppearanceLightNavigationBars = false
        }
      }
    }
  }

  MaterialTheme(
    colorScheme = UltronDarkColorScheme,
    typography = Typography,
    shapes = UltronShapes,
    content = content,
  )
}
