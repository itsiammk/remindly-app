package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font as PlatformFont
import android.graphics.fonts.FontFamily as PlatformFontFamily
import android.os.Build
import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppFontFamily

@FontRes
fun fontResFor(appFontFamily: AppFontFamily): Int =
  when (appFontFamily) {
    AppFontFamily.INTER -> R.font.inter
    AppFontFamily.UBUNTU -> R.font.ubuntu
    AppFontFamily.ROBOTO -> R.font.roboto
    AppFontFamily.POPPINS -> R.font.poppins
    AppFontFamily.NUNITO -> R.font.nunito
    AppFontFamily.MONTSERRAT -> R.font.montserrat
    AppFontFamily.OPEN_SANS -> R.font.open_sans
  }

/**
 * Builds a Compose [FontFamily] using the local bundled TTF paired with bundled
 * Noto Sans Devanagari fallback so Hindi (Devanagari) names render cleanly in every font.
 */
fun resolveComposeFontFamily(
  context: Context?,
  appFontFamily: AppFontFamily,
): FontFamily {
  val latinRes = fontResFor(appFontFamily)
  if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    val built =
      runCatching {
        val res = context.resources
        val primaryFamily = PlatformFontFamily.Builder(PlatformFont.Builder(res, latinRes).build()).build()
        val devanagariFamily =
          PlatformFontFamily.Builder(PlatformFont.Builder(res, R.font.noto_sans_devanagari).build()).build()
        val typeface =
          Typeface.CustomFallbackBuilder(primaryFamily)
            .addCustomFallback(devanagariFamily)
            .build()
        FontFamily(typeface)
      }.getOrNull()
    if (built != null) return built
  }
  return FontFamily(
    Font(resId = latinRes, weight = FontWeight.Normal),
    Font(resId = R.font.noto_sans_devanagari, weight = FontWeight.Normal),
  )
}

@Composable
fun rememberAppFontFamily(appFontFamily: AppFontFamily): FontFamily {
  val context = LocalContext.current
  return remember(context, appFontFamily) {
    resolveComposeFontFamily(context, appFontFamily)
  }
}

val DefaultRemindlyFontFamily: FontFamily =
  FontFamily(Font(resId = R.font.inter, weight = FontWeight.Normal))

fun remindlyTypography(fontFamily: FontFamily): Typography =
  Typography(
    displayLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Light,
        fontSize = RemindlyTokens.TypeScale.displayLarge,
        lineHeight = RemindlyTokens.TypeScale.displayLargeLine,
        letterSpacing = (-2.0).sp,
        fontFeatureSettings = "tnum",
      ),
    displaySmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = RemindlyTokens.TypeScale.displaySmall,
        lineHeight = RemindlyTokens.TypeScale.displaySmallLine,
        letterSpacing = (-0.5).sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = RemindlyTokens.TypeScale.headlineMedium,
        lineHeight = RemindlyTokens.TypeScale.headlineMediumLine,
        letterSpacing = (-0.4).sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = RemindlyTokens.TypeScale.headlineSmall,
        lineHeight = RemindlyTokens.TypeScale.headlineSmallLine,
        letterSpacing = (-0.25).sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = RemindlyTokens.TypeScale.titleLarge,
        lineHeight = RemindlyTokens.TypeScale.titleLargeLine,
        letterSpacing = (-0.15).sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = RemindlyTokens.TypeScale.titleMedium,
        lineHeight = RemindlyTokens.TypeScale.titleMediumLine,
        letterSpacing = (-0.1).sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = RemindlyTokens.TypeScale.titleSmall,
        lineHeight = RemindlyTokens.TypeScale.titleSmallLine,
        letterSpacing = 0.9.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = RemindlyTokens.TypeScale.bodyLarge,
        lineHeight = RemindlyTokens.TypeScale.bodyLargeLine,
        letterSpacing = 0.1.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = RemindlyTokens.TypeScale.bodyMedium,
        lineHeight = RemindlyTokens.TypeScale.bodyMediumLine,
        letterSpacing = 0.1.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = RemindlyTokens.TypeScale.bodySmall,
        lineHeight = RemindlyTokens.TypeScale.bodySmallLine,
        letterSpacing = 0.15.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = RemindlyTokens.TypeScale.labelLarge,
        lineHeight = RemindlyTokens.TypeScale.labelLargeLine,
        letterSpacing = 0.1.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = RemindlyTokens.TypeScale.labelMedium,
        lineHeight = RemindlyTokens.TypeScale.labelMediumLine,
        letterSpacing = 0.35.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = RemindlyTokens.TypeScale.labelSmall,
        lineHeight = RemindlyTokens.TypeScale.labelSmallLine,
        letterSpacing = 0.4.sp,
      ),
  )

val RemindlyTypography: Typography = remindlyTypography(DefaultRemindlyFontFamily)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
