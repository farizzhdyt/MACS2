package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightAdagoColorScheme =
  lightColorScheme(
    primary = AdaUjiLime,
    onPrimary = Color.White,
    primaryContainer = AdaUjiLimeSoft,
    onPrimaryContainer = AdaUjiLimeDark,
    secondary = AdagoTealPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF2EE),
    onSecondaryContainer = AdagoTealDeep,
    tertiary = AdagoTealMid,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE3F4F1),
    onTertiaryContainer = AdagoTealDarkest,
    background = WorkspaceBackground,
    onBackground = WorkspaceTextPrimary,
    surface = WorkspaceSurface,
    onSurface = WorkspaceTextPrimary,
    surfaceVariant = WorkspaceSurfaceSubtle,
    onSurfaceVariant = WorkspaceTextMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WorkspaceBackground,
    surfaceContainer = WorkspaceSurface,
    surfaceContainerHigh = WorkspaceSurfaceSubtle,
    outline = WorkspaceBorder,
    outlineVariant = WorkspaceDivider,
    error = Color(0xFFD9434E),
    onError = Color.White,
    errorContainer = Color(0xFFFDE8EA),
    onErrorContainer = Color(0xFF831822),
  )

private val DarkEmeraldColorScheme =
  darkColorScheme(
    primary = AdaUjiLime,
    onPrimary = Color(0xFF102104),
    primaryContainer = Color(0xFF254410),
    onPrimaryContainer = AdaUjiLimeBright,
    secondary = AdagoTealLight,
    onSecondary = Color(0xFF04221E),
    secondaryContainer = Color(0xFF153E38),
    onSecondaryContainer = Color(0xFFA7EAE0),
    tertiary = AdagoTealMid,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF123631),
    onTertiaryContainer = EmeraldDarkText,
    background = EmeraldDarkBg,
    onBackground = EmeraldDarkText,
    surface = EmeraldDarkSurface,
    onSurface = EmeraldDarkText,
    surfaceVariant = EmeraldDarkElevated,
    onSurfaceVariant = EmeraldDarkMuted,
    surfaceContainerLowest = EmeraldDarkBg,
    surfaceContainerLow = EmeraldDarkSurface,
    surfaceContainer = EmeraldDarkElevated,
    surfaceContainerHigh = Color(0xFF1D4841),
    outline = EmeraldDarkBorder,
    outlineVariant = Color(0xFF1B403A),
    error = Color(0xFFF06A78),
    onError = Color(0xFF2D0A10),
    errorContainer = Color(0xFF3A161B),
    onErrorContainer = Color(0xFFFFB4BC),
  )

val FleetShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun SisFleetTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkEmeraldColorScheme else LightAdagoColorScheme
  val semanticColors = if (darkTheme) DarkFleetColors else LightFleetColors

  CompositionLocalProvider(LocalFleetColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = FleetTypography,
      shapes = FleetShapes,
      content = content,
    )
  }
}

object FleetTheme {
  val colors: FleetSemanticColors
    @Composable get() = LocalFleetColors.current
}
