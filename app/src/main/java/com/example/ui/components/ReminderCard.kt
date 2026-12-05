package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderBucket
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.domain.time.RecurrenceCalculator
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AnimatedCheckmark
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import com.example.ui.theme.tabular
import java.text.BreakIterator
import java.util.Locale
import kotlin.math.abs

/**
 * Extracts the first visual grapheme cluster so Hindi / Devanagari names keep vowel matras intact
 * (e.g., "प्रिया" -> "प्रि", "राहुल" -> "रा", "Priya" -> "P").
 */
fun extractAvatarGrapheme(title: String): String {
  val trimmed = title.trim()
  if (trimmed.isEmpty()) return "?"
  val iterator = BreakIterator.getCharacterInstance(Locale.forLanguageTag("hi-IN"))
  iterator.setText(trimmed)
  val start = iterator.first()
  var end = iterator.next()
  while (end != BreakIterator.DONE && end > start && end < trimmed.length && trimmed[end - 1] == '\u094D') {
    val nextBoundary = iterator.next()
    if (nextBoundary == BreakIterator.DONE) break
    end = nextBoundary
  }
  val grapheme = if (end != BreakIterator.DONE && end > start) trimmed.substring(start, end) else trimmed.take(1)
  return grapheme.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase(Locale.ROOT) else ch.toString() }
}

fun avatarColorsFor(title: String, isDark: Boolean): Pair<Color, Color> {
  val pairs =
    if (isDark) RemindlyTokens.ColorTokens.DarkAvatarPairs
    else RemindlyTokens.ColorTokens.LightAvatarPairs
  val idx = abs(title.trim().lowercase(Locale.ROOT).hashCode()) % pairs.size
  return pairs[idx]
}

@Composable
fun ReminderAvatar(
  title: String,
  category: ReminderCategory,
  isWished: Boolean,
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
  wishedBadgeTestTag: String? = null,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  if (category == ReminderCategory.BIRTHDAY) {
    val (avatarBg, avatarFg) = avatarColorsFor(title, palette.isDark)
    val initialText = remember(title) { extractAvatarGrapheme(title) }
    Box(modifier = modifier.size(size)) {
      Box(
        modifier =
          Modifier
            .size(size)
            .clip(CircleShape)
            .background(avatarBg)
            .border(1.dp, avatarFg.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = initialText,
          style =
            if (size >= 38.dp) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = avatarFg,
          maxLines = 1,
        )
      }
      if (isWished) {
        Box(
          modifier =
            Modifier
              .size(16.dp)
              .align(Alignment.BottomEnd)
              .clip(CircleShape)
              .background(palette.successColor)
              .border(1.5.dp, palette.surfaceElevated, CircleShape)
              .then(if (wishedBadgeTestTag != null) Modifier.testTag(wishedBadgeTestTag) else Modifier),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = strings.wished,
            tint = Color.Black,
            modifier = Modifier.size(10.dp),
          )
        }
      }
    }
  } else {
    val style = categoryStyle(category)
    val pillShape = RoundedCornerShape(RemindlyTokens.Radius.chip)
    Box(
      modifier =
        modifier
          .size(size)
          .clip(pillShape)
          .background(style.containerColor)
          .border(1.dp, style.contentColor.copy(alpha = 0.25f), pillShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = style.icon,
        contentDescription = strings.categoryName(category),
        tint = style.contentColor,
        modifier = Modifier.size((size * 0.45f).coerceAtLeast(16.dp)),
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderCard(
  reminder: Reminder,
  bucket: ReminderBucket,
  nowMillis: Long,
  onClick: () -> Unit,
  onMarkDone: () -> Unit,
  onTogglePause: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
  showActionsMenu: Boolean = true,
  isSelectionMode: Boolean = false,
  isSelected: Boolean = false,
  onLongPress: () -> Unit = {},
  onSkipOccurrence: () -> Unit = {},
  onMoveOccurrence: () -> Unit = {},
  onSendWish: (() -> Unit)? = null,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val haptic = LocalHapticFeedback.current
  val style = categoryStyle(reminder.category)

  val todayYear = remember(nowMillis) { IstDate.today(nowMillis).year }
  val occurrenceDate = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis)
  val occurrenceTime = IstTime.fromEpochMillis(reminder.nextOccurrenceEpochMillis)
  val pillLabel = RecurrenceCalculator.compactDaysPillLabel(reminder, nowMillis)
  val milestone = RecurrenceCalculator.milestoneLabel(reminder)

  val isToday = bucket == ReminderBucket.TODAY
  val isMissed = bucket == ReminderBucket.MISSED
  val isPaused = !reminder.isActive
  val isBirthday = reminder.category == ReminderCategory.BIRTHDAY
  val isWishEligible =
    reminder.category == ReminderCategory.BIRTHDAY ||
      reminder.category == ReminderCategory.ANNIVERSARY
  val isWishedCurrentYear = RecurrenceCalculator.isWishedForCurrentOccurrence(reminder)

  var expanded by remember(reminder.id) { mutableStateOf(false) }
  var menuExpanded by remember { mutableStateOf(false) }

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) RemindlyTokens.Motion.PRESS_SCALE else 1f,
    animationSpec = tween(durationMillis = RemindlyTokens.Motion.PRESS_DURATION_MS),
    label = "rowPressScale",
  )

  val dateText = occurrenceDate.formatCompactWithWeekday(referenceYear = todayYear)
  val showNonYearlyRepeatIcon =
    reminder.repeatRule != RepeatRuleType.NONE && reminder.repeatRule != RepeatRuleType.YEARLY

  val rightPillText =
    when {
      isPaused -> strings.pausedBadge
      isMissed -> strings.missedBadge
      else -> pillLabel
    }

  val rightPillBg =
    when {
      isMissed -> palette.dangerColor.copy(alpha = 0.16f)
      isToday -> palette.primarySoft
      isPaused -> palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.10f else 0.35f)
      else -> palette.primaryAccent.copy(alpha = if (palette.isDark) 0.10f else 0.08f)
    }

  val rightPillTextColor =
    when {
      isMissed -> palette.dangerColor
      isToday -> palette.primaryAccent
      isPaused -> palette.textSecondary
      else -> palette.textSecondary
    }

  val cardShape = RoundedCornerShape(RemindlyTokens.Radius.card)
  val pillShape = RoundedCornerShape(RemindlyTokens.Radius.chip)
  val actionDoneLabel = if (isWishEligible) strings.wished else strings.done

  GlassSurface(
    level = GlassLevel.CARD,
    shape = cardShape,
    tintOverlay =
      when {
        isSelected -> palette.primaryAccent
        isMissed -> palette.dangerColor
        isToday -> palette.primaryAccent
        else -> null
      },
    accentBorder =
      when {
        isSelected -> palette.primaryAccent
        isMissed -> palette.dangerColor.copy(alpha = 0.45f)
        isToday -> palette.primaryAccent.copy(alpha = 0.42f)
        expanded -> palette.primaryAccent.copy(alpha = 0.30f)
        else -> null
      },
    modifier =
      modifier
        .fillMaxWidth()
        .scale(pressScale)
        .animateContentSize(tween(durationMillis = RemindlyTokens.Motion.EXPAND_DURATION_MS))
        .alpha(if (isPaused) 0.65f else 1f)
        .clip(cardShape)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = {
            if (isSelectionMode || !showActionsMenu) {
              onClick()
            } else {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              expanded = !expanded
            }
          },
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPress()
          },
        )
        .testTag("reminder_card_${reminder.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Primary 1-job Row: Avatar | Name (wraps) + "Mon, 7 Dec" | Right Days Pill
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(min = RemindlyTokens.Spacing.minTouchTarget + 8.dp)
            .padding(
              horizontal = RemindlyTokens.Spacing.md,
              vertical = RemindlyTokens.Spacing.sm,
            ),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isSelectionMode) {
          Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center,
          ) {
            AnimatedCheckmark(checked = isSelected, size = 22.dp)
          }
        } else if (isBirthday) {
          val (avatarBg, avatarFg) = avatarColorsFor(reminder.title, palette.isDark)
          val initialText = remember(reminder.title) { extractAvatarGrapheme(reminder.title) }
          Box(modifier = Modifier.size(40.dp)) {
            Box(
              modifier =
                Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(avatarBg)
                  .border(1.dp, avatarFg.copy(alpha = 0.28f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = initialText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = avatarFg,
                maxLines = 1,
              )
            }
            if (isWishedCurrentYear) {
              Box(
                modifier =
                  Modifier
                    .size(16.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(palette.successColor)
                    .border(1.5.dp, palette.surfaceElevated, CircleShape)
                    .testTag("wished_badge_${reminder.id}"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = strings.wished,
                  tint = Color.Black,
                  modifier = Modifier.size(10.dp),
                )
              }
            }
          }
        } else {
          Box(
            modifier =
              Modifier
                .size(40.dp)
                .clip(pillShape)
                .background(style.containerColor)
                .border(1.dp, style.contentColor.copy(alpha = 0.25f), pillShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = style.icon,
              contentDescription = strings.categoryName(reminder.category),
              tint = style.contentColor,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Spacer(modifier = Modifier.width(RemindlyTokens.Spacing.md))

        // Middle: Wrapping Name + compact "Mon, 7 Dec" (+ subtle non-yearly repeat icon only)
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = reminder.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            softWrap = true,
            maxLines = Int.MAX_VALUE,
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = dateText,
              style = MaterialTheme.typography.bodySmall.tabular(),
              color = palette.textSecondary,
              maxLines = 1,
            )
            if (showNonYearlyRepeatIcon) {
              Icon(
                imageVector = Icons.Rounded.Repeat,
                contentDescription = strings.repeatName(reminder.repeatRule),
                tint = palette.textSecondary,
                modifier = Modifier.size(13.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(RemindlyTokens.Spacing.sm))

        // Right-aligned days-left pill
        Box(
          modifier =
            Modifier
              .clip(pillShape)
              .background(rightPillBg)
              .border(1.dp, rightPillTextColor.copy(alpha = 0.22f), pillShape)
              .padding(horizontal = 10.dp, vertical = 5.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = rightPillText,
            style =
              MaterialTheme.typography.labelMedium.tabular().copy(
                fontWeight = if (isToday || isMissed) FontWeight.Bold else FontWeight.SemiBold,
              ),
            color = rightPillTextColor,
            maxLines = 1,
          )
        }
      }

      // Inline expanded actions (<200ms)
      AnimatedVisibility(
        visible = expanded && showActionsMenu && !isSelectionMode,
        enter =
          fadeIn(tween(RemindlyTokens.Motion.EXPAND_DURATION_MS)) +
            expandVertically(tween(RemindlyTokens.Motion.EXPAND_DURATION_MS)),
        exit =
          fadeOut(tween(RemindlyTokens.Motion.PRESS_DURATION_MS)) +
            shrinkVertically(tween(RemindlyTokens.Motion.PRESS_DURATION_MS)),
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(
                start = RemindlyTokens.Spacing.md,
                end = RemindlyTokens.Spacing.md,
                bottom = RemindlyTokens.Spacing.md,
              ),
          verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
        ) {
          HorizontalDivider(color = palette.glassBorderBottom)

          // Rich details shown only when expanded
          val detailParts =
            buildList {
              if (milestone != null) add(milestone)
              if (reminder.hasExplicitTime) add(occurrenceTime.format12Hour())
              if (!isBirthday) add(strings.categoryName(reminder.category))
              if (reminder.note.isNotBlank()) add(reminder.note.trim())
            }
          if (detailParts.isNotEmpty()) {
            Text(
              text = detailParts.joinToString(" • "),
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
              modifier = Modifier.padding(horizontal = RemindlyTokens.Spacing.xs),
            )
          }

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
          ) {
            if (isWishEligible && onSendWish != null) {
              InlineActionPill(
                text = strings.sendWish,
                icon = Icons.Outlined.CardGiftcard,
                tint = palette.primaryAccent,
                background = palette.primarySoft,
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSendWish()
                },
                testTagName = "send_wish_${reminder.id}",
              )
            }

            InlineActionPill(
              text = if (isWishedCurrentYear) "${actionDoneLabel} ✓" else actionDoneLabel,
              icon = Icons.Rounded.Check,
              tint = if (isWishedCurrentYear) palette.successColor else palette.textPrimary,
              background =
                if (isWishedCurrentYear) palette.successColor.copy(alpha = 0.16f)
                else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f),
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onMarkDone()
              },
              testTagName = "done_button_${reminder.id}",
            )

            InlineActionPill(
              text = strings.edit,
              icon = Icons.Outlined.Edit,
              tint = palette.textPrimary,
              background = palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f),
              onClick = {
                expanded = false
                onClick()
              },
              testTagName = "edit_button_${reminder.id}",
            )

            InlineActionPill(
              text = strings.delete,
              icon = Icons.Outlined.DeleteOutline,
              tint = palette.dangerColor,
              background = palette.dangerColor.copy(alpha = 0.12f),
              onClick = {
                expanded = false
                onDelete()
              },
              testTagName = "delete_button_${reminder.id}",
            )

            Box {
              IconButton(
                onClick = { menuExpanded = true },
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("more_button_${reminder.id}")
                    .semantics { contentDescription = "More actions for ${reminder.title}" },
              ) {
                Icon(
                  imageVector = Icons.Rounded.MoreVert,
                  contentDescription = null,
                  tint = palette.textSecondary,
                  modifier = Modifier.size(18.dp),
                )
              }

              DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = palette.dialogSolidFallback,
                shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
                border = BorderStroke(1.dp, palette.glassBorderBottom),
              ) {
                if (reminder.repeatRule != RepeatRuleType.NONE) {
                  DropdownMenuItem(
                    text = { Text(strings.skipOccurrence, color = palette.textPrimary) },
                    leadingIcon = {
                      Icon(Icons.Outlined.SkipNext, contentDescription = null, tint = palette.textSecondary)
                    },
                    onClick = {
                      menuExpanded = false
                      onSkipOccurrence()
                    },
                  )
                  DropdownMenuItem(
                    text = { Text(strings.moveOccurrence, color = palette.textPrimary) },
                    leadingIcon = {
                      Icon(Icons.Outlined.EditCalendar, contentDescription = null, tint = palette.textSecondary)
                    },
                    onClick = {
                      menuExpanded = false
                      onMoveOccurrence()
                    },
                  )
                }
                DropdownMenuItem(
                  text = {
                    Text(
                      if (reminder.isActive) strings.pause else strings.resume,
                      color = palette.textPrimary,
                    )
                  },
                  leadingIcon = {
                    Icon(
                      imageVector =
                        if (reminder.isActive) Icons.Outlined.PauseCircle
                        else Icons.Outlined.PlayCircle,
                      contentDescription = null,
                      tint = palette.textSecondary,
                    )
                  },
                  onClick = {
                    menuExpanded = false
                    onTogglePause()
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InlineActionPill(
  text: String,
  icon: ImageVector,
  tint: Color,
  background: Color,
  onClick: () -> Unit,
  testTagName: String,
) {
  val palette = LocalRemindlyPalette.current
  val pillShape = RoundedCornerShape(RemindlyTokens.Radius.chip)
  Box(
    modifier =
      Modifier
        .heightIn(min = RemindlyTokens.Spacing.minTouchTarget)
        .clip(pillShape)
        .clickable(
          role = Role.Button,
          onClickLabel = text,
          onClick = onClick,
        )
        .testTag(testTagName),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier
          .clip(pillShape)
          .background(background)
          .border(1.dp, palette.glassBorderBottom, pillShape)
          .padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = tint,
        maxLines = 1,
      )
    }
  }
}
