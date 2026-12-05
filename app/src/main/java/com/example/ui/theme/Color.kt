package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.domain.model.AccentPalette
import com.example.domain.model.AppThemeMode
import com.example.domain.model.ReminderCategory

data class RemindlyVisualPalette(
  val resolvedMode: AppThemeMode,
  val isDark: Boolean,
  val isMonochrome: Boolean,
  val background: Color,
  val orbPrimary: Color,
  val orbSecondary: Color,
  val orbTertiary: Color,
  val primaryAccent: Color,
  val onPrimaryAccent: Color,
  val accentGradientStart: Color,
  val accentGradientEnd: Color,
  val onAccentGradient: Color,
  val primarySoft: Color,
  val onPrimarySoft: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textDisabled: Color,
  val disabledContainer: Color,
  val cardGlassBase: Color,
  val barGlassBase: Color,
  val dialogGlassBase: Color,
  val cardSolidFallback: Color,
  val barSolidFallback: Color,
  val dialogSolidFallback: Color,
  val glassBorderTop: Color,
  val glassBorderBottom: Color,
  val successColor: Color,
  val onSuccessColor: Color,
  val warningColor: Color,
  val dangerColor: Color,
  val onDangerColor: Color,
  val categoryTints: Map<ReminderCategory, Pair<Color, Color>>,
  val calendarDotColors: Map<ReminderCategory, Color> = defaultCalendarDotColors(isDark),
) {
  val surfaceElevated: Color
    get() = dialogSolidFallback

  val secondaryOrb: Color
    get() = orbSecondary

  val sheetFill: Color
    get() = barSolidFallback

  val accentBrush: Brush
    get() = Brush.linearGradient(listOf(accentGradientStart, accentGradientEnd))
}

fun defaultCalendarDotColors(isDark: Boolean): Map<ReminderCategory, Color> =
  if (isDark) {
    mapOf(
      ReminderCategory.BIRTHDAY to Color(0xFFFF7AB6),
      ReminderCategory.ANNIVERSARY to Color(0xFF8B7CFF),
      ReminderCategory.BILL to Color(0xFFFBBF24),
      ReminderCategory.MEDICINE to Color(0xFF2DD4BF),
      ReminderCategory.OTHER to Color(0xFF60A5FA),
    )
  } else {
    mapOf(
      ReminderCategory.BIRTHDAY to Color(0xFFDB2777),
      ReminderCategory.ANNIVERSARY to Color(0xFF5B45D6),
      ReminderCategory.BILL to Color(0xFFD97706),
      ReminderCategory.MEDICINE to Color(0xFF0D9488),
      ReminderCategory.OTHER to Color(0xFF2563EB),
    )
  }

fun resolveThemeMode(
  mode: AppThemeMode,
  systemDark: Boolean,
): AppThemeMode =
  when (mode) {
    AppThemeMode.SYSTEM -> if (systemDark) AppThemeMode.AURORA else AppThemeMode.MONOCHROME_LIGHT
    else -> mode
  }

fun visualPaletteFor(
  mode: AppThemeMode,
  systemDark: Boolean,
): RemindlyVisualPalette {
  val resolved = resolveThemeMode(mode, systemDark)
  return when (resolved) {
    // Warm off-white Light Twin (#FAF8F5 canvas + crisp white cards + #5B45D6 accessible accent + shared #8B7CFF -> #FF7AB6 gradient)
    AppThemeMode.MONOCHROME_LIGHT, AppThemeMode.SYSTEM ->
      RemindlyVisualPalette(
        resolvedMode = AppThemeMode.MONOCHROME_LIGHT,
        isDark = false,
        isMonochrome = false,
        background = RemindlyTokens.ColorTokens.LightCanvas,
        orbPrimary = RemindlyTokens.ColorTokens.LightOrbPrimary,
        orbSecondary = RemindlyTokens.ColorTokens.LightOrbSecondary,
        orbTertiary = RemindlyTokens.ColorTokens.LightOrbTertiary,
        primaryAccent = RemindlyTokens.ColorTokens.LightAccent,
        onPrimaryAccent = RemindlyTokens.ColorTokens.LightOnAccent,
        accentGradientStart = RemindlyTokens.ColorTokens.AccentGradientStart,
        accentGradientEnd = RemindlyTokens.ColorTokens.AccentGradientEnd,
        onAccentGradient = RemindlyTokens.ColorTokens.OnAccentGradient,
        primarySoft = RemindlyTokens.ColorTokens.LightPrimarySoft,
        onPrimarySoft = RemindlyTokens.ColorTokens.LightOnPrimarySoft,
        textPrimary = RemindlyTokens.ColorTokens.LightTextPrimary,
        textSecondary = RemindlyTokens.ColorTokens.LightTextSecondary,
        textDisabled = RemindlyTokens.ColorTokens.LightTextDisabled,
        disabledContainer = RemindlyTokens.ColorTokens.LightDisabledBg,
        cardGlassBase = RemindlyTokens.ColorTokens.LightCard,
        barGlassBase = RemindlyTokens.ColorTokens.LightBar,
        dialogGlassBase = RemindlyTokens.ColorTokens.LightDialog,
        cardSolidFallback = RemindlyTokens.ColorTokens.LightCard,
        barSolidFallback = RemindlyTokens.ColorTokens.LightBar,
        dialogSolidFallback = RemindlyTokens.ColorTokens.LightDialog,
        glassBorderTop = Color(0xFFE7E2D9),
        glassBorderBottom = Color(0xFFDAD3C7),
        successColor = Color(0xFF15803D),
        onSuccessColor = Color(0xFFFFFFFF),
        warningColor = Color(0xFF9A5000),
        dangerColor = Color(0xFFC81E38),
        onDangerColor = Color(0xFFFFFFFF),
        categoryTints =
          mapOf(
            ReminderCategory.BIRTHDAY to (Color(0x1AE11D8B) to Color(0xFF831843)),
            ReminderCategory.ANNIVERSARY to (Color(0x1A5B45D6) to Color(0xFF3730A3)),
            ReminderCategory.BILL to (Color(0x1AB45309) to Color(0xFF78350F)),
            ReminderCategory.MEDICINE to (Color(0x1A0F766E) to Color(0xFF115E59)),
            ReminderCategory.OTHER to (Color(0x1A2563EB) to Color(0xFF1E3A8A)),
          ),
      )

    AppThemeMode.MONOCHROME_BLACK ->
      RemindlyVisualPalette(
        resolvedMode = AppThemeMode.MONOCHROME_BLACK,
        isDark = true,
        isMonochrome = true,
        background = Color(0xFF09090B),
        orbPrimary = Color(0xFF18181B),
        orbSecondary = Color(0xFF141418),
        orbTertiary = Color(0xFF27272A),
        primaryAccent = Color(0xFFFAFAFA),
        onPrimaryAccent = Color(0xFF09090B),
        accentGradientStart = Color(0xFFE4E4E7),
        accentGradientEnd = Color(0xFFFAFAFA),
        onAccentGradient = Color(0xFF09090B),
        primarySoft = Color(0xFF27272A),
        onPrimarySoft = Color(0xFFFAFAFA),
        textPrimary = Color(0xFFFAFAFA),
        textSecondary = Color(0xFFB4B4BD),
        textDisabled = Color(0xFF9E9EA8),
        disabledContainer = Color(0xFF1F1F24),
        cardGlassBase = Color(0xFF27272A),
        barGlassBase = Color(0xFF27272A),
        dialogGlassBase = Color(0xFF18181B),
        cardSolidFallback = Color(0xFF111114),
        barSolidFallback = Color(0xFF16161B),
        dialogSolidFallback = Color(0xFF1C1C22),
        glassBorderTop = Color(0xFF36363D),
        glassBorderBottom = Color(0xFF27272A),
        successColor = Color(0xFF4ADE80),
        onSuccessColor = Color(0xFF032312),
        warningColor = Color(0xFFFBBF24),
        dangerColor = Color(0xFFF87171),
        onDangerColor = Color(0xFF2B0000),
        categoryTints =
          mapOf(
            ReminderCategory.BIRTHDAY to (Color(0xFF27272A) to Color(0xFFFAFAFA)),
            ReminderCategory.ANNIVERSARY to (Color(0xFF27272A) to Color(0xFFFAFAFA)),
            ReminderCategory.BILL to (Color(0xFF27272A) to Color(0xFFFAFAFA)),
            ReminderCategory.MEDICINE to (Color(0xFF27272A) to Color(0xFFFAFAFA)),
            ReminderCategory.OTHER to (Color(0xFF27272A) to Color(0xFFFAFAFA)),
          ),
      )

    // Midnight Glass — signature theme (#070913 base, frosted glass surfaces, #8B7CFF -> #FF7AB6 gradient)
    AppThemeMode.AURORA ->
      RemindlyVisualPalette(
        resolvedMode = AppThemeMode.AURORA,
        isDark = true,
        isMonochrome = false,
        background = RemindlyTokens.ColorTokens.MidnightCanvas,
        orbPrimary = RemindlyTokens.ColorTokens.MidnightOrbPrimary,
        orbSecondary = RemindlyTokens.ColorTokens.MidnightOrbSecondary,
        orbTertiary = RemindlyTokens.ColorTokens.MidnightOrbTertiary,
        primaryAccent = RemindlyTokens.ColorTokens.MidnightAccent,
        onPrimaryAccent = RemindlyTokens.ColorTokens.MidnightOnAccent,
        accentGradientStart = RemindlyTokens.ColorTokens.AccentGradientStart,
        accentGradientEnd = RemindlyTokens.ColorTokens.AccentGradientEnd,
        onAccentGradient = RemindlyTokens.ColorTokens.OnAccentGradient,
        primarySoft = RemindlyTokens.ColorTokens.MidnightPrimarySoft,
        onPrimarySoft = RemindlyTokens.ColorTokens.MidnightOnPrimarySoft,
        textPrimary = RemindlyTokens.ColorTokens.MidnightTextPrimary,
        textSecondary = RemindlyTokens.ColorTokens.MidnightTextSecondary,
        textDisabled = RemindlyTokens.ColorTokens.MidnightTextDisabled,
        disabledContainer = RemindlyTokens.ColorTokens.MidnightDisabledBg,
        cardGlassBase = Color(0xFFCFD8FF),
        barGlassBase = Color(0xFFCFD8FF),
        dialogGlassBase = RemindlyTokens.ColorTokens.MidnightDialog,
        cardSolidFallback = RemindlyTokens.ColorTokens.MidnightCard,
        barSolidFallback = RemindlyTokens.ColorTokens.MidnightBar,
        dialogSolidFallback = RemindlyTokens.ColorTokens.MidnightDialog,
        glassBorderTop = Color(0x33FFFFFF),
        glassBorderBottom = Color(0x268B7CFF),
        successColor = Color(0xFF34D399),
        onSuccessColor = Color(0xFF042619),
        warningColor = Color(0xFFFBBF24),
        dangerColor = Color(0xFFFF7A8A),
        onDangerColor = Color(0xFF380610),
        categoryTints =
          mapOf(
            ReminderCategory.BIRTHDAY to (Color(0x2EFF7AB6) to Color(0xFFFFBEDC)),
            ReminderCategory.ANNIVERSARY to (Color(0x2E8B7CFF) to Color(0xFFE0DBFF)),
            ReminderCategory.BILL to (Color(0x2E38BDF8) to Color(0xFFBAE6FD)),
            ReminderCategory.MEDICINE to (Color(0x2E2DD4BF) to Color(0xFF99F6E4)),
            ReminderCategory.OTHER to (Color(0x2E60A5FA) to Color(0xFFBFDBFE)),
          ),
      )

    AppThemeMode.SUNSET ->
      RemindlyVisualPalette(
        resolvedMode = AppThemeMode.SUNSET,
        isDark = true,
        isMonochrome = false,
        background = Color(0xFF130B0D),
        orbPrimary = Color(0xFFFF6B5B),
        orbSecondary = Color(0xFFFFB347),
        orbTertiary = Color(0xFFB5416C),
        primaryAccent = Color(0xFFFF966B),
        onPrimaryAccent = Color(0xFF2A0C04),
        accentGradientStart = Color(0xFFFF836B),
        accentGradientEnd = Color(0xFFFFB37A),
        onAccentGradient = Color(0xFF260904),
        primarySoft = Color(0xFF381A18),
        onPrimarySoft = Color(0xFFFFE2D4),
        textPrimary = Color(0xFFFFF5F2),
        textSecondary = Color(0xFFDBC2BC),
        textDisabled = Color(0xFFC2A39C),
        disabledContainer = Color(0xFF271416),
        cardGlassBase = Color(0xFFFFECE6),
        barGlassBase = Color(0xFFFFECE6),
        dialogGlassBase = Color(0xFF261516),
        cardSolidFallback = Color(0xFF1F1113),
        barSolidFallback = Color(0xFF251517),
        dialogSolidFallback = Color(0xFF2C191C),
        glassBorderTop = Color(0x3DFFF0E8),
        glassBorderBottom = Color(0x28FF966B),
        successColor = Color(0xFF6EE7B7),
        onSuccessColor = Color(0xFF05271A),
        warningColor = Color(0xFFFCD34D),
        dangerColor = Color(0xFFFF7A7A),
        onDangerColor = Color(0xFF360606),
        categoryTints =
          mapOf(
            ReminderCategory.BIRTHDAY to (Color(0x30FF758F) to Color(0xFFFFBCC8)),
            ReminderCategory.ANNIVERSARY to (Color(0x30F472B6) to Color(0xFFFBCFE8)),
            ReminderCategory.BILL to (Color(0x30FBBF24) to Color(0xFFFDE68A)),
            ReminderCategory.MEDICINE to (Color(0x304ADE80) to Color(0xFFBBF7D0)),
            ReminderCategory.OTHER to (Color(0x30FB923C) to Color(0xFFFED7AA)),
          ),
      )

    AppThemeMode.FOREST ->
      RemindlyVisualPalette(
        resolvedMode = AppThemeMode.FOREST,
        isDark = true,
        isMonochrome = false,
        background = Color(0xFF06110C),
        orbPrimary = Color(0xFF10B981),
        orbSecondary = Color(0xFF6EE7B7),
        orbTertiary = Color(0xFF059669),
        primaryAccent = Color(0xFF4BE0A8),
        onPrimaryAccent = Color(0xFF022618),
        accentGradientStart = Color(0xFF34D399),
        accentGradientEnd = Color(0xFF6EE7B7),
        onAccentGradient = Color(0xFF022618),
        primarySoft = Color(0xFF103123),
        onPrimarySoft = Color(0xFFD1FAE5),
        textPrimary = Color(0xFFF0FDF6),
        textSecondary = Color(0xFFB2D4C5),
        textDisabled = Color(0xFF93BBA9),
        disabledContainer = Color(0xFF10221A),
        cardGlassBase = Color(0xFFE6FFF3),
        barGlassBase = Color(0xFFE6FFF3),
        dialogGlassBase = Color(0xFF0E231A),
        cardSolidFallback = Color(0xFF0C1C15),
        barSolidFallback = Color(0xFF10241C),
        dialogSolidFallback = Color(0xFF142C22),
        glassBorderTop = Color(0x38D8FFF0),
        glassBorderBottom = Color(0x284BE0A8),
        successColor = Color(0xFF6EE7B7),
        onSuccessColor = Color(0xFF032518),
        warningColor = Color(0xFFFBBF24),
        dangerColor = Color(0xFFFF8080),
        onDangerColor = Color(0xFF380606),
        categoryTints =
          mapOf(
            ReminderCategory.BIRTHDAY to (Color(0x2EF472B6) to Color(0xFFFBCFE8)),
            ReminderCategory.ANNIVERSARY to (Color(0x2E86EFAC) to Color(0xFFDCFCE7)),
            ReminderCategory.BILL to (Color(0x2E38BDF8) to Color(0xFFBAE6FD)),
            ReminderCategory.MEDICINE to (Color(0x2E34D399) to Color(0xFFA7F3D0)),
            ReminderCategory.OTHER to (Color(0x2EA7F3D0) to Color(0xFFD1FAE5)),
          ),
      )

    AppThemeMode.OCEAN ->
      RemindlyVisualPalette(
        resolvedMode = AppThemeMode.OCEAN,
        isDark = true,
        isMonochrome = false,
        background = Color(0xFF050D18),
        orbPrimary = Color(0xFF22D3EE),
        orbSecondary = Color(0xFF6366F1),
        orbTertiary = Color(0xFF0284C7),
        primaryAccent = Color(0xFF4DD6FA),
        onPrimaryAccent = Color(0xFF042334),
        accentGradientStart = Color(0xFF38BDF8),
        accentGradientEnd = Color(0xFF818CF8),
        onAccentGradient = Color(0xFF041A2C),
        primarySoft = Color(0xFF102942),
        onPrimarySoft = Color(0xFFD8F5FF),
        textPrimary = Color(0xFFF0F8FF),
        textSecondary = Color(0xFFB2CCE0),
        textDisabled = Color(0xFF93B3CB),
        disabledContainer = Color(0xFF102034),
        cardGlassBase = Color(0xFFE5F6FF),
        barGlassBase = Color(0xFFE5F6FF),
        dialogGlassBase = Color(0xFF0E1E33),
        cardSolidFallback = Color(0xFF0B1626),
        barSolidFallback = Color(0xFF101F34),
        dialogSolidFallback = Color(0xFF142740),
        glassBorderTop = Color(0x3DE0F6FF),
        glassBorderBottom = Color(0x284DD6FA),
        successColor = Color(0xFF34D399),
        onSuccessColor = Color(0xFF032317),
        warningColor = Color(0xFFFBBF24),
        dangerColor = Color(0xFFFF7D87),
        onDangerColor = Color(0xFF38050A),
        categoryTints =
          mapOf(
            ReminderCategory.BIRTHDAY to (Color(0x2EF472B6) to Color(0xFFFBCFE8)),
            ReminderCategory.ANNIVERSARY to (Color(0x2E818CF8) to Color(0xFFC7D2FE)),
            ReminderCategory.BILL to (Color(0x2E38BDF8) to Color(0xFFBAE6FD)),
            ReminderCategory.MEDICINE to (Color(0x2E2DD4BF) to Color(0xFF99F6E4)),
            ReminderCategory.OTHER to (Color(0x2E60A5FA) to Color(0xFFBFDBFE)),
          ),
      )

    AppThemeMode.ROSE ->
      RemindlyVisualPalette(
        resolvedMode = AppThemeMode.ROSE,
        isDark = false,
        isMonochrome = false,
        background = Color(0xFFFDF4F7),
        orbPrimary = Color(0xFFFDA4AF),
        orbSecondary = Color(0xFFFED7AA),
        orbTertiary = Color(0xFFF9A8D4),
        primaryAccent = Color(0xFFBE185D),
        onPrimaryAccent = Color(0xFFFFFFFF),
        accentGradientStart = Color(0xFFDB2777),
        accentGradientEnd = Color(0xFFF472B6),
        onAccentGradient = Color(0xFFFFFFFF),
        primarySoft = Color(0xFFFCE7F0),
        onPrimarySoft = Color(0xFF5D0D2E),
        textPrimary = Color(0xFF28111A),
        textSecondary = Color(0xFF543442),
        textDisabled = Color(0xFF543442),
        disabledContainer = Color(0xFFF2DFE7),
        cardGlassBase = Color(0xFFFFFFFF),
        barGlassBase = Color(0xFFFFF8FA),
        dialogGlassBase = Color(0xFFFFFFFF),
        cardSolidFallback = Color(0xFFFFFFFF),
        barSolidFallback = Color(0xFFFFF8FA),
        dialogSolidFallback = Color(0xFFFFFFFF),
        glassBorderTop = Color(0xFFF3D5E1),
        glassBorderBottom = Color(0xFFE9C2D2),
        successColor = Color(0xFF147249),
        onSuccessColor = Color(0xFFFFFFFF),
        warningColor = Color(0xFF9A5000),
        dangerColor = Color(0xFFB31D3B),
        onDangerColor = Color(0xFFFFFFFF),
        categoryTints =
          mapOf(
            ReminderCategory.BIRTHDAY to (Color(0x1FE11D48) to Color(0xFF9F1239)),
            ReminderCategory.ANNIVERSARY to (Color(0x1FA21CAF) to Color(0xFF701A75)),
            ReminderCategory.BILL to (Color(0x1F0369A1) to Color(0xFF075985)),
            ReminderCategory.MEDICINE to (Color(0x1F0F766E) to Color(0xFF115E59)),
            ReminderCategory.OTHER to (Color(0x1F9333EA) to Color(0xFF6B21A8)),
          ),
      )
  }
}

fun RemindlyVisualPalette.toMaterialColorScheme(): ColorScheme =
  if (isDark) {
    darkColorScheme(
      primary = primaryAccent,
      onPrimary = onPrimaryAccent,
      primaryContainer = primarySoft,
      onPrimaryContainer = onPrimarySoft,
      secondary = primaryAccent.copy(alpha = 0.85f),
      onSecondary = onPrimaryAccent,
      secondaryContainer = cardSolidFallback,
      onSecondaryContainer = textPrimary,
      tertiary = orbSecondary,
      onTertiary = onAccentGradient,
      background = background,
      onBackground = textPrimary,
      surface = dialogSolidFallback,
      onSurface = textPrimary,
      surfaceVariant = cardSolidFallback,
      onSurfaceVariant = textSecondary,
      surfaceContainerLowest = background,
      surfaceContainerLow = cardSolidFallback,
      surfaceContainer = barSolidFallback,
      surfaceContainerHigh = dialogSolidFallback,
      surfaceContainerHighest = dialogSolidFallback,
      outline = glassBorderBottom,
      outlineVariant = glassBorderTop,
      error = dangerColor,
      onError = onDangerColor,
      errorContainer = dangerColor.copy(alpha = 0.22f),
      onErrorContainer = textPrimary,
    )
  } else {
    lightColorScheme(
      primary = primaryAccent,
      onPrimary = onPrimaryAccent,
      primaryContainer = primarySoft,
      onPrimaryContainer = onPrimarySoft,
      secondary = textSecondary,
      onSecondary = Color.White,
      secondaryContainer = barSolidFallback,
      onSecondaryContainer = textPrimary,
      tertiary = primaryAccent,
      onTertiary = onPrimaryAccent,
      background = background,
      onBackground = textPrimary,
      surface = dialogSolidFallback,
      onSurface = textPrimary,
      surfaceVariant = barSolidFallback,
      onSurfaceVariant = textSecondary,
      surfaceContainerLowest = Color.White,
      surfaceContainerLow = cardSolidFallback,
      surfaceContainer = barSolidFallback,
      surfaceContainerHigh = dialogSolidFallback,
      surfaceContainerHighest = Color.White,
      outline = glassBorderBottom,
      outlineVariant = glassBorderTop,
      error = dangerColor,
      onError = onDangerColor,
      errorContainer = dangerColor.copy(alpha = 0.14f),
      onErrorContainer = dangerColor,
    )
  }

fun accentColorArgbFor(mode: AppThemeMode, isSystemDark: Boolean = false): Int =
  visualPaletteFor(mode, isSystemDark).primaryAccent.toArgb()

// Legacy helpers preserved for compatibility
fun lightColorSchemeFor(@Suppress("UNUSED_PARAMETER") palette: AccentPalette): ColorScheme =
  visualPaletteFor(AppThemeMode.MONOCHROME_LIGHT, false).toMaterialColorScheme()

fun darkColorSchemeFor(@Suppress("UNUSED_PARAMETER") palette: AccentPalette): ColorScheme =
  visualPaletteFor(AppThemeMode.AURORA, true).toMaterialColorScheme()

fun accentSwatchColor(palette: AccentPalette): Color =
  when (palette) {
    AccentPalette.SAGE -> Color(0xFF10B981)
    AccentPalette.OCEAN -> Color(0xFF38BDF8)
    AccentPalette.TERRACOTTA -> Color(0xFFFF8C61)
    AccentPalette.LAVENDER -> Color(0xFF8B7CFF)
  }
