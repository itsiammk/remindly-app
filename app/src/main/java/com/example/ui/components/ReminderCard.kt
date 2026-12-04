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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MoreVert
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.DeliveryChannel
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

  val occurrenceDate = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis)
  val occurrenceTime = IstTime.fromEpochMillis(reminder.nextOccurrenceEpochMillis)
  val daysLeft = RecurrenceCalculator.daysLeftLabel(reminder, nowMillis)
  val milestone = RecurrenceCalculator.milestoneLabel(reminder)
  val repeatText = RecurrenceCalculator.repeatSummary(reminder)

  val isToday = bucket == ReminderBucket.TODAY
  val isMissed = bucket == ReminderBucket.MISSED
  val isPaused = !reminder.isActive
  val isWishEligible =
    reminder.category == ReminderCategory.BIRTHDAY ||
      reminder.category == ReminderCategory.ANNIVERSARY

  var menuExpanded by remember { mutableStateOf(false) }

  val dateDisplayText =
    buildString {
      append(occurrenceDate.formatShort())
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

  val daysBg =
    when {
      isMissed -> palette.dangerColor.copy(alpha = 0.16f)
      isToday -> palette.primaryAccent.copy(alpha = 0.16f)
      else -> palette.primarySoft
    }
  val daysFg =
    when {
      isMissed -> palette.dangerColor
      isToday -> palette.primaryAccent
      else -> palette.textSecondary
    }

  val cardShape = RoundedCornerShape(10.dp)
  val iconTileShape = RoundedCornerShape(8.dp)
  val badgeShape = RoundedCornerShape(6.dp)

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
        .alpha(if (isPaused) 0.58f else 1f)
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
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 14.dp, top = 13.dp, bottom = 13.dp, end = 6.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top row: Category icon / check + FULL wrapped Name (zero truncation) + Done & Overflow menu
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        if (isSelectionMode) {
          Box(
            modifier = Modifier.padding(top = 2.dp).size(38.dp),
            contentAlignment = Alignment.Center,
          ) {
            AnimatedCheckmark(checked = isSelected, size = 22.dp)
          }
        } else {
          Box(
            modifier =
              Modifier.padding(top = 2.dp)
                .size(38.dp)
                .clip(iconTileShape)
                .background(style.containerColor)
                .border(1.dp, style.contentColor.copy(alpha = 0.20f), iconTileShape),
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

        Spacer(modifier = Modifier.width(12.dp))

        Column(
          modifier = Modifier.weight(1f).padding(top = 1.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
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
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.CalendarToday,
              contentDescription = null,
              tint = palette.textSecondary.copy(alpha = 0.78f),
              modifier = Modifier.size(12.5.dp),
            )
            Text(
              text = dateDisplayText,
              style = MaterialTheme.typography.bodySmall.tabular(),
              color = palette.textSecondary.copy(alpha = 0.90f),
              softWrap = true,
              maxLines = Int.MAX_VALUE,
            )
          }
        }

        if (showActionsMenu && !isSelectionMode) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onMarkDone()
              },
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .testTag("done_button_${reminder.id}")
                  .semantics { contentDescription = "Mark ${reminder.title} done" },
            ) {
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(badgeShape)
                    .background(palette.primarySoft)
                    .border(1.dp, palette.glassBorderBottom, badgeShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = palette.primaryAccent,
                  modifier = Modifier.size(15.dp),
                )
              }
            }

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
                  tint = palette.textSecondary.copy(alpha = 0.72f),
                  modifier = Modifier.size(18.dp),
                )
              }

              DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = palette.dialogSolidFallback,
                shape = RoundedCornerShape(8.dp),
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

      // Details FlowRow: wraps cleanly at ANY font size — never hides or truncates days left, age, tag, or Send wish
      FlowRow(
        modifier = Modifier.fillMaxWidth().padding(start = 50.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        // Days remaining badge
        CardDetailPill(
          text = daysRemainingText,
          fg = daysFg,
          bg = daysBg,
          bold = isToday || isMissed,
        )

        // Age turning / milestone badge (if yearKnown)
        if (milestone != null) {
          CardDetailPill(
            text = milestone,
            fg = palette.primaryAccent,
            bg = palette.primarySoft,
            bold = true,
          )
        }

        // Category tag badge
        CardDetailPill(
          text = strings.categoryName(reminder.category),
          fg = style.contentColor,
          bg = style.containerColor,
        )

        // Repeat + Alert indicator badge
        if (reminder.repeatRule != RepeatRuleType.NONE) {
          CardDetailPill(
            text = repeatText,
            icon =
              if (reminder.primaryDeliveryChannel() == DeliveryChannel.ALARM)
                Icons.Outlined.Alarm
              else Icons.Outlined.NotificationsNone,
            fg = palette.textSecondary,
            bg = palette.primarySoft.copy(alpha = 0.7f),
          )
        }

        // Quick "Send wish" button on Birthdays & Anniversaries
        if (showActionsMenu && !isSelectionMode && isWishEligible && onSendWish != null) {
          Box(
            modifier =
              Modifier.clip(badgeShape)
                .background(palette.primarySoft)
                .border(1.dp, palette.primaryAccent.copy(alpha = 0.35f), badgeShape)
                .clickable(onClick = onSendWish)
                .padding(horizontal = 9.dp, vertical = 4.dp)
                .testTag("send_wish_${reminder.id}"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.CardGiftcard,
                contentDescription = null,
                tint = palette.primaryAccent,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = strings.sendWish,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.primaryAccent,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CardDetailPill(
  text: String,
  fg: Color,
  bg: Color,
  bold: Boolean = false,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
  val palette = LocalRemindlyPalette.current
  val badgeShape = RoundedCornerShape(6.dp)
  Box(
    modifier =
      Modifier.clip(badgeShape)
        .background(bg)
        .border(1.dp, palette.glassBorderBottom.copy(alpha = 0.7f), badgeShape)
        .padding(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = fg.copy(alpha = 0.85f),
          modifier = Modifier.size(12.dp),
        )
      }
      Text(
        text = text,
        style =
          MaterialTheme.typography.labelSmall.tabular().copy(
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium,
          ),
        color = fg,
        softWrap = true,
      )
    }
  }
}
