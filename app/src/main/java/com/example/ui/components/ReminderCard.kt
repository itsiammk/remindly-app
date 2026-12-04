package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.tabular
import java.text.BreakIterator
import java.util.Locale
import kotlin.math.abs

private val DARK_AVATAR_PAIRS =
  listOf(
    Color(0x38A78BFA) to Color(0xFFE9D5FF),
    Color(0x38F472B6) to Color(0xFFFBCFE8),
    Color(0x3838BDF8) to Color(0xFFBAE6FD),
    Color(0x382DD4BF) to Color(0xFF99F6E4),
    Color(0x38FBBF24) to Color(0xFFFDE68A),
    Color(0x38818CF8) to Color(0xFFC7D2FE),
  )

private val LIGHT_AVATAR_PAIRS =
  listOf(
    Color(0xFFEDE9FE) to Color(0xFF5B21B6),
    Color(0xFFFCE7F3) to Color(0xFF9D174D),
    Color(0xFFE0F2FE) to Color(0xFF075985),
    Color(0xFFCCFBF1) to Color(0xFF115E59),
    Color(0xFFFEF3C7) to Color(0xFF92400E),
    Color(0xFFE0E7FF) to Color(0xFF3730A3),
  )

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

private fun avatarColorsFor(title: String, isDark: Boolean): Pair<Color, Color> {
  val pairs = if (isDark) DARK_AVATAR_PAIRS else LIGHT_AVATAR_PAIRS
  val idx = abs(title.trim().lowercase(Locale.ROOT).hashCode()) % pairs.size
  return pairs[idx]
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
  val daysLeft = RecurrenceCalculator.daysLeftLabel(reminder, nowMillis)
  val milestone = RecurrenceCalculator.milestoneLabel(reminder)

  val isToday = bucket == ReminderBucket.TODAY
  val isMissed = bucket == ReminderBucket.MISSED
  val isPaused = !reminder.isActive
  val isBirthday = reminder.category == ReminderCategory.BIRTHDAY
  val isWishEligible =
    reminder.category == ReminderCategory.BIRTHDAY ||
      reminder.category == ReminderCategory.ANNIVERSARY

  var menuExpanded by remember { mutableStateOf(false) }

  val dateDisplayText =
    buildString {
      append(occurrenceDate.formatCompactWithWeekday(referenceYear = todayYear))
      if (reminder.hasExplicitTime) {
        append(" • ")
        append(occurrenceTime.format12Hour())
      }
    }

  val daysRemainingText =
    when {
      isPaused -> strings.pausedBadge
      isMissed -> strings.missedBadge
      else -> daysLeft
    }

  val daysTextColor =
    when {
      isMissed -> palette.dangerColor
      isToday -> palette.primaryAccent
      else -> palette.textSecondary
    }

  val cardShape = RoundedCornerShape(16.dp)
  val pillShape = RoundedCornerShape(12.dp)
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
        else -> null
      },
    modifier =
      modifier
        .fillMaxWidth()
        .animateContentSize(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
        .alpha(if (isPaused) 0.62f else 1f)
        .clip(cardShape)
        .combinedClickable(
          onClick = onClick,
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPress()
          },
        )
        .testTag("reminder_card_${reminder.id}"),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left: Selection Check OR Initial Circle (Birthdays) OR Category Icon (Non-Birthdays)
      if (isSelectionMode) {
        Box(
          modifier = Modifier.size(38.dp),
          contentAlignment = Alignment.Center,
        ) {
          AnimatedCheckmark(checked = isSelected, size = 22.dp)
        }
      } else if (isBirthday) {
        val (avatarBg, avatarFg) = avatarColorsFor(reminder.title, palette.isDark)
        val initialText = remember(reminder.title) { extractAvatarGrapheme(reminder.title) }
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(avatarBg)
              .border(1.dp, avatarFg.copy(alpha = 0.25f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initialText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = avatarFg,
            maxLines = 1,
          )
        }
      } else {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(pillShape)
              .background(style.containerColor)
              .border(1.dp, style.contentColor.copy(alpha = 0.24f), pillShape),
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

      Spacer(modifier = Modifier.width(10.dp))

      // Middle: Full wrapped Name + single compact scannable detail block
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = reminder.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            softWrap = true,
            maxLines = Int.MAX_VALUE,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (reminder.repeatRule != RepeatRuleType.NONE) {
            Icon(
              imageVector = Icons.Rounded.Repeat,
              contentDescription = strings.repeatName(reminder.repeatRule),
              tint = palette.textSecondary,
              modifier = Modifier.size(13.dp),
            )
          }
        }

        // Compact metadata FlowRow: "Mon, 7 Dec • Turns 30 • In 46 days" (+ non-Birthday category tag if any)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text =
              buildString {
                append(dateDisplayText)
                if (milestone != null) {
                  append(" • ")
                  append(milestone)
                }
              },
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = palette.textSecondary,
            softWrap = true,
          )

          Text(
            text = "• $daysRemainingText",
            style =
              MaterialTheme.typography.bodySmall.tabular().copy(
                fontWeight = if (isToday || isMissed) FontWeight.SemiBold else FontWeight.Medium,
              ),
            color = daysTextColor,
            softWrap = true,
          )

          if (!isBirthday) {
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(8.dp))
                  .background(style.containerColor)
                  .padding(horizontal = 6.dp, vertical = 1.dp),
            ) {
              Text(
                text = strings.categoryName(reminder.category),
                style = MaterialTheme.typography.labelSmall,
                color = style.contentColor,
              )
            }
          }
        }
      }

      // Right action cluster: compact Send wish icon + spaced Wished/Done button + Overflow menu
      if (showActionsMenu && !isSelectionMode) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (isWishEligible && onSendWish != null) {
            IconButton(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSendWish()
              },
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .testTag("send_wish_${reminder.id}")
                  .semantics { contentDescription = "${strings.sendWish}: ${reminder.title}" },
            ) {
              Icon(
                imageVector = Icons.Outlined.CardGiftcard,
                contentDescription = strings.sendWish,
                tint = palette.primaryAccent,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          Box(
            modifier =
              Modifier.heightIn(min = 48.dp)
                .clip(pillShape)
                .clickable(
                  role = Role.Button,
                  onClickLabel = actionDoneLabel,
                  onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onMarkDone()
                  },
                )
                .padding(horizontal = 4.dp)
                .testTag("done_button_${reminder.id}")
                .semantics { contentDescription = "$actionDoneLabel ${reminder.title}" },
            contentAlignment = Alignment.Center,
          ) {
            Row(
              modifier =
                Modifier.clip(pillShape)
                  .background(palette.primarySoft)
                  .border(1.dp, palette.glassBorderBottom, pillShape)
                  .padding(horizontal = 8.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = palette.primaryAccent,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = actionDoneLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.primaryAccent,
                maxLines = 1,
              )
            }
          }

          Spacer(modifier = Modifier.width(2.dp))

          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier =
                Modifier.minimumInteractiveComponentSize()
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
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, palette.glassBorderBottom),
            ) {
              DropdownMenuItem(
                text = { Text(strings.edit, color = palette.textPrimary) },
                leadingIcon = {
                  Icon(Icons.Outlined.Edit, contentDescription = null, tint = palette.textSecondary)
                },
                onClick = {
                  menuExpanded = false
                  onClick()
                },
              )
              if (isWishEligible && onSendWish != null) {
                DropdownMenuItem(
                  text = { Text(strings.sendWish, color = palette.textPrimary) },
                  leadingIcon = {
                    Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = palette.primaryAccent)
                  },
                  onClick = {
                    menuExpanded = false
                    onSendWish()
                  },
                )
              }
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
              DropdownMenuItem(
                text = {
                  Text(
                    strings.delete,
                    color = palette.dangerColor,
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = palette.dangerColor,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onDelete()
                },
              )
            }
          }
        }
      }
    }
  }
}
