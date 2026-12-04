package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.DeliveryChannel
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.time.BulkLineAnalysis
import com.example.domain.time.BulkLineOutcome
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.domain.time.RecurrenceCalculator
import com.example.ui.components.IstDatePickerDialog
import com.example.ui.components.IstTimePickerDialog
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryLabel
import com.example.ui.components.categoryStyle
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.tabular
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BulkReminderSheetContent(
  viewModel: BulkReminderViewModel,
  onSaved: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  var showBatchDatePicker by remember { mutableStateOf(false) }
  var showBatchTimePicker by remember { mutableStateOf(false) }
  var showDefaultsEditor by remember { mutableStateOf(false) }
  var rowDatePickerTarget by remember { mutableStateOf<BulkRowDraft?>(null) }
  var rowTimePickerTarget by remember { mutableStateOf<BulkRowDraft?>(null) }
  var savedCountConfirmation by remember { mutableStateOf<Int?>(null) }

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        is BulkEvent.Saved -> {
          savedCountConfirmation = event.count
          delay(220)
          onSaved(event.count)
        }
      }
    }
  }

  val nowMillis = remember { System.currentTimeMillis() }

  Column(modifier = modifier.fillMaxWidth()) {
    if (state.isLoading) {
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = palette.primaryAccent)
      }
    } else {
      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .animateContentSize(spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Super clean header row: Quick list / Row builder + Ready badge
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(8.dp),
          ) {
            Row(
              modifier = Modifier.padding(3.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              BulkEntryMode.entries.forEach { entryMode ->
                val selected = state.mode == entryMode
                val label =
                  if (entryMode == BulkEntryMode.QUICK_LIST) strings.bulkQuickListTab
                  else strings.bulkCardBuilderTab
                val segBg by
                  animateColorAsState(
                    targetValue =
                      if (selected) palette.primaryAccent else palette.cardGlassBase.copy(alpha = 0f),
                    animationSpec = tween(180),
                    label = "bulk_tab_bg",
                  )
                val segFg by
                  animateColorAsState(
                    targetValue = if (selected) palette.onPrimaryAccent else palette.textSecondary,
                    animationSpec = tween(180),
                    label = "bulk_tab_fg",
                  )
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(6.dp))
                      .background(segBg)
                      .clickable { viewModel.onModeSelected(entryMode) }
                      .padding(horizontal = 14.dp, vertical = 7.dp)
                      .testTag("bulk_tab_${entryMode.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = segFg,
                  )
                }
              }
            }
          }

          if (state.readyCount > 0) {
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(6.dp))
                  .background(palette.primaryAccent.copy(alpha = 0.14f))
                  .border(0.75.dp, palette.primaryAccent.copy(alpha = 0.30f), RoundedCornerShape(6.dp))
                  .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
              Text(
                text = strings.bulkReadyCount(state.readyCount),
                style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                color = palette.primaryAccent,
              )
            }
          }
        }

        if (state.mode == BulkEntryMode.QUICK_LIST) {
          // One big clean paste/type box
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(10.dp),
            accentBorder =
              if (state.errorMessage != null) palette.dangerColor.copy(alpha = 0.65f) else null,
          ) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
            ) {
              if (state.quickText.isEmpty()) {
                Text(
                  text = strings.bulkPasteHint,
                  style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                  color = palette.textSecondary.copy(alpha = 0.50f),
                )
              }
              BasicTextField(
                value = state.quickText,
                onValueChange = viewModel::onQuickTextChanged,
                minLines = 6,
                maxLines = 12,
                textStyle =
                  MaterialTheme.typography.bodyLarge.copy(
                    color = palette.textPrimary,
                    lineHeight = 24.sp,
                  ),
                cursorBrush = SolidColor(palette.primaryAccent),
                modifier = Modifier.fillMaxWidth().testTag("bulk_text_input"),
              )
            }
          }

          // Compact Default Badge Bar (Birthday + Yearly by default; optional expand to customize)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val defaultCatLabel = strings.categoryName(state.batchDefaults.category)
            val defaultRepeatLabel = strings.repeatName(state.batchDefaults.repeatRule)
            Text(
              text = "$defaultCatLabel • $defaultRepeatLabel",
              style = MaterialTheme.typography.labelMedium,
              color = palette.textSecondary.copy(alpha = 0.85f),
            )
            Row(
              modifier =
                Modifier.clip(RoundedCornerShape(6.dp))
                  .clickable { showDefaultsEditor = !showDefaultsEditor }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
                  .testTag("bulk_toggle_defaults"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = null,
                tint = palette.primaryAccent,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = strings.bulkOptionalDefaultsToggle,
                style = MaterialTheme.typography.labelMedium,
                color = palette.primaryAccent,
              )
            }
          }

          AnimatedVisibility(visible = showDefaultsEditor) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              // Category Pills
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ReminderCategory.entries.forEach { cat ->
                  val selected = state.batchDefaults.category == cat
                  val catStyle = categoryStyle(cat)
                  GlassSurface(
                    level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                    shape = RoundedCornerShape(6.dp),
                    tintOverlay = if (selected) catStyle.contentColor else null,
                    accentBorder = if (selected) catStyle.contentColor.copy(alpha = 0.6f) else null,
                    onClick = { viewModel.onBatchCategorySelected(cat) },
                    modifier = Modifier.testTag("bulk_batch_cat_${cat.name.lowercase()}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = categoryIcon(cat),
                        contentDescription = null,
                        tint = if (selected) catStyle.contentColor else palette.textSecondary,
                        modifier = Modifier.size(15.dp),
                      )
                      Text(
                        text = categoryLabel(cat),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) palette.textPrimary else palette.textSecondary,
                      )
                    }
                  }
                }
              }

              // Time & Delivery + Repeat row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GlassSurface(
                  level = GlassLevel.CARD,
                  shape = RoundedCornerShape(8.dp),
                  tintOverlay = if (state.batchDefaults.hasExplicitTime) palette.primaryAccent else null,
                  onClick = { showBatchTimePicker = true },
                  modifier = Modifier.weight(1f).testTag("bulk_batch_time"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(17.dp),
                      )
                      Text(
                        text =
                          if (state.batchDefaults.hasExplicitTime) state.batchDefaults.time.format12Hour()
                          else "${state.batchDefaults.defaultTime.format12Hour()} Auto",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        color = palette.textPrimary,
                      )
                    }
                    if (state.batchDefaults.hasExplicitTime) {
                      Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Use default time",
                        tint = palette.textSecondary,
                        modifier =
                          Modifier.size(15.dp).clickable {
                            viewModel.onBatchExplicitTimeToggled(false)
                          },
                      )
                    }
                  }
                }

                val isAlarm = state.batchDefaults.channel == DeliveryChannel.ALARM
                GlassSurface(
                  level = if (isAlarm) GlassLevel.BAR else GlassLevel.CARD,
                  shape = RoundedCornerShape(8.dp),
                  tintOverlay = if (isAlarm) palette.primaryAccent else null,
                  accentBorder = if (isAlarm) palette.primaryAccent.copy(alpha = 0.5f) else null,
                  onClick = viewModel::onBatchChannelToggled,
                  modifier = Modifier.testTag("bulk_batch_channel"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = if (isAlarm) Icons.Outlined.Alarm else Icons.Outlined.NotificationsNone,
                      contentDescription = null,
                      tint = if (isAlarm) palette.primaryAccent else palette.textSecondary,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = if (isAlarm) strings.alarmLabel else strings.notifyLabel,
                      style = MaterialTheme.typography.labelLarge,
                      color = if (isAlarm) palette.primaryAccent else palette.textPrimary,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf(
                  RepeatRuleType.YEARLY,
                  RepeatRuleType.MONTHLY,
                  RepeatRuleType.WEEKLY,
                  RepeatRuleType.DAILY,
                  RepeatRuleType.NONE,
                ).forEach { rule ->
                  val selected = state.batchDefaults.repeatRule == rule
                  GlassSurface(
                    level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                    shape = RoundedCornerShape(6.dp),
                    tintOverlay = if (selected) palette.primaryAccent else null,
                    accentBorder = if (selected) palette.primaryAccent.copy(alpha = 0.55f) else null,
                    onClick = { viewModel.onBatchRepeatSelected(rule) },
                  ) {
                    Text(
                      text = strings.repeatName(rule),
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) palette.primaryAccent else palette.textPrimary,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                  }
                }
              }
            }
          }

          // Live Preview List (parsed valid cards + inline-editable flagged lines + duplicate indicators)
          val analysis = state.analysis
          AnimatedVisibility(visible = analysis.lines.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "PREVIEW (${analysis.validNonDuplicateDrafts.size})".uppercase(),
                  style = MaterialTheme.typography.titleSmall,
                  color = palette.textSecondary.copy(alpha = 0.72f),
                )
                if (analysis.validNonDuplicateDrafts.isNotEmpty()) {
                  TextButton(
                    onClick = viewModel::customizeLinesAsCards,
                    modifier = Modifier.testTag("bulk_customize_rows_button"),
                  ) {
                    Text(
                      text = strings.bulkParseToCards,
                      style = MaterialTheme.typography.labelMedium,
                      color = palette.primaryAccent,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                      contentDescription = null,
                      tint = palette.primaryAccent,
                      modifier = Modifier.size(15.dp),
                    )
                  }
                }
              }

              if (analysis.invalidLines.isNotEmpty()) {
                Text(
                  text = strings.bulkFixInvalidBanner(analysis.invalidLines.size),
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.dangerColor,
                  modifier = Modifier.testTag("bulk_invalid_banner"),
                )
              }

              if (analysis.duplicateCount > 0) {
                Text(
                  text = strings.bulkDuplicateWarning(analysis.duplicateCount),
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary.copy(alpha = 0.80f),
                  modifier = Modifier.testTag("bulk_duplicate_banner"),
                )
              }

              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                analysis.lines.forEach { entry ->
                  key(entry.lineIndex) {
                    when (val outcome = entry.outcome) {
                      is BulkLineOutcome.Invalid -> {
                        BulkInvalidLineCard(
                          entry = entry,
                          reason = outcome.reason,
                          onUpdateLine = { fixed -> viewModel.updateLineInline(entry.lineIndex, fixed) },
                          onRemoveLine = { viewModel.removeLineInline(entry.lineIndex) },
                        )
                      }
                      is BulkLineOutcome.Valid -> {
                        BulkValidPreviewCard(
                          entry = entry,
                          outcome = outcome,
                          defaultTime = state.batchDefaults.defaultTime,
                          nowMillis = nowMillis,
                          onRemoveLine = { viewModel.removeLineInline(entry.lineIndex) },
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        } else {
          // CARD BUILDER MODE
          state.cardRows.forEachIndexed { index, row ->
            BulkRowCard(
              index = index,
              row = row,
              defaultTime = state.batchDefaults.defaultTime,
              canRemove = state.cardRows.size > 1,
              onTitleChange = { viewModel.updateRowTitle(row.rowId, it) },
              onCategorySelect = { viewModel.updateRowCategory(row.rowId, it) },
              onDateClick = { rowDatePickerTarget = row },
              onTimeClick = { rowTimePickerTarget = row },
              onRepeatCycle = { viewModel.cycleRowRepeat(row.rowId) },
              onChannelToggle = { viewModel.toggleRowChannel(row.rowId) },
              onRemove = { viewModel.removeCardRow(row.rowId) },
            )
          }

          GlassPillButton(
            text = strings.bulkAddRow,
            icon = Icons.Rounded.Add,
            isPrimary = false,
            onClick = viewModel::addCardRow,
            modifier = Modifier.fillMaxWidth().testTag("bulk_add_row_button"),
          )
        }

        if (state.errorMessage != null) {
          Text(
            text = state.errorMessage.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = palette.dangerColor,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
      }

      // Single Pinned "Add all" CTA Footer
      GlassSurface(
        level = GlassLevel.BAR,
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 20.dp, vertical = 14.dp),
          contentAlignment = Alignment.Center,
        ) {
          val count = state.readyCount
          val label =
            when {
              savedCountConfirmation != null -> strings.bulkAddedSnackbar(savedCountConfirmation ?: count)
              else -> strings.bulkAddAllCount(count)
            }
          GlassPillButton(
            text = label,
            icon = if (savedCountConfirmation != null) Icons.Rounded.Check else null,
            isPrimary = true,
            enabled = !state.isSaving && savedCountConfirmation == null,
            onClick = { viewModel.saveAll(strings.bulkEmptyError) },
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("bulk_save_button"),
          )
        }
      }
    }
  }

  if (showBatchDatePicker) {
    IstDatePickerDialog(
      initialDate = state.batchDefaults.date,
      onDateSelected = viewModel::onBatchDateSelected,
      onDismiss = { showBatchDatePicker = false },
    )
  }

  if (showBatchTimePicker) {
    IstTimePickerDialog(
      initialTime = state.batchDefaults.time,
      onTimeSelected = viewModel::onBatchTimeSelected,
      onDismiss = { showBatchTimePicker = false },
    )
  }

  val dateRow = rowDatePickerTarget
  if (dateRow != null) {
    IstDatePickerDialog(
      initialDate = dateRow.date,
      onDateSelected = { picked ->
        viewModel.updateRowDate(dateRow.rowId, picked)
        rowDatePickerTarget = null
      },
      onDismiss = { rowDatePickerTarget = null },
    )
  }

  val timeRow = rowTimePickerTarget
  if (timeRow != null) {
    IstTimePickerDialog(
      initialTime = timeRow.time,
      onTimeSelected = { picked ->
        viewModel.updateRowTime(timeRow.rowId, picked)
        rowTimePickerTarget = null
      },
      onDismiss = { rowTimePickerTarget = null },
    )
  }
}

@Composable
private fun BulkInvalidLineCard(
  entry: BulkLineAnalysis,
  reason: String,
  onUpdateLine: (String) -> Unit,
  onRemoveLine: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  var inlineText by remember(entry.lineIndex) { mutableStateOf(entry.rawLine) }

  LaunchedEffect(entry.rawLine) {
    if (inlineText.trim() != entry.rawLine.trim()) {
      inlineText = entry.rawLine
    }
  }

  GlassSurface(
    level = GlassLevel.CARD,
    shape = RoundedCornerShape(10.dp),
    tintOverlay = palette.dangerColor,
    accentBorder = palette.dangerColor.copy(alpha = 0.65f),
    modifier = Modifier.fillMaxWidth().testTag("bulk_invalid_row_${entry.lineIndex}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = palette.dangerColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = reason,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.dangerColor,
          )
        }
        IconButton(
          onClick = onRemoveLine,
          modifier = Modifier.minimumInteractiveComponentSize().size(32.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Remove line",
            tint = palette.textSecondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(palette.background.copy(alpha = 0.55f))
            .border(1.dp, palette.dangerColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
      ) {
        BasicTextField(
          value = inlineText,
          onValueChange = { updated ->
            inlineText = updated
            onUpdateLine(updated)
          },
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
          cursorBrush = SolidColor(palette.primaryAccent),
          modifier = Modifier.fillMaxWidth().testTag("bulk_fix_line_${entry.lineIndex}"),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BulkValidPreviewCard(
  entry: BulkLineAnalysis,
  outcome: BulkLineOutcome.Valid,
  defaultTime: IstTime,
  nowMillis: Long,
  onRemoveLine: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val draft = outcome.draft
  val style = categoryStyle(draft.category)
  val isDuplicate = outcome.duplicateReason != null

  val reminderSample =
    remember(draft, defaultTime, nowMillis) {
      val base = draft.toReminder(defaultTime)
      val nextMillis =
        RecurrenceCalculator.computeInitialOccurrenceEpochMillis(
          reminder = base,
          defaultHour = defaultTime.hour,
          defaultMinute = defaultTime.minute,
          nowMillis = nowMillis,
        )
      base.copy(nextOccurrenceEpochMillis = nextMillis)
    }
  val milestone = RecurrenceCalculator.milestoneLabel(reminderSample)
  val dateText =
    if (draft.yearKnown) draft.date.formatShort() else draft.date.formatDayMonth()

  GlassSurface(
    level = GlassLevel.CARD,
    shape = RoundedCornerShape(10.dp),
    accentBorder =
      if (isDuplicate) palette.textSecondary.copy(alpha = 0.35f) else null,
    modifier = Modifier.fillMaxWidth().testTag("bulk_preview_row_${entry.lineIndex}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 11.dp, bottom = 11.dp, end = 6.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.padding(top = 2.dp)
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(style.containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = style.icon,
          contentDescription = null,
          tint = style.contentColor,
          modifier = Modifier.size(16.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = draft.title,
          style = MaterialTheme.typography.titleMedium,
          color = if (isDuplicate) palette.textSecondary else palette.textPrimary,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          PreviewMetaPill(
            text = dateText,
            fg = palette.textPrimary,
            bg = palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.65f),
          )
          PreviewMetaPill(
            text = strings.categoryName(draft.category),
            fg = style.contentColor,
            bg = style.containerColor,
          )
          if (milestone != null) {
            PreviewMetaPill(
              text = milestone,
              fg = palette.primaryAccent,
              bg = palette.primaryAccent.copy(alpha = 0.14f),
            )
          }
          if (draft.hasExplicitTime) {
            PreviewMetaPill(
              text = "${draft.time.format12Hour()} IST",
              fg = palette.textSecondary,
              bg = palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.10f else 0.50f),
            )
          }
          if (outcome.duplicateReason != null) {
            PreviewMetaPill(
              text = outcome.duplicateReason.label,
              fg = palette.dangerColor,
              bg = palette.dangerColor.copy(alpha = 0.16f),
            )
          }
        }
      }

      if (isDuplicate) {
        IconButton(
          onClick = onRemoveLine,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Remove duplicate",
            tint = palette.textSecondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun PreviewMetaPill(
  text: String,
  fg: androidx.compose.ui.graphics.Color,
  bg: androidx.compose.ui.graphics.Color,
) {
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(6.dp))
        .background(bg)
        .border(0.75.dp, fg.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
        .padding(horizontal = 8.dp, vertical = 3.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.tabular(),
      color = fg,
    )
  }
}

@Composable
private fun BulkRowCard(
  index: Int,
  row: BulkRowDraft,
  defaultTime: IstTime,
  canRemove: Boolean,
  onTitleChange: (String) -> Unit,
  onCategorySelect: (ReminderCategory) -> Unit,
  onDateClick: () -> Unit,
  onTimeClick: () -> Unit,
  onRepeatCycle: () -> Unit,
  onChannelToggle: () -> Unit,
  onRemove: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current

  GlassSurface(
    level = GlassLevel.CARD,
    shape = RoundedCornerShape(10.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "%02d".format(index + 1),
          style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
          color = palette.primaryAccent,
        )

        Box(modifier = Modifier.weight(1f)) {
          if (row.title.isEmpty()) {
            Text(
              text = "Person name or title…",
              style = MaterialTheme.typography.titleMedium,
              color = palette.textSecondary.copy(alpha = 0.42f),
            )
          }
          BasicTextField(
            value = row.title,
            onValueChange = onTitleChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(color = palette.textPrimary),
            cursorBrush = SolidColor(palette.primaryAccent),
            modifier = Modifier.fillMaxWidth().testTag("bulk_row_title_$index"),
          )
        }

        if (canRemove) {
          IconButton(
            onClick = onRemove,
            modifier = Modifier.minimumInteractiveComponentSize().size(32.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Remove row",
              tint = palette.textSecondary.copy(alpha = 0.65f),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ReminderCategory.entries.forEach { cat ->
          val selected = row.category == cat
          val style = categoryStyle(cat)
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(6.dp))
                .background(
                  if (selected) style.containerColor
                  else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.06f else 0.4f)
                )
                .border(
                  width = 0.75.dp,
                  color =
                    if (selected) style.contentColor.copy(alpha = 0.5f)
                    else palette.glassBorderBottom,
                  shape = RoundedCornerShape(6.dp),
                )
                .clickable { onCategorySelect(cat) }
                .padding(horizontal = 10.dp, vertical = 5.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = categoryIcon(cat),
                contentDescription = null,
                tint = if (selected) style.contentColor else palette.textSecondary,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = categoryLabel(cat),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) palette.textPrimary else palette.textSecondary,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        CompactRowChip(
          icon = Icons.Outlined.CalendarMonth,
          text = row.date.formatDayMonth(),
          onClick = onDateClick,
        )
        CompactRowChip(
          icon = Icons.Outlined.Schedule,
          text = if (row.hasExplicitTime) row.time.format12Hour() else "${defaultTime.format12Hour()} Auto",
          highlighted = row.hasExplicitTime,
          onClick = onTimeClick,
        )
        CompactRowChip(
          icon = Icons.Outlined.Repeat,
          text = strings.repeatName(row.repeatRule),
          highlighted = row.repeatRule != RepeatRuleType.NONE,
          onClick = onRepeatCycle,
        )
        val isAlarm = row.channel == DeliveryChannel.ALARM
        CompactRowChip(
          icon = if (isAlarm) Icons.Outlined.Alarm else Icons.Outlined.NotificationsNone,
          text = if (isAlarm) strings.alarmLabel else strings.notifyLabel,
          highlighted = isAlarm,
          onClick = onChannelToggle,
        )
      }
    }
  }
}

@Composable
private fun CompactRowChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
  onClick: () -> Unit,
  highlighted: Boolean = false,
) {
  val palette = LocalRemindlyPalette.current
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(6.dp))
        .background(
          if (highlighted) palette.primaryAccent.copy(alpha = 0.14f)
          else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.08f else 0.45f)
        )
        .border(
          width = 0.75.dp,
          color =
            if (highlighted) palette.primaryAccent.copy(alpha = 0.4f)
            else palette.glassBorderBottom,
          shape = RoundedCornerShape(6.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 6.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (highlighted) palette.primaryAccent else palette.textSecondary,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.tabular(),
        color = if (highlighted) palette.primaryAccent else palette.textPrimary,
      )
    }
  }
}
