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
        fontSize = 84.sp,
        lineHeight = 90.sp,
        letterSpacing = (-2.0).sp,
        fontFeatureSettings = "tnum",
      ),
    displaySmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.4).sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.25).sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.15).sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        lineHeight = 22.5.sp,
        letterSpacing = (-0.1).sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.9.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.5.sp,
        letterSpacing = 0.15.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.35.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
      ),
  )

val RemindlyTypography: Typography = remindlyTypography(DefaultRemindlyFontFamily)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
