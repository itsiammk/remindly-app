package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.domain.model.AccentPalette
import com.example.domain.model.AppDisplaySize
import com.example.domain.model.AppFontFamily
import com.example.domain.model.AppThemeMode
import com.example.domain.model.ReminderCategory

data class VisualPerformanceConfig(
  val lowPowerVisuals: Boolean = false,
  val reducedMotion: Boolean = false,
)

val LocalIsMonochrome = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalRemindlyPalette =
  staticCompositionLocalOf { visualPaletteFor(AppThemeMode.AURORA, systemDark = true) }
val LocalVisualPerformance = staticCompositionLocalOf { VisualPerformanceConfig() }
val LocalAppFontFamily = staticCompositionLocalOf { AppFontFamily.INTER }
val LocalAppDisplaySize = staticCompositionLocalOf { AppDisplaySize.MEDIUM }

val RemindlyShapes =
  Shapes(
    extraSmall = RoundedCornerShape(RemindlyTokens.Radius.xs),
    small = RoundedCornerShape(RemindlyTokens.Radius.sm),
    medium = RoundedCornerShape(RemindlyTokens.Radius.md),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(RemindlyTokens.Radius.lg),
  )

private fun readSystemReducedMotion(context: Context): Boolean =
  runCatching {
    Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.ANIMATOR_DURATION_SCALE,
      1f,
    ) == 0f
  }.getOrDefault(false)

private fun readPowerSaveMode(context: Context): Boolean =
  runCatching {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    pm?.isPowerSaveMode == true
  }.getOrDefault(false)

@Composable
private fun animateCategoryTints(
  target: Map<ReminderCategory, Pair<Color, Color>>,
  animDuration: Int,
): Map<ReminderCategory, Pair<Color, Color>> {
  val animSpec = tween<Color>(animDuration)
  return ReminderCategory.entries.associateWith { category ->
    val pair = target[category] ?: (Color.Transparent to Color.White)
    val bg by animateColorAsState(pair.first, animSpec, label = "cat_bg_${category.name}")
    val fg by animateColorAsState(pair.second, animSpec, label = "cat_fg_${category.name}")
    bg to fg
  }
}

@Composable
fun RemindlyTheme(
  themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  @Suppress("UNUSED_PARAMETER") accentPalette: AccentPalette = AccentPalette.SAGE,
  lowPowerVisuals: Boolean = false,
  fontFamily: AppFontFamily = AppFontFamily.INTER,
  displaySize: AppDisplaySize = AppDisplaySize.MEDIUM,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val currentDensity = LocalDensity.current
  val systemDark = isSystemInDarkTheme()
  val targetPalette = remember(themeMode, systemDark) { visualPaletteFor(themeMode, systemDark) }

  val systemPowerSave = remember(context) { readPowerSaveMode(context) }
  val systemReducedMotion = remember(context) { readSystemReducedMotion(context) }
  val effectiveLowPower = lowPowerVisuals || systemPowerSave
  val animDuration = if (systemReducedMotion) 0 else RemindlyTokens.Motion.themeMs
  val colorSpec = tween<Color>(animDuration)

  val animBg by animateColorAsState(targetPalette.background, colorSpec, label = "theme_bg")
  val animOrb1 by animateColorAsState(targetPalette.orbPrimary, colorSpec, label = "theme_orb1")
  val animOrb2 by animateColorAsState(targetPalette.orbSecondary, colorSpec, label = "theme_orb2")
  val animOrb3 by animateColorAsState(targetPalette.orbTertiary, colorSpec, label = "theme_orb3")
  val animAccent by animateColorAsState(targetPalette.primaryAccent, colorSpec, label = "theme_accent")
  val animOnAccent by animateColorAsState(targetPalette.onPrimaryAccent, colorSpec, label = "theme_on_accent")
  val animGradStart by animateColorAsState(targetPalette.accentGradientStart, colorSpec, label = "theme_grad_start")
  val animGradEnd by animateColorAsState(targetPalette.accentGradientEnd, colorSpec, label = "theme_grad_end")
  val animOnGrad by animateColorAsState(targetPalette.onAccentGradient, colorSpec, label = "theme_on_grad")
  val animPrimarySoft by animateColorAsState(targetPalette.primarySoft, colorSpec, label = "theme_primary_soft")
  val animOnPrimarySoft by animateColorAsState(targetPalette.onPrimarySoft, colorSpec, label = "theme_on_primary_soft")
  val animTextPrimary by animateColorAsState(targetPalette.textPrimary, colorSpec, label = "theme_text1")
  val animTextSecondary by animateColorAsState(targetPalette.textSecondary, colorSpec, label = "theme_text2")
  val animTextDisabled by animateColorAsState(targetPalette.textDisabled, colorSpec, label = "theme_text_disabled")
  val animDisabledBg by animateColorAsState(targetPalette.disabledContainer, colorSpec, label = "theme_disabled_bg")
  val animCardGlass by animateColorAsState(targetPalette.cardGlassBase, colorSpec, label = "theme_card_glass")
  val animBarGlass by animateColorAsState(targetPalette.barGlassBase, colorSpec, label = "theme_bar_glass")
  val animDialogGlass by animateColorAsState(targetPalette.dialogGlassBase, colorSpec, label = "theme_dialog_glass")
  val animCardSolid by animateColorAsState(targetPalette.cardSolidFallback, colorSpec, label = "theme_card_solid")
  val animBarSolid by animateColorAsState(targetPalette.barSolidFallback, colorSpec, label = "theme_bar_solid")
  val animDialogSolid by animateColorAsState(targetPalette.dialogSolidFallback, colorSpec, label = "theme_dialog_solid")
  val animBorderTop by animateColorAsState(targetPalette.glassBorderTop, colorSpec, label = "theme_border_top")
  val animBorderBottom by animateColorAsState(targetPalette.glassBorderBottom, colorSpec, label = "theme_border_bottom")
  val animSuccess by animateColorAsState(targetPalette.successColor, colorSpec, label = "theme_success")
  val animOnSuccess by animateColorAsState(targetPalette.onSuccessColor, colorSpec, label = "theme_on_success")
  val animWarning by animateColorAsState(targetPalette.warningColor, colorSpec, label = "theme_warning")
  val animDanger by animateColorAsState(targetPalette.dangerColor, colorSpec, label = "theme_danger")
  val animOnDanger by animateColorAsState(targetPalette.onDangerColor, colorSpec, label = "theme_on_danger")
  val animCategoryTints = animateCategoryTints(targetPalette.categoryTints, animDuration)

  val animatedPalette =
    targetPalette.copy(
      background = animBg,
      orbPrimary = animOrb1,
      orbSecondary = animOrb2,
      orbTertiary = animOrb3,
      primaryAccent = animAccent,
      onPrimaryAccent = animOnAccent,
      accentGradientStart = animGradStart,
      accentGradientEnd = animGradEnd,
      onAccentGradient = animOnGrad,
      primarySoft = animPrimarySoft,
      onPrimarySoft = animOnPrimarySoft,
      textPrimary = animTextPrimary,
      textSecondary = animTextSecondary,
      textDisabled = animTextDisabled,
      disabledContainer = animDisabledBg,
      cardGlassBase = animCardGlass,
      barGlassBase = animBarGlass,
      dialogGlassBase = animDialogGlass,
      cardSolidFallback = animCardSolid,
      barSolidFallback = animBarSolid,
      dialogSolidFallback = animDialogSolid,
      glassBorderTop = animBorderTop,
      glassBorderBottom = animBorderBottom,
      successColor = animSuccess,
      onSuccessColor = animOnSuccess,
      warningColor = animWarning,
      dangerColor = animDanger,
      onDangerColor = animOnDanger,
      categoryTints = animCategoryTints,
    )

  val colorScheme = animatedPalette.toMaterialColorScheme()
  val resolvedFont = rememberAppFontFamily(fontFamily)
  val typography = remember(resolvedFont) { remindlyTypography(resolvedFont) }
  val scaledDensity =
    remember(currentDensity, displaySize) {
      Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * displaySize.scale).coerceIn(0.75f, 2.2f),
      )
    }

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !targetPalette.isDark
        controller.isAppearanceLightNavigationBars = !targetPalette.isDark
      }
    }
  }

  CompositionLocalProvider(
    LocalIsMonochrome provides targetPalette.isMonochrome,
    LocalIsDarkTheme provides targetPalette.isDark,
    LocalRemindlyPalette provides animatedPalette,
    LocalVisualPerformance provides
      VisualPerformanceConfig(
        lowPowerVisuals = effectiveLowPower,
        reducedMotion = systemReducedMotion,
      ),
    LocalAppFontFamily provides fontFamily,
    LocalAppDisplaySize provides displaySize,
    LocalDensity provides scaledDensity,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = RemindlyShapes,
      content = content,
    )
  }
}
