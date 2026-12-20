package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BurnItColorScheme = darkColorScheme(
  primary = EmberPrimary,
  onPrimary = PaperCream,
  primaryContainer = EmberDeep,
  onPrimaryContainer = EmberCore,
  secondary = EmberBright,
  onSecondary = CharcoalNight,
  background = CharcoalNight,
  onBackground = AshLight,
  surface = CharcoalElevated,
  onSurface = PaperCream,
  surfaceVariant = CharcoalSoft,
  onSurfaceVariant = AshMid,
  outline = AshDark,
)

private val BurnItShapes = Shapes(
  small = RoundedCornerShape(4.dp),
  medium = RoundedCornerShape(8.dp),
  large = RoundedCornerShape(20.dp),
)

@Composable
fun BurnItTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = BurnItColorScheme,
    typography = BurnItTypography,
    shapes = BurnItShapes,
    content = content,
  )
}
