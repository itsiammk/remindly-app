package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

/**
 * Single source of truth for Remindly design tokens:
 * - Verified WCAG AA (>= 4.5:1) color tokens
 * - Strict 4/8 dp spacing grid
 * - Consistent 12/16/24 dp radii
 * - Type scale (display / title / body / label)
 * - Surface elevations & < 200ms micro-motion durations
 */
object RemindlyTokens {

  object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val sectionGap = 16.dp
    val xxxl = 32.dp
    val minTouchTarget = 48.dp
    val bottomNavClearance = 128.dp
  }

  object Radius {
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val pill = 12.dp
    val chip = sm
    val card = md
    val hero = lg
    val sheetTop = 24.dp
  }

  object Elevation {
    val none = 0.dp
    val card = 1.dp
    val bar = 4.dp
    val barScrolled = 12.dp
    val dialog = 12.dp
  }

  object Motion {
    const val tapMs = 140
    const val expandMs = 175
    const val saveMs = 180
    const val themeMs = 180
    const val confettiMs = 1600
    const val PRESS_SCALE = 0.985f
    const val PRESS_DURATION_MS = tapMs
    const val EXPAND_DURATION_MS = expandMs
    const val CHIP_SCROLL_DURATION_MS = 160
  }

  object TypeScale {
    val displayLarge = 84.sp
    val displayLargeLine = 90.sp
    val displaySmall = 28.sp
    val displaySmallLine = 34.sp

    val headlineMedium = 25.sp
    val headlineMediumLine = 31.sp
    val headlineSmall = 21.sp
    val headlineSmallLine = 27.sp

    val titleLarge = 19.sp
    val titleLargeLine = 25.sp
    val titleMedium = 16.5.sp
    val titleMediumLine = 22.5.sp
    val titleSmall = 12.5.sp
    val titleSmallLine = 17.sp

    val bodyLarge = 15.sp
    val bodyLargeLine = 22.sp
    val bodyMedium = 14.sp
    val bodyMediumLine = 20.sp
    val bodySmall = 12.5.sp
    val bodySmallLine = 17.5.sp

    val labelLarge = 14.sp
    val labelLargeLine = 20.sp
    val labelMedium = 12.5.sp
    val labelMediumLine = 17.sp
    val labelSmall = 11.5.sp
    val labelSmallLine = 15.sp
  }

  object ColorTokens {
    // Signature dark glass + purple accent palette (default)
    val AuroraBackground = Color(0xFF070B19)
    val AuroraOrbPrimary = Color(0xFF7B5CFF)
    val AuroraOrbSecondary = Color(0xFF1CE0C4)
    val AuroraOrbTertiary = Color(0xFF3A66FF)
    val AuroraAccent = Color(0xFF9B87FF)
    val AuroraOnAccent = Color(0xFF0C0824)
    val AuroraPrimarySoft = Color(0xFF1D1A3D)
    val AuroraOnPrimarySoft = Color(0xFFE7E0FF)
    val AuroraTextPrimary = Color(0xFFF3F6FF)
    val AuroraTextSecondary = Color(0xFFB8C1DD)
    val AuroraCardSolid = Color(0xFF10162B)
    val AuroraBarSolid = Color(0xFF141B34)
    val AuroraDialogSolid = Color(0xFF18203E)

    // Scrolled navbar zinc surface
    val ScrolledNavBackground = Color(0xFF09090B)
    val ScrolledNavBorder = Color(0xFF27272A)

    // Confetti celebratory accents
    val ConfettiPalette =
      listOf(
        Color(0xFF9B87FF),
        Color(0xFF1CE0C4),
        Color(0xFFF472B6),
        Color(0xFFFBBF24),
        Color(0xFF60A5FA),
      )

    // Verified >= 4.5:1 dark & light avatar backgrounds with paired foreground text
    val DarkAvatarPairs: List<Pair<Color, Color>> =
      listOf(
        Color(0xFF3B2D7A) to Color(0xFFF5F3FF), // Purple
        Color(0xFF70244E) to Color(0xFFFDF2F8), // Rose
        Color(0xFF144B6E) to Color(0xFFF0F9FF), // Sky
        Color(0xFF11544A) to Color(0xFFF0FDFA), // Teal
        Color(0xFF6B4210) to Color(0xFFFFFBEB), // Amber
        Color(0xFF2B357A) to Color(0xFFEEF2FF), // Indigo
      )

    val LightAvatarPairs: List<Pair<Color, Color>> =
      listOf(
        Color(0xFFEDE9FE) to Color(0xFF4C1D95),
        Color(0xFFFCE7F3) to Color(0xFF831843),
        Color(0xFFE0F2FE) to Color(0xFF0C4A6E),
        Color(0xFFCCFBF1) to Color(0xFF134E4A),
        Color(0xFFFEF3C7) to Color(0xFF78350F),
        Color(0xFFE0E7FF) to Color(0xFF312E81),
      )
  }

  /**
   * Computes WCAG 2.1 contrast ratio between two opaque colors (result in 1.0 .. 21.0).
   */
  fun contrastRatio(foreground: Color, background: Color): Double {
    val l1 = foreground.luminance().toDouble()
    val l2 = background.luminance().toDouble()
    val bright = max(l1, l2)
    val dark = min(l1, l2)
    return (bright + 0.05) / (dark + 0.05)
  }

  fun meetsMinimumContrast(
    foreground: Color,
    background: Color,
    minRatio: Double = 4.5,
  ): Boolean = contrastRatio(foreground, background) >= minRatio
}
