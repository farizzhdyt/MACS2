package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Adago & Ada-Uji Brand Palette (Emerald Teal + Fresh Lime + Crisp White) ---
val AdagoTealDarkest = Color(0xFF0F473F)
val AdagoTealDeep = Color(0xFF145950)
val AdagoTealPrimary = Color(0xFF1F7A6D)
val AdagoTealMid = Color(0xFF288D7F)
val AdagoTealLight = Color(0xFF34A393)

val AdaUjiLime = Color(0xFF84BE2A)
val AdaUjiLimeBright = Color(0xFF96CE35)
val AdaUjiLimeDark = Color(0xFF5D9B16)
val AdaUjiLimeSoft = Color(0xFFEFF8DF)

// --- Light Workspace Surface (Matching image_f0ca308d.png) ---
val WorkspaceBackground = Color(0xFFF5F7F8)
val WorkspaceSurface = Color(0xFFFFFFFF)
val WorkspaceSurfaceSubtle = Color(0xFFF8FAFB)
val WorkspaceBorder = Color(0xFFE2E8F0)
val WorkspaceDivider = Color(0xFFE7EDF2)
val WorkspaceTextPrimary = Color(0xFF1E293B)
val WorkspaceTextMuted = Color(0xFF64748B)

// --- Dark Emerald Mode (Optional Toggle) ---
val EmeraldDarkBg = Color(0xFF091E1B)
val EmeraldDarkSurface = Color(0xFF102C28)
val EmeraldDarkElevated = Color(0xFF173B35)
val EmeraldDarkBorder = Color(0xFF23524A)
val EmeraldDarkText = Color(0xFFF0F7F5)
val EmeraldDarkMuted = Color(0xFF9AC2BA)

@Immutable
data class FleetSemanticColors(
  val success: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val danger: Color,
  val dangerContainer: Color,
  val onDangerContainer: Color,
  val info: Color,
  val infoContainer: Color,
  val cardBorder: Color,
  val elevatedSurface: Color,
  val goldAccent: Color,
  val tealAccent: Color,
  val portalTopDark: Color,
  val portalGradientStart: Color,
  val portalGradientEnd: Color,
  val limePrimary: Color,
  val limeDark: Color,
)

val LightFleetColors =
  FleetSemanticColors(
    success = AdaUjiLimeDark,
    successContainer = Color(0xFFE6F4D7),
    onSuccessContainer = Color(0xFF2D5B08),
    warning = Color(0xFFE5A414),
    warningContainer = Color(0xFFFEF5DC),
    onWarningContainer = Color(0xFF7A5103),
    danger = Color(0xFFD9434E),
    dangerContainer = Color(0xFFFDE8EA),
    onDangerContainer = Color(0xFF831822),
    info = AdagoTealPrimary,
    infoContainer = Color(0xFFE3F4F1),
    cardBorder = WorkspaceBorder,
    elevatedSurface = WorkspaceSurfaceSubtle,
    goldAccent = AdaUjiLime,
    tealAccent = AdagoTealPrimary,
    portalTopDark = AdagoTealDeep,
    portalGradientStart = AdagoTealMid,
    portalGradientEnd = AdagoTealPrimary,
    limePrimary = AdaUjiLime,
    limeDark = AdaUjiLimeDark,
  )

val DarkFleetColors =
  FleetSemanticColors(
    success = AdaUjiLimeBright,
    successContainer = Color(0xFF1B3A18),
    onSuccessContainer = Color(0xFFBDF284),
    warning = Color(0xFFF2B63D),
    warningContainer = Color(0xFF382A0D),
    onWarningContainer = Color(0xFFFFDA8A),
    danger = Color(0xFFF06A78),
    dangerContainer = Color(0xFF3A161B),
    onDangerContainer = Color(0xFFFFB4BC),
    info = AdagoTealLight,
    infoContainer = Color(0xFF163D37),
    cardBorder = EmeraldDarkBorder,
    elevatedSurface = EmeraldDarkElevated,
    goldAccent = AdaUjiLimeBright,
    tealAccent = AdagoTealLight,
    portalTopDark = AdagoTealDarkest,
    portalGradientStart = AdagoTealDeep,
    portalGradientEnd = AdagoTealDarkest,
    limePrimary = AdaUjiLime,
    limeDark = AdaUjiLimeDark,
  )

val LocalFleetColors = staticCompositionLocalOf { LightFleetColors }
