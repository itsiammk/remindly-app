package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

/**
 * Single source of truth for Remindly design tokens:
 * - "Midnight glass" dark palette & warm off-white Light Twin (WCAG AA >= 4.5:1)
 * - Strict 4 / 8 / 12 / 16 / 24 dp spacing grid
 * - Consistent 12 / 16 / 24 dp radii
 * - Type scale: Display 32sp, Title 22sp, Body 16sp, Label 13sp, Caption 12sp
 * - Surface levels & motion durations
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
    // Floating nav height (60dp) + vertical margins (24dp) + 36dp breathing room >= navHeight + 16dp
    val bottomNavClearance = 124.dp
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
    val bar = 6.dp
    val barScrolled = 12.dp
    val dialog = 16.dp
  }

  object Motion {
    const val tapMs = 140
    const val expandMs = 200
    const val saveMs = 180
    const val themeMs = 200
    const val ringMs = 400
    const val confettiMs = 1800
    const val PRESS_SCALE = 0.97f
    const val PRESS_DURATION_MS = tapMs
    const val EXPAND_DURATION_MS = expandMs
    const val RING_DURATION_MS = ringMs
    const val CHIP_SCROLL_DURATION_MS = 180
  }

  object TypeScale {
    val displayLarge = 84.sp
    val displayLargeLine = 90.sp
    val displaySmall = 32.sp
    val displaySmallLine = 38.sp

    val headlineMedium = 26.sp
    val headlineMediumLine = 32.sp
    val headlineSmall = 22.sp
    val headlineSmallLine = 28.sp

    val titleLarge = 20.sp
    val titleLargeLine = 26.sp
    val titleMedium = 17.sp
    val titleMediumLine = 23.sp
    val titleSmall = 13.sp
    val titleSmallLine = 18.sp

    val bodyLarge = 16.sp
    val bodyLargeLine = 23.sp
    val bodyMedium = 15.sp
    val bodyMediumLine = 21.sp
    val bodySmall = 13.sp
    val bodySmallLine = 18.sp

    val labelLarge = 14.sp
    val labelLargeLine = 20.sp
    val labelMedium = 13.sp
    val labelMediumLine = 18.sp
    val labelSmall = 12.sp
    val labelSmallLine = 16.sp
  }

  object ColorTokens {
    // Signature Midnight Glass palette (deep near-black navy + violet-to-pink accent)
    val MidnightCanvas = Color(0xFF070913)
    val MidnightCard = Color(0xFF0F1426)
    val MidnightBar = Color(0xFF151B32)
    val MidnightDialog = Color(0xFF1C2440)
    val MidnightOrbPrimary = Color(0xFF8B7CFF)
    val MidnightOrbSecondary = Color(0xFFFF7AB6)
    val MidnightOrbTertiary = Color(0xFF3E4B9E)
    val AccentGradientStart = Color(0xFF8B7CFF)
    val AccentGradientEnd = Color(0xFFFF7AB6)
    val OnAccentGradient = Color(0xFF080A14) // >= 6.0:1 on #8B7CFF and >= 8.2:1 on #FF7AB6
    val MidnightAccent = Color(0xFF8B7CFF)
    val MidnightOnAccent = Color(0xFF080A14)
    val MidnightPrimarySoft = Color(0xFF1E1A3E)
    val MidnightOnPrimarySoft = Color(0xFFEBE7FF)
    val MidnightTextPrimary = Color(0xFFF4F6FF)
    val MidnightTextSecondary = Color(0xFFB5BED9)
    val MidnightDisabledBg = Color(0xFF1B2138)
    val MidnightTextDisabled = Color(0xFF95A0C2)

    // Warm off-white Light Twin tokens
    val LightCanvas = Color(0xFFFAF8F5)
    val LightCard = Color(0xFFFFFFFF)
    val LightBar = Color(0xFFF2EFE9)
    val LightDialog = Color(0xFFFFFFFF)
    val LightOrbPrimary = Color(0xFF8B7CFF)
    val LightOrbSecondary = Color(0xFFFF7AB6)
    val LightOrbTertiary = Color(0xFFE6DFD3)
    val LightAccent = Color(0xFF5B45D6) // >= 6.0:1 contrast on LightCanvas/LightCard
    val LightOnAccent = Color(0xFFFFFFFF)
    val LightPrimarySoft = Color(0xFFEDE8FF)
    val LightOnPrimarySoft = Color(0xFF281B73)
    val LightTextPrimary = Color(0xFF121420)
    val LightTextSecondary = Color(0xFF4D5268)
    val LightDisabledBg = Color(0xFFE8E4DC)
    val LightTextDisabled = Color(0xFF4D5268)

    // Legacy aliases preserved for backward compatibility
    val AuroraBackground = MidnightCanvas
    val AuroraOrbPrimary = MidnightOrbPrimary
    val AuroraOrbSecondary = MidnightOrbSecondary
    val AuroraOrbTertiary = MidnightOrbTertiary
    val AuroraAccent = MidnightAccent
    val AuroraOnAccent = MidnightOnAccent
    val AuroraPrimarySoft = MidnightPrimarySoft
    val AuroraOnPrimarySoft = MidnightOnPrimarySoft
    val AuroraTextPrimary = MidnightTextPrimary
    val AuroraTextSecondary = MidnightTextSecondary
    val AuroraCardSolid = MidnightCard
    val AuroraBarSolid = MidnightBar
    val AuroraDialogSolid = MidnightDialog

    // Scrolled navbar surface
    val ScrolledNavBackground = Color(0xFF0B0E1D)
    val ScrolledNavBorder = Color(0xFF282F4D)

    // Confetti celebratory accents
    val ConfettiPalette =
      listOf(
        Color(0xFF8B7CFF),
        Color(0xFFFF7AB6),
        Color(0xFF38BDF8),
        Color(0xFFFBBF24),
        Color(0xFF34D399),
      )

    // Verified >= 4.5:1 dark & light avatar backgrounds with paired foreground text
    val DarkAvatarPairs: List<Pair<Color, Color>> =
      listOf(
        Color(0xFF3B2D7A) to Color(0xFFF5F3FF), // Violet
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
