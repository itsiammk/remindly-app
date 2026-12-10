package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.DeliveryChannel
import com.example.domain.model.OffsetType
import com.example.domain.model.ReminderOffset
import com.example.domain.model.UserPreferences
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.domain.time.OffsetCalculator
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AnimatedCheckmark
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.tabular

fun buildChecklistFromPreferences(
  prefs: UserPreferences,
  includeAtTime: Boolean = true,
): List<ReminderOffset> =
  ReminderOffset.defaultOffsets(
    channel = prefs.defaultDeliveryChannel,
    includeAtTime = includeAtTime,
    include1DayBefore = prefs.defaultInclude1DayBefore,
    include4HoursBefore = prefs.defaultInclude4HoursBefore,
    include5MinutesBefore = prefs.defaultInclude5MinutesBefore,
    includeFallback8Am = prefs.defaultIncludeFallback8Am,
  )

fun ensureStandardChecklistPresent(
  existing: List<ReminderOffset>,
  defaultChannel: DeliveryChannel = DeliveryChannel.NOTIFICATION,
): List<ReminderOffset> {
  val deduplicatedExisting = OffsetCalculator.deduplicateOffsets(existing)
  val channel = deduplicatedExisting.firstOrNull()?.deliveryChannel ?: defaultChannel
  val result = deduplicatedExisting.toMutableList()
  if (result.none { it.isPresetAtTime() }) {
    result.add(
      0,
      ReminderOffset(
        offsetType = OffsetType.MINUTES_BEFORE,
        offsetValue = 0,
        deliveryChannel = channel,
        isEnabled = false,
      ),
    )
  }
  if (result.none { it.isPreset1DayBefore() }) {
    result.add(
      ReminderOffset(
        offsetType = OffsetType.DAYS_BEFORE,
        offsetValue = 1,
        deliveryChannel = channel,
        isEnabled = false,
      )
    )
  }
  if (result.none { it.isPreset4HoursBefore() }) {
    result.add(
      ReminderOffset(
        offsetType = OffsetType.HOURS_BEFORE,
        offsetValue = 4,
        deliveryChannel = channel,
        isEnabled = false,
      )
    )
  }
  if (result.none { it.isPreset5MinutesBefore() }) {
    result.add(
      ReminderOffset(
        offsetType = OffsetType.MINUTES_BEFORE,
        offsetValue = 5,
        deliveryChannel = channel,
        isEnabled = false,
      )
    )
  }
  if (result.none { it.isFallback8Am() }) {
    result.add(
      ReminderOffset(
        offsetType = OffsetType.FALLBACK_8AM,
        offsetValue = 0,
        deliveryChannel = channel,
        isEnabled = false,
      )
    )
  }
  return OffsetCalculator.deduplicateOffsets(result)
}

fun summarizeOffsets(offsets: List<ReminderOffset>): String {
  val enabled = offsets.filter { it.isEnabled }
  if (enabled.isEmpty()) return "No alerts enabled"
  return enabled.joinToString(" • ") { off ->
    when {
      off.isPresetAtTime() -> "On the day"
      off.isPreset1DayBefore() -> "1d before"
      off.isPreset4HoursBefore() -> "4h before"
      off.isPreset5MinutesBefore() -> "5m before"
      off.isFallback8Am() -> "8 AM fallback"
      off.offsetType == OffsetType.DAYS_BEFORE -> "${off.offsetValue}d before"
      off.offsetType == OffsetType.HOURS_BEFORE -> "${off.offsetValue}h before"
      off.offsetType == OffsetType.MINUTES_BEFORE -> "${off.offsetValue}m before"
      else -> "Custom"
    }
  }
}

@Composable
fun WhenToRemindYouEditor(
  offsets: List<ReminderOffset>,
  effectiveTime: IstTime?,
  defaultDate: IstDate,
  defaultChannel: DeliveryChannel,
  onOffsetsChanged: (List<ReminderOffset>) -> Unit,
  modifier: Modifier = Modifier,
  sectionTitle: String = "WHEN TO REMIND YOU",
  testTagPrefix: String = "offset",
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  var showCustomOffsetDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = sectionTitle,
        style = MaterialTheme.typography.titleSmall,
        color = palette.textSecondary,
      )
      TextButton(
        onClick = { showCustomOffsetDialog = true },
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("add_custom_${testTagPrefix}_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          tint = palette.primaryAccent,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.size(4.dp))
        Text("Add custom", color = palette.primaryAccent)
      }
    }

    GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(16.dp)) {
      Column(modifier = Modifier.fillMaxWidth()) {
        offsets.forEachIndexed { index, offset ->
          val isCustom = offset.isCustomOffset()
          val label = OffsetCalculator.labelFor(offset, effectiveTime)
          val isAlarm = offset.deliveryChannel == DeliveryChannel.ALARM

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable {
                  val list = offsets.toMutableList()
                  list[index] = offset.copy(isEnabled = !offset.isEnabled)
                  onOffsetsChanged(list)
                }
                .minimumInteractiveComponentSize()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
                .testTag("${testTagPrefix}_row_$index"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AnimatedCheckmark(
              checked = offset.isEnabled,
              size = 22.dp,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
              Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color =
                  if (offset.isEnabled) palette.textPrimary
                  else palette.textSecondary,
              )
              if (offset.isFallback8Am()) {
                Text(
                  text = "Only fires if no earlier alert ran",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }

            IconButton(
              onClick = {
                val list = offsets.toMutableList()
                val nextChannel =
                  if (isAlarm) DeliveryChannel.NOTIFICATION else DeliveryChannel.ALARM
                list[index] = offset.copy(deliveryChannel = nextChannel)
                onOffsetsChanged(list)
              },
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .testTag("${testTagPrefix}_channel_toggle_$index"),
            ) {
              Icon(
                imageVector =
                  if (isAlarm) Icons.Outlined.Alarm
                  else Icons.Outlined.NotificationsNone,
                contentDescription =
                  if (isAlarm) strings.alarmLabel else strings.notifyLabel,
                tint = if (isAlarm) palette.primaryAccent else palette.textSecondary,
                modifier = Modifier.size(20.dp),
              )
            }

            if (isCustom) {
              IconButton(
                onClick = {
                  val list = offsets.toMutableList()
                  list.removeAt(index)
                  onOffsetsChanged(list)
                },
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_remove_$index"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Remove custom alert",
                  tint = palette.textSecondary,
                  modifier = Modifier.size(17.dp),
                )
              }
            }
          }
          if (index < offsets.lastIndex) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 16.dp)
                  .height(1.dp)
                  .background(palette.glassBorderBottom)
            )
          }
        }
      }
    }
  }

  if (showCustomOffsetDialog) {
    AddCustomOffsetDialog(
      defaultDate = defaultDate,
      defaultChannel = defaultChannel,
      onAddRelative = { type, value, channel ->
        val cleanValue = value.coerceAtLeast(1)
        val newOffset =
          ReminderOffset(
            offsetType = type,
            offsetValue = cleanValue,
            deliveryChannel = channel,
            isEnabled = true,
          )
        onOffsetsChanged(OffsetCalculator.deduplicateOffsets(offsets + newOffset))
        showCustomOffsetDialog = false
      },
      onAddExact = { date, time, channel ->
        val exactMillis = date.toEpochMillis(time.hour, time.minute)
        val newOffset =
          ReminderOffset(
            offsetType = OffsetType.EXACT_DATE_TIME,
            offsetValue = 0,
            exactEpochMillis = exactMillis,
            deliveryChannel = channel,
            isEnabled = true,
          )
        onOffsetsChanged(OffsetCalculator.deduplicateOffsets(offsets + newOffset))
        showCustomOffsetDialog = false
      },
      onDismiss = { showCustomOffsetDialog = false },
    )
  }
}

@Composable
fun AddCustomOffsetDialog(
  defaultDate: IstDate,
  defaultChannel: DeliveryChannel,
  onAddRelative: (OffsetType, Int, DeliveryChannel) -> Unit,
  onAddExact: (IstDate, IstTime, DeliveryChannel) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  var isExactMode by remember { mutableStateOf(false) }
  var relativeAmountText by remember { mutableStateOf("30") }
  var relativeUnit by remember { mutableStateOf(OffsetType.MINUTES_BEFORE) }
  var exactDate by remember { mutableStateOf(defaultDate) }
  var exactTime by remember { mutableStateOf(IstTime(9, 0)) }
  var channel by remember { mutableStateOf(defaultChannel) }

  var pickExactDate by remember { mutableStateOf(false) }
  var pickExactTime by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    GlassSurface(
      level = GlassLevel.DIALOG,
      shape = RoundedCornerShape(24.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Add custom reminder",
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f))
              .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(12.dp))
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          listOf(false to "Before", true to "Exact date").forEach { (exact, title) ->
            val selected = isExactMode == exact
            Box(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (selected) palette.primaryAccent else Color.Transparent)
                  .clickable { isExactMode = exact }
                  .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) palette.onPrimaryAccent else palette.textPrimary,
              )
            }
          }
        }

        AnimatedContent(
          targetState = isExactMode,
          transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
          label = "custom_offset_mode",
        ) { exactMode ->
          if (!exactMode) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(12.dp)) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                  Text(
                    text = "AMOUNT",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                  )
                  BasicTextField(
                    value = relativeAmountText,
                    onValueChange = { input ->
                      relativeAmountText = input.filter { it.isDigit() }.take(4)
                    },
                    singleLine = true,
                    textStyle =
                      MaterialTheme.typography.titleLarge.tabular().copy(color = palette.textPrimary),
                    cursorBrush = SolidColor(palette.primaryAccent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier =
                      Modifier.fillMaxWidth().padding(top = 4.dp).testTag("custom_offset_amount"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                listOf(
                  OffsetType.MINUTES_BEFORE to "Minutes",
                  OffsetType.HOURS_BEFORE to "Hours",
                  OffsetType.DAYS_BEFORE to "Days",
                ).forEach { (unitType, label) ->
                  val selected = relativeUnit == unitType
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                          if (selected) palette.primaryAccent.copy(alpha = 0.18f)
                          else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.10f else 0.50f)
                        )
                        .border(
                          1.dp,
                          if (selected) palette.primaryAccent else palette.glassBorderBottom,
                          RoundedCornerShape(12.dp),
                        )
                        .clickable { relativeUnit = unitType }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) palette.primaryAccent else palette.textPrimary,
                    )
                  }
                }
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              GlassPillButton(
                text = "Date: ${exactDate.formatShort()}",
                isPrimary = false,
                onClick = { pickExactDate = true },
                modifier = Modifier.fillMaxWidth(),
              )
              GlassPillButton(
                text = "Time: ${exactTime.format12Hour()}",
                isPrimary = false,
                onClick = { pickExactTime = true },
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f))
              .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(12.dp))
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          listOf(
            DeliveryChannel.NOTIFICATION to "Notify",
            DeliveryChannel.ALARM to "Alarm",
          ).forEach { (ch, label) ->
            val selected = channel == ch
            Box(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (selected) palette.primaryAccent else Color.Transparent)
                  .clickable { channel = ch }
                  .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) palette.onPrimaryAccent else palette.textPrimary,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GlassPillButton(
            text = "Cancel",
            isPrimary = false,
            onClick = onDismiss,
            modifier = Modifier.weight(1f),
          )
          GlassPillButton(
            text = "Add",
            isPrimary = true,
            onClick = {
              if (isExactMode) {
                onAddExact(exactDate, exactTime, channel)
              } else {
                val amount = relativeAmountText.toIntOrNull()?.coerceAtLeast(1) ?: 10
                onAddRelative(relativeUnit, amount, channel)
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (pickExactDate) {
    IstDatePickerDialog(
      initialDate = exactDate,
      onDateSelected = { exactDate = it },
      onDismiss = { pickExactDate = false },
    )
  }

  if (pickExactTime) {
    IstTimePickerDialog(
      initialTime = exactTime,
      onTimeSelected = { exactTime = it },
      onDismiss = { pickExactTime = false },
    )
  }
}
