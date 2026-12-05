package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.localization.LocalStrings
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class GlassLevel {
  CARD, // Level 1: 8-12% tint
  BAR, // Level 2: 14-20% tint
  DIALOG, // Level 3: 22-28% tint
}

@Composable
fun AmbientOrbBackground(
  modifier: Modifier = Modifier,
  pulseBoost: Boolean = false,
  content: @Composable BoxScope.() -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val perf = LocalVisualPerformance.current
  val animateOrbs = !perf.lowPowerVisuals && !perf.reducedMotion

  val infiniteTransition = rememberInfiniteTransition(label = "ambient_orbs")
  val driftPhase by
    if (animateOrbs) {
      infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = if (pulseBoost) 9_000 else 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "orb_drift_phase",
      )
    } else {
      remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    }

  val pulseFactor by
    if (animateOrbs && pulseBoost) {
      infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 3_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
          ),
        label = "orb_pulse_factor",
      )
    } else {
      remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

  Box(modifier = modifier.fillMaxSize().background(palette.background)) {
    val orbBlurModifier =
      if (!perf.lowPowerVisuals && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.fillMaxSize().blur(if (pulseBoost) 38.dp else 28.dp)
      } else {
        Modifier.fillMaxSize()
      }

    Canvas(modifier = orbBlurModifier) {
      val w = size.width
      val h = size.height
      if (w <= 0f || h <= 0f) return@Canvas

      val primaryAlpha = if (palette.isMonochrome) (if (palette.isDark) 0.28f else 0.34f) else (if (pulseBoost) 0.34f else 0.19f)
      val secondaryAlpha = if (palette.isMonochrome) (if (palette.isDark) 0.20f else 0.28f) else (if (pulseBoost) 0.28f else 0.15f)
      val tertiaryAlpha = if (palette.isMonochrome) (if (palette.isDark) 0.14f else 0.22f) else (if (pulseBoost) 0.22f else 0.12f)

      val c1 =
        Offset(
          x = w * (0.20f + 0.08f * cos(driftPhase)),
          y = h * (0.16f + 0.06f * sin(driftPhase)),
        )
      val r1 = (w.coerceAtLeast(h) * 0.48f) * pulseFactor

      val c2 =
        Offset(
          x = w * (0.82f + 0.09f * sin(driftPhase * 0.8f)),
          y = h * (0.42f + 0.08f * cos(driftPhase * 0.8f)),
        )
      val r2 = (w.coerceAtLeast(h) * 0.44f) * pulseFactor

      val c3 =
        Offset(
          x = w * (0.36f + 0.10f * sin(driftPhase * 1.15f + 1.4f)),
          y = h * (0.84f + 0.06f * cos(driftPhase * 1.15f)),
        )
      val r3 = (w.coerceAtLeast(h) * 0.42f)

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(palette.orbPrimary.copy(alpha = primaryAlpha), Color.Transparent),
            center = c1,
            radius = r1,
          ),
        center = c1,
        radius = r1,
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(palette.orbSecondary.copy(alpha = secondaryAlpha), Color.Transparent),
            center = c2,
            radius = r2,
          ),
        center = c2,
        radius = r2,
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(palette.orbTertiary.copy(alpha = tertiaryAlpha), Color.Transparent),
            center = c3,
            radius = r3,
          ),
        center = c3,
        radius = r3,
      )
    }

    content()
  }
}

@Composable
fun GlassSurface(
  modifier: Modifier = Modifier,
  level: GlassLevel = GlassLevel.CARD,
  shape: Shape = RoundedCornerShape(16.dp),
  tintOverlay: Color? = null,
  accentBorder: Color? = null,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val perf = LocalVisualPerformance.current
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by
    animateFloatAsState(
      targetValue = if (onClick != null && isPressed && !perf.reducedMotion) RemindlyTokens.Motion.PRESS_SCALE else 1f,
      animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMedium),
      label = "glass_press_scale",
    )

  val (topAlpha, bottomAlpha, solidFallback, shadowElevation) =
    when (level) {
      GlassLevel.CARD ->
        Quadruple(
          if (palette.isDark) 0.08f else 0.96f,
          if (palette.isDark) 0.05f else 0.90f,
          palette.cardSolidFallback,
          if (palette.isDark) RemindlyTokens.Elevation.none else RemindlyTokens.Elevation.card,
        )
      GlassLevel.BAR ->
        Quadruple(
          if (palette.isDark) 0.13f else 0.98f,
          if (palette.isDark) 0.09f else 0.94f,
          palette.barSolidFallback,
          if (palette.isDark) 2.dp else RemindlyTokens.Elevation.bar,
        )
      GlassLevel.DIALOG ->
        Quadruple(
          if (palette.isDark) 0.96f else 0.99f,
          if (palette.isDark) 0.92f else 0.97f,
          palette.dialogSolidFallback,
          RemindlyTokens.Elevation.dialog,
        )
    }

  val baseColor =
    when (level) {
      GlassLevel.CARD -> palette.cardGlassBase
      GlassLevel.BAR -> palette.barGlassBase
      GlassLevel.DIALOG -> palette.dialogGlassBase
    }

  val targetTopColor =
    if (perf.lowPowerVisuals || palette.isMonochrome) {
      if (tintOverlay != null) lerpColor(solidFallback, tintOverlay, if (palette.isDark) 0.14f else 0.08f)
      else solidFallback
    } else {
      val baseTop = baseColor.copy(alpha = topAlpha)
      if (tintOverlay != null) lerpColor(baseTop, tintOverlay, 0.18f) else baseTop
    }

  val targetBottomColor =
    if (perf.lowPowerVisuals || palette.isMonochrome) {
      targetTopColor
    } else {
      val baseBottom = baseColor.copy(alpha = bottomAlpha)
      if (tintOverlay != null) lerpColor(baseBottom, tintOverlay, 0.13f) else baseBottom
    }

  val animColorSpec = tween<Color>(if (perf.reducedMotion) 0 else 160)
  val cTop by animateColorAsState(targetTopColor, animColorSpec, label = "surface_top")
  val cBottom by animateColorAsState(targetBottomColor, animColorSpec, label = "surface_bottom")

  val borderTopColor by
    animateColorAsState(
      targetValue = accentBorder?.copy(alpha = 0.72f) ?: palette.glassBorderTop,
      animationSpec = animColorSpec,
      label = "surface_border_top",
    )
  val borderBottomColor by
    animateColorAsState(
      targetValue = accentBorder?.copy(alpha = 0.42f) ?: palette.glassBorderBottom,
      animationSpec = animColorSpec,
      label = "surface_border_bottom",
    )

  val backgroundBrush = Brush.verticalGradient(listOf(cTop, cBottom))
  val borderBrush = Brush.verticalGradient(listOf(borderTopColor, borderBottomColor))

  val clickableMod =
    if (onClick != null) {
      Modifier.clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onClick()
        },
      )
    } else {
      Modifier
    }

  val shadowColor =
    if (palette.isDark) Color.Black.copy(alpha = 0.36f) else Color(0xFF09090B).copy(alpha = 0.06f)

  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .then(
          if (shadowElevation > 0.dp) {
            Modifier.shadow(
              elevation = shadowElevation,
              shape = shape,
              ambientColor = shadowColor,
              spotColor = shadowColor,
            )
          } else {
            Modifier
          }
        )
        .clip(shape)
        .background(backgroundBrush)
        .border(BorderStroke(1.dp, borderBrush), shape)
        .then(clickableMod),
    content = content,
  )
}

@Composable
fun GlassIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = LocalRemindlyPalette.current.textPrimary,
  accentHighlighted: Boolean = false,
  size: Dp = 48.dp,
) {
  val palette = LocalRemindlyPalette.current
  val iconShape = RoundedCornerShape(12.dp)
  GlassSurface(
    level = GlassLevel.BAR,
    shape = iconShape,
    tintOverlay = if (accentHighlighted) palette.primaryAccent else null,
    accentBorder = if (accentHighlighted) palette.primaryAccent else null,
    onClick = onClick,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(size)
        .semantics { this.contentDescription = contentDescription },
  ) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (accentHighlighted) palette.primaryAccent else tint,
        modifier = Modifier.size(19.dp),
      )
    }
  }
}

@Composable
fun GlassPillButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  isPrimary: Boolean = true,
  enabled: Boolean = true,
  contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
) {
  val palette = LocalRemindlyPalette.current
  val perf = LocalVisualPerformance.current
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val btnShape = RoundedCornerShape(RemindlyTokens.Radius.sm)

  val scale by
    animateFloatAsState(
      targetValue = if (enabled && isPressed && !perf.reducedMotion) RemindlyTokens.Motion.PRESS_SCALE else 1f,
      animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
      label = "pill_scale",
    )

  val colorSpec = tween<Color>(if (perf.reducedMotion) 0 else 160)
  val gradStart by
    animateColorAsState(
      targetValue =
        when {
          !enabled && isPrimary -> palette.disabledContainer
          isPrimary -> palette.accentGradientStart
          else -> palette.cardSolidFallback
        },
      animationSpec = colorSpec,
      label = "btn_bg_start",
    )
  val gradEnd by
    animateColorAsState(
      targetValue =
        when {
          !enabled && isPrimary -> palette.disabledContainer
          isPrimary -> palette.accentGradientEnd
          else -> palette.cardSolidFallback
        },
      animationSpec = colorSpec,
      label = "btn_bg_end",
    )
  val targetContentColor =
    when {
      !enabled -> palette.textDisabled
      isPrimary -> palette.onAccentGradient
      else -> palette.textPrimary
    }
  val contentColor by animateColorAsState(targetContentColor, colorSpec, label = "btn_fg")

  val borderColor =
    when {
      !enabled && isPrimary -> palette.glassBorderBottom
      !isPrimary -> palette.glassBorderBottom
      else -> Color.Transparent
    }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(btnShape)
        .background(Brush.linearGradient(listOf(gradStart, gradEnd)))
        .then(
          if (borderColor != Color.Transparent) {
            Modifier.border(
              BorderStroke(1.dp, borderColor),
              btnShape,
            )
          } else {
            Modifier
          }
        )
        .clickable(
          enabled = enabled,
          role = Role.Button,
          interactionSource = interactionSource,
          indication = null,
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
          },
        )
        .padding(contentPadding),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(17.dp),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun GlassChip(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val chipShape = RoundedCornerShape(RemindlyTokens.Radius.chip)
  val accentColor = if (selected) palette.primaryAccent else null
  val borderColor =
    if (selected) palette.accentGradientEnd.copy(alpha = 0.72f) else null
  GlassSurface(
    level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
    shape = chipShape,
    tintOverlay = accentColor,
    accentBorder = borderColor,
    onClick = if (enabled) onClick else null,
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      content = content,
    )
  }
}

/**
 * Horizontal chip LazyRow with right-edge alpha fade, snap-fling behavior,
 * and automatic scrolling so the active chip is never clipped at either viewport edge.
 */
@Composable
fun FadingSnapChipLazyRow(
  selectedIndex: Int,
  modifier: Modifier = Modifier,
  listState: LazyListState = rememberLazyListState(),
  contentPadding: PaddingValues = PaddingValues(start = 0.dp, end = 24.dp),
  horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
  content: LazyListScope.() -> Unit,
) {
  val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

  LaunchedEffect(selectedIndex) {
    if (selectedIndex >= 0) {
      val layoutInfo = listState.layoutInfo
      val visible = layoutInfo.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
      val viewportStart = layoutInfo.viewportStartOffset
      val viewportEnd = layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding
      val isCompletelyVisible =
        visible != null &&
          visible.offset >= viewportStart &&
          (visible.offset + visible.size) <= viewportEnd
      if (!isCompletelyVisible) {
        val scrollOffset = if (selectedIndex == 0) 0 else -32
        listState.animateScrollToItem(selectedIndex, scrollOffset)
      }
    }
  }

  LazyRow(
    state = listState,
    flingBehavior = snapBehavior,
    contentPadding = contentPadding,
    horizontalArrangement = horizontalArrangement,
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
          drawContent()
          if (listState.canScrollForward) {
            val fadePx = 28.dp.toPx().coerceAtMost(size.width * 0.25f)
            if (fadePx > 1f) {
              drawRect(
                brush =
                  Brush.horizontalGradient(
                    colors = listOf(Color.Black, Color.Transparent),
                    startX = size.width - fadePx,
                    endX = size.width,
                  ),
                blendMode = BlendMode.DstIn,
              )
            }
          }
        },
    content = content,
  )
}

@Composable
fun GlassSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val palette = LocalRemindlyPalette.current
  val perf = LocalVisualPerformance.current
  val haptic = LocalHapticFeedback.current
  val trackShape = RoundedCornerShape(13.dp)

  val trackColor by
    animateColorAsState(
      targetValue =
        if (checked) palette.primaryAccent
        else palette.textSecondary.copy(alpha = if (palette.isDark) 0.28f else 0.20f),
      animationSpec = tween(if (perf.reducedMotion) 0 else 160),
      label = "switch_track",
    )

  val knobColor by
    animateColorAsState(
      targetValue = if (checked) palette.onPrimaryAccent else Color.White,
      animationSpec = tween(if (perf.reducedMotion) 0 else 160),
      label = "switch_knob",
    )

  val knobOffset by
    animateDpAsState(
      targetValue = if (checked) 22.dp else 3.dp,
      animationSpec =
        if (perf.reducedMotion) tween(0)
        else spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
      label = "switch_knob_offset",
    )

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .clickable(
          enabled = enabled,
          role = Role.Switch,
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCheckedChange(!checked)
          },
        )
        .alpha(if (enabled) 1f else 0.5f),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.width(46.dp)
          .height(26.dp)
          .clip(trackShape)
          .background(trackColor)
          .border(
            width = 1.dp,
            color =
              if (checked) palette.primaryAccent
              else palette.glassBorderBottom,
            shape = trackShape,
          ),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier =
          Modifier.offset(x = knobOffset)
            .size(20.dp)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(knobColor),
      )
    }
  }
}

@Composable
fun AnimatedCheckmark(
  checked: Boolean,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
  checkedFillColor: Color = LocalRemindlyPalette.current.primaryAccent,
  checkmarkColor: Color = LocalRemindlyPalette.current.onPrimaryAccent,
) {
  val palette = LocalRemindlyPalette.current
  val perf = LocalVisualPerformance.current
  val boxShape = RoundedCornerShape(5.dp)

  val progress by
    animateFloatAsState(
      targetValue = if (checked) 1f else 0f,
      animationSpec =
        if (perf.reducedMotion) tween(0)
        else spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
      label = "check_draw",
    )

  val fillColor by
    animateColorAsState(
      targetValue =
        if (checked) checkedFillColor
        else palette.cardSolidFallback,
      animationSpec = tween(if (perf.reducedMotion) 0 else 160),
      label = "check_fill",
    )

  val borderColor by
    animateColorAsState(
      targetValue = if (checked) checkedFillColor else palette.textSecondary.copy(alpha = 0.45f),
      animationSpec = tween(if (perf.reducedMotion) 0 else 160),
      label = "check_border",
    )

  Box(
    modifier =
      modifier
        .size(size)
        .clip(boxShape)
        .background(fillColor)
        .border(
          width = 1.5.dp,
          color = borderColor,
          shape = boxShape,
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (progress > 0.02f) {
      Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
        val w = this.size.width
        val h = this.size.height
        val fullPath =
          Path().apply {
            moveTo(w * 0.14f, h * 0.54f)
            lineTo(w * 0.40f, h * 0.80f)
            lineTo(w * 0.86f, h * 0.24f)
          }
        val measure = PathMeasure().apply { setPath(fullPath, false) }
        val animatedPath = Path()
        measure.getSegment(0f, measure.length * progress, animatedPath, true)
        drawPath(
          path = animatedPath,
          color = checkmarkColor,
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }
    }
  }
}

@Composable
fun SkeletonReminderPlaceholder(modifier: Modifier = Modifier) {
  val palette = LocalRemindlyPalette.current
  val perf = LocalVisualPerformance.current
  val shimmerAlpha by
    if (!perf.lowPowerVisuals && !perf.reducedMotion) {
      rememberInfiniteTransition(label = "skeleton_shimmer").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
          ),
        label = "shimmer_alpha",
      )
    } else {
      remember { androidx.compose.runtime.mutableFloatStateOf(0.55f) }
    }

  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    repeat(4) {
      GlassSurface(
        level = GlassLevel.CARD,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(76.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(palette.textSecondary.copy(alpha = 0.14f * shimmerAlpha)),
          )
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(0.58f)
                  .height(14.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(palette.textSecondary.copy(alpha = 0.18f * shimmerAlpha)),
            )
            Box(
              modifier =
                Modifier.fillMaxWidth(0.38f)
                  .height(11.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(palette.textSecondary.copy(alpha = 0.12f * shimmerAlpha)),
            )
          }
          Box(
            modifier =
              Modifier.width(58.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.textSecondary.copy(alpha = 0.12f * shimmerAlpha)),
          )
        }
      }
    }
  }
}

enum class MainNavTab {
  HOME,
  CALENDAR,
  SETTINGS,
}

@Composable
fun FloatingGlassBottomBar(
  selectedTab: MainNavTab,
  onSelectTab: (MainNavTab) -> Unit,
  onAddClick: () -> Unit,
  onAddBulkClick: (() -> Unit)? = null,
  onImportContactsClick: (() -> Unit)? = null,
  isMinimized: Boolean = false,
  isScrolledDark: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val palette = LocalRemindlyPalette.current
  val perf = LocalVisualPerformance.current
  val strings = LocalStrings.current
  val haptic = LocalHapticFeedback.current
  var addMenuExpanded by remember { mutableStateOf(false) }

  val barShape = RoundedCornerShape(RemindlyTokens.Radius.lg)
  val itemShape = RoundedCornerShape(RemindlyTokens.Radius.sm)
  val animDuration = if (perf.reducedMotion) 0 else RemindlyTokens.Motion.saveMs
  val colorSpec = tween<Color>(animDuration)

  // Smooth transition to rich zinc-950 dark navbar while scrolling
  val targetBarBg =
    if (isScrolledDark) {
      RemindlyTokens.ColorTokens.ScrolledNavBackground.copy(alpha = 0.96f)
    } else {
      palette.barSolidFallback.copy(alpha = if (palette.isDark) 0.94f else 0.97f)
    }
  val targetBarBorder =
    if (isScrolledDark) {
      RemindlyTokens.ColorTokens.ScrolledNavBorder
    } else {
      palette.glassBorderBottom
    }
  val targetSelectedBg =
    when {
      isScrolledDark && palette.isDark && !palette.isMonochrome ->
        palette.primaryAccent.copy(alpha = 0.18f)
      isScrolledDark -> Color(0xFF27272A)
      else -> palette.primarySoft
    }
  val targetSelectedBorder =
    when {
      isScrolledDark && palette.isDark && !palette.isMonochrome ->
        palette.primaryAccent.copy(alpha = 0.35f)
      isScrolledDark -> Color(0xFF3F3F46)
      else -> palette.glassBorderBottom
    }
  val targetSelectedFg =
    when {
      isScrolledDark && palette.isDark && !palette.isMonochrome -> palette.primaryAccent
      isScrolledDark -> Color(0xFFFAFAFA)
      else -> palette.primaryAccent
    }
  val targetUnselectedFg =
    if (isScrolledDark) Color(0xFFB3B9CF) else palette.textSecondary
  val targetAddStart =
    when {
      palette.isMonochrome && isScrolledDark -> Color(0xFFFAFAFA)
      else -> palette.accentGradientStart
    }
  val targetAddEnd =
    when {
      palette.isMonochrome && isScrolledDark -> Color(0xFFFAFAFA)
      else -> palette.accentGradientEnd
    }
  val targetAddFg =
    when {
      palette.isMonochrome && isScrolledDark -> Color(0xFF09090B)
      else -> palette.onAccentGradient
    }

  val barBg by animateColorAsState(targetBarBg, colorSpec, label = "navbar_bg")
  val barBorder by animateColorAsState(targetBarBorder, colorSpec, label = "navbar_border")
  val activeBg by animateColorAsState(targetSelectedBg, colorSpec, label = "navbar_active_bg")
  val activeBorder by animateColorAsState(targetSelectedBorder, colorSpec, label = "navbar_active_border")
  val selectedFg by animateColorAsState(targetSelectedFg, colorSpec, label = "navbar_selected_fg")
  val unselectedFg by animateColorAsState(targetUnselectedFg, colorSpec, label = "navbar_unselected_fg")
  val addBgStart by animateColorAsState(targetAddStart, colorSpec, label = "navbar_add_bg_start")
  val addBgEnd by animateColorAsState(targetAddEnd, colorSpec, label = "navbar_add_bg_end")
  val addFg by animateColorAsState(targetAddFg, colorSpec, label = "navbar_add_fg")

  val barScale by
    animateFloatAsState(
      targetValue = if (isMinimized) 0.97f else 1f,
      animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
      label = "bottom_bar_scale",
    )
  val barElevation by
    animateDpAsState(
      targetValue = if (isScrolledDark) 12.dp else 4.dp,
      animationSpec = tween(animDuration),
      label = "bottom_bar_elevation",
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 18.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.widthIn(max = 420.dp)
          .fillMaxWidth()
          .height(60.dp)
          .graphicsLayer {
            scaleX = barScale
            scaleY = barScale
          }
          .shadow(
            elevation = barElevation,
            shape = barShape,
            ambientColor = Color.Black.copy(alpha = if (isScrolledDark) 0.45f else 0.14f),
            spotColor = Color.Black.copy(alpha = if (isScrolledDark) 0.45f else 0.14f),
          )
          .clip(barShape)
          .background(barBg)
          .border(1.dp, barBorder, barShape),
    ) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        // Left tabs: Home & Calendar with sliding indicator
        val leftTabs = listOf(MainNavTab.HOME, MainNavTab.CALENDAR)
        BoxWithConstraints(
          modifier = Modifier.weight(2f).height(46.dp),
        ) {
          val slotWidth = maxWidth / 2f
          val showLeftIndicator = selectedTab == MainNavTab.HOME || selectedTab == MainNavTab.CALENDAR
          val indicatorTargetX =
            when (selectedTab) {
              MainNavTab.HOME -> 0.dp
              MainNavTab.CALENDAR -> slotWidth
              MainNavTab.SETTINGS -> 0.dp
            }
          val indicatorX by
            animateDpAsState(
              targetValue = indicatorTargetX,
              animationSpec =
                if (perf.reducedMotion) tween(0)
                else spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
              label = "nav_pill_left",
            )
          if (showLeftIndicator) {
            Box(
              modifier =
                Modifier.offset { IntOffset(indicatorX.roundToPx(), 0) }
                  .width(slotWidth)
                  .height(46.dp)
                  .padding(2.dp)
                  .clip(itemShape)
                  .background(activeBg)
                  .border(1.dp, activeBorder, itemShape),
            )
          }

          Row(modifier = Modifier.fillMaxSize()) {
            leftTabs.forEach { tab ->
              BottomNavItem(
                icon = if (tab == MainNavTab.HOME) Icons.Rounded.Home else Icons.Rounded.CalendarMonth,
                label = if (tab == MainNavTab.HOME) strings.navHome else strings.navCalendar,
                selected = selectedTab == tab,
                selectedColor = selectedFg,
                unselectedColor = unselectedFg,
                itemShape = itemShape,
                onClick = { onSelectTab(tab) },
                modifier =
                  Modifier.weight(1f)
                    .height(46.dp)
                    .testTag(if (tab == MainNavTab.HOME) "nav_home" else "nav_calendar"),
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Center + Add menu button (Add one / Bulk add / Import contacts) with signature gradient
        Box {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(itemShape)
                .background(Brush.linearGradient(listOf(addBgStart, addBgEnd)))
                .clickable {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  if (onAddBulkClick != null || onImportContactsClick != null) {
                    addMenuExpanded = true
                  } else {
                    onAddClick()
                  }
                }
                .testTag("fab_add_reminder"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = strings.addReminder,
              tint = addFg,
              modifier = Modifier.size(22.dp),
            )
          }

          if (onAddBulkClick != null || onImportContactsClick != null) {
            DropdownMenu(
              expanded = addMenuExpanded,
              onDismissRequest = { addMenuExpanded = false },
              containerColor = palette.dialogSolidFallback,
              shape = RoundedCornerShape(RemindlyTokens.Radius.sm),
              border = BorderStroke(1.dp, palette.glassBorderBottom),
            ) {
              DropdownMenuItem(
                text = { Text(strings.addOne, color = palette.textPrimary) },
                leadingIcon = {
                  Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.primaryAccent)
                },
                onClick = {
                  addMenuExpanded = false
                  onAddClick()
                },
                modifier = Modifier.testTag("fab_menu_add_one"),
              )
              if (onAddBulkClick != null) {
                DropdownMenuItem(
                  text = { Text(strings.bulkAddTitle, color = palette.textPrimary) },
                  leadingIcon = {
                    Icon(Icons.Outlined.PlaylistAdd, contentDescription = null, tint = palette.primaryAccent)
                  },
                  onClick = {
                    addMenuExpanded = false
                    onAddBulkClick()
                  },
                  modifier = Modifier.testTag("fab_menu_bulk_add"),
                )
              }
              if (onImportContactsClick != null) {
                DropdownMenuItem(
                  text = { Text(strings.importFromContacts, color = palette.textPrimary) },
                  leadingIcon = {
                    Icon(Icons.Outlined.Contacts, contentDescription = null, tint = palette.primaryAccent)
                  },
                  onClick = {
                    addMenuExpanded = false
                    onImportContactsClick()
                  },
                  modifier = Modifier.testTag("fab_menu_import_contacts"),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Right tab: Settings
        Box(
          modifier = Modifier.weight(1f).height(46.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (selectedTab == MainNavTab.SETTINGS) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .padding(2.dp)
                  .clip(itemShape)
                  .background(activeBg)
                  .border(1.dp, activeBorder, itemShape),
            )
          }
          BottomNavItem(
            icon = Icons.Rounded.Settings,
            label = strings.navSettings,
            selected = selectedTab == MainNavTab.SETTINGS,
            selectedColor = selectedFg,
            unselectedColor = unselectedFg,
            itemShape = itemShape,
            onClick = { onSelectTab(MainNavTab.SETTINGS) },
            modifier = Modifier.fillMaxSize().testTag("nav_settings"),
          )
        }
      }
    }
  }
}

@Composable
private fun BottomNavItem(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  selectedColor: Color,
  unselectedColor: Color,
  itemShape: Shape,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val contentColor by
    animateColorAsState(
      targetValue = if (selected) selectedColor else unselectedColor,
      animationSpec = tween(180),
      label = "nav_item_color",
    )

  Column(
    modifier =
      modifier
        .clip(itemShape)
        .clickable {
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onClick()
        }
        .padding(horizontal = 4.dp, vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = contentColor,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelSmall.copy(
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        ),
      color = contentColor,
      maxLines = 1,
    )
  }
}

private data class Quadruple<A, B, C, D>(
  val first: A,
  val second: B,
  val third: C,
  val fourth: D,
)

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
  val t = fraction.coerceIn(0f, 1f)
  return Color(
    red = start.red + (end.red - start.red) * t,
    green = start.green + (end.green - start.green) * t,
    blue = start.blue + (end.blue - start.blue) * t,
    alpha = start.alpha + (end.alpha - start.alpha) * t,
  )
}
