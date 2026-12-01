package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PortasTvDarkColorScheme =
  darkColorScheme(
    primary = CyanElectric,
    onPrimary = ObsidianDeep,
    primaryContainer = CyanMuted,
    onPrimaryContainer = TextPrimary,
    secondary = FireAmber,
    onSecondary = ObsidianDeep,
    secondaryContainer = FireAmberSoft,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldSignal,
    onTertiary = ObsidianDeep,
    background = ObsidianDeep,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = RoseAlert,
    onError = TextPrimary,
  )

private val PortasTvShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun PortasTvTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = PortasTvDarkColorScheme,
    typography = PortasTvTypography,
    shapes = PortasTvShapes,
    content = content,
  )
}
