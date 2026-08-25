package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = AccentPureWhite,
  onPrimary = CanvasBackground,
  primaryContainer = SurfaceContainerHigh,
  onPrimaryContainer = TextOnSurface,
  secondary = AccentWarmTitanium,
  onSecondary = CanvasBackground,
  secondaryContainer = SurfaceContainer,
  onSecondaryContainer = TextOnSurface,
  tertiary = OrangeWarning,
  onTertiary = CanvasBackground,
  tertiaryContainer = OrangeWarningContainer,
  onTertiaryContainer = OrangeWarning,
  error = RedError,
  onError = CanvasBackground,
  errorContainer = RedErrorContainer,
  onErrorContainer = RedError,
  background = CanvasBackground,
  onBackground = TextOnSurface,
  surface = SurfaceDark,
  onSurface = TextOnSurface,
  surfaceVariant = SurfaceContainerHighest,
  onSurfaceVariant = TextOnSurfaceVariant,
  outline = OutlineColor,
  outlineVariant = OutlineVariant
)

@Composable
fun TraceXTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  accentColor: Color = AccentPureWhite,
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme.copy(
    primary = accentColor,
    primaryContainer = SurfaceContainerHigh
  )

  MaterialTheme(
    colorScheme = colorScheme,
    typography = TraceXTypography,
    content = content
  )
}

