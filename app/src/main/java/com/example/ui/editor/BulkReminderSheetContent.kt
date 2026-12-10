package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.DeliveryChannel
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.time.BulkDuplicateReason
import com.example.domain.time.BulkLineAnalysis
import com.example.domain.time.BulkLineOutcome
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.domain.time.RecurrenceCalculator
import com.example.ui.components.BirthdayMonthDayPickerDialog
import com.example.ui.components.GroupColorPreset
import com.example.ui.components.IstDatePickerDialog
import com.example.ui.components.IstTimePickerDialog
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryStyle
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.FadingSnapChipLazyRow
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
  val haptic = LocalHapticFeedback.current
  val clipboardManager = LocalClipboardManager.current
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
          delay(180)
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (state.mode == BulkEntryMode.QUICK_LIST) {
          // Top action bar: "Paste from clipboard" CTA + Ready count badge
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GlassSurface(
              level = GlassLevel.CARD,
              shape = RoundedCornerShape(12.dp),
              tintOverlay = palette.primaryAccent,
              accentBorder = palette.primaryAccent.copy(alpha = 0.36f),
              onClick = {
                val clipText = clipboardManager.getText()?.text
                if (!clipText.isNullOrBlank()) {
                  val nextText =
                    if (state.quickText.isBlank()) clipText
                    else state.quickText.trimEnd() + "\n" + clipText.trimStart()
                  viewModel.onQuickTextChanged(nextText)
                }
              },
              modifier = Modifier.testTag("bulk_paste_clipboard_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.ContentPaste,
                  contentDescription = null,
                  tint = palette.primaryAccent,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = strings.pasteFromClipboard,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.primaryAccent,
                )
              }
            }

            if (state.readyCount > 0) {
              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(12.dp))
                    .background(palette.primaryAccent.copy(alpha = 0.14f))
                    .border(1.dp, palette.primaryAccent.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
              ) {
                Text(
                  text = strings.bulkReadyCount(state.readyCount),
                  style =
                    MaterialTheme.typography.labelSmall.tabular().copy(
                      fontWeight = FontWeight.SemiBold,
                    ),
                  color = palette.primaryAccent,
                )
              }
            }
          }

          // One clean paste/type box
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(16.dp),
            accentBorder =
              if (state.errorMessage != null) palette.dangerColor.copy(alpha = 0.65f) else null,
          ) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              if (state.quickText.isEmpty()) {
                Text(
                  text = strings.bulkPasteHint,
                  style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                  color = palette.textSecondary.copy(alpha = 0.65f),
                )
              }
              BasicTextField(
                value = state.quickText,
                onValueChange = viewModel::onQuickTextChanged,
                minLines = 5,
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

          // 2 tappable example rows when empty
          AnimatedVisibility(visible = state.quickText.isBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = strings.bulkExamplesTitle,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf("Rahul, 14 Mar", "Priya 22/07/1995").forEachIndexed { idx, sample ->
                  GlassSurface(
                    level = GlassLevel.CARD,
                    shape = RoundedCornerShape(12.dp),
                    tintOverlay = palette.primaryAccent,
                    accentBorder = palette.primaryAccent.copy(alpha = 0.30f),
                    onClick = { viewModel.appendExampleLine(sample) },
                    modifier = Modifier.weight(1f).testTag("bulk_example_$idx"),
                  ) {
                    Text(
                      text = sample,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                      color = palette.primaryAccent,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                  }
                }
              }
            }
          }

          // Compact Clickable Defaults Summary: "Birthday • Yearly • 9:00 AM • Change"
          val effectiveDefaultTime =
            if (state.batchDefaults.hasExplicitTime) state.batchDefaults.time
            else state.batchDefaults.defaultTime
          val summaryText =
            "${strings.categoryName(state.batchDefaults.category)} • ${strings.repeatName(state.batchDefaults.repeatRule)} • ${effectiveDefaultTime.format12Hour()}"

          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(12.dp),
            onClick = { showDefaultsEditor = !showDefaultsEditor },
            modifier = Modifier.fillMaxWidth().testTag("bulk_toggle_defaults"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = summaryText,
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = palette.textPrimary,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
              )
              Text(
                text = if (showDefaultsEditor) strings.hideCustomize else strings.tapToCustomize,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.primaryAccent,
              )
            }
          }

          AnimatedVisibility(
            visible = showDefaultsEditor,
            enter = fadeIn(tween(150)) + expandVertically(tween(180)),
            exit = fadeOut(tween(130)) + shrinkVertically(tween(160)),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              FadingSnapChipLazyRow(
                selectedIndex = ReminderCategory.entries.indexOf(state.batchDefaults.category),
                contentPadding = PaddingValues(end = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(ReminderCategory.entries, key = { it.name }) { cat ->
                  val selected = state.batchDefaults.category == cat
                  val catStyle = categoryStyle(cat)
                  GlassSurface(
                    level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                    shape = RoundedCornerShape(12.dp),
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
                        text = strings.categoryName(cat),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) palette.textPrimary else palette.textSecondary,
                        maxLines = 1,
                      )
                    }
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GlassSurface(
                  level = GlassLevel.CARD,
                  shape = RoundedCornerShape(12.dp),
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
                  shape = RoundedCornerShape(12.dp),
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

              val batchRepeatOptions =
                remember {
                  listOf(
                    RepeatRuleType.YEARLY,
                    RepeatRuleType.MONTHLY,
                    RepeatRuleType.WEEKLY,
                    RepeatRuleType.DAILY,
                    RepeatRuleType.NONE,
                  )
                }
              FadingSnapChipLazyRow(
                selectedIndex = batchRepeatOptions.indexOf(state.batchDefaults.repeatRule).coerceAtLeast(0),
                contentPadding = PaddingValues(end = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(batchRepeatOptions, key = { it.name }) { rule ->
                  val selected = state.batchDefaults.repeatRule == rule
                  GlassSurface(
                    level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                    shape = RoundedCornerShape(12.dp),
                    tintOverlay = if (selected) palette.primaryAccent else null,
                    accentBorder = if (selected) palette.primaryAccent.copy(alpha = 0.55f) else null,
                    onClick = { viewModel.onBatchRepeatSelected(rule) },
                  ) {
                    Text(
                      text = strings.repeatName(rule),
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) palette.primaryAccent else palette.textPrimary,
                      maxLines = 1,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                  }
                }
              }

              if (state.groups.isNotEmpty()) {
                val grpIdx =
                  if (state.selectedGroupId == null) 0
                  else (state.groups.indexOfFirst { it.id == state.selectedGroupId } + 1).coerceAtLeast(0)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    text = strings.groupOptionalFieldLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                  )
                  FadingSnapChipLazyRow(
                    selectedIndex = grpIdx,
                    contentPadding = PaddingValues(end = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    item(key = "bulk_group_none") {
                      val selected = state.selectedGroupId == null
                      GlassSurface(
                        level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                        shape = RoundedCornerShape(12.dp),
                        tintOverlay = if (selected) palette.primaryAccent else null,
                        accentBorder = if (selected) palette.primaryAccent.copy(alpha = 0.55f) else null,
                        onClick = { viewModel.onBatchGroupSelected(null) },
                      ) {
                        Text(
                          text = strings.groupNoneLabel,
                          style = MaterialTheme.typography.labelMedium,
                          color = if (selected) palette.primaryAccent else palette.textSecondary,
                          maxLines = 1,
                          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                      }
                    }
                    items(state.groups, key = { it.id }) { grp ->
                      val selected = state.selectedGroupId == grp.id
                      val grpColor = GroupColorPreset.colorForKey(grp.colorKey)
                      GlassSurface(
                        level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                        shape = RoundedCornerShape(12.dp),
                        tintOverlay = if (selected) grpColor else null,
                        accentBorder =
                          if (selected) grpColor.copy(alpha = 0.65f) else grpColor.copy(alpha = 0.28f),
                        onClick = { viewModel.onBatchGroupSelected(grp.id) },
                        modifier = Modifier.testTag("bulk_batch_group_${grp.id}"),
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          Box(
                            modifier = Modifier.size(8.dp).clip(CircleShape).background(grpColor),
                          )
                          Text(
                            text = grp.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) palette.textPrimary else palette.textSecondary,
                            maxLines = 1,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // Live Preview List (inline-editable parsed valid cards + inline-editable invalid lines + duplicate toggle)
          val analysis = state.analysis
          AnimatedVisibility(visible = analysis.lines.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "PREVIEW (${state.readyCount})".uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = palette.textSecondary,
              )

              if (analysis.invalidLines.isNotEmpty()) {
                Text(
                  text = strings.bulkFixInvalidBanner(analysis.invalidLines.size),
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.dangerColor,
                  modifier = Modifier.testTag("bulk_invalid_banner"),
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
                        val forceInclude = entry.lineIndex in state.forceIncludeDuplicateLineIndices
                        BulkValidPreviewCard(
                          entry = entry,
                          outcome = outcome,
                          forceIncludeDuplicate = forceInclude,
                          defaultTime = state.batchDefaults.defaultTime,
                          nowMillis = nowMillis,
                          onToggleDuplicateInclude = { viewModel.toggleDuplicateInclude(entry.lineIndex) },
                          onUpdateValidEntry = { newTitle, newDate, yearKnown ->
                            viewModel.updateValidEntryInline(
                              lineIndex = entry.lineIndex,
                              newTitle = newTitle,
                              newDate = newDate,
                              yearKnown = yearKnown,
                              hasExplicitTime = outcome.draft.hasExplicitTime,
                              time = outcome.draft.time,
                            )
                          },
                          onRemoveLine = { viewModel.removeLineInline(entry.lineIndex) },
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // Quiet secondary link for Row Builder without cluttering the header
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(
              onClick = {
                if (state.analysis.validNonDuplicateDrafts.isNotEmpty()) {
                  viewModel.customizeLinesAsCards()
                } else {
                  viewModel.onModeSelected(BulkEntryMode.CARD_BUILDER)
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("bulk_tab_card_builder"),
            ) {
              Text(
                text = strings.switchToRowBuilder,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
              )
            }
          }
        } else {
          // CARD BUILDER MODE (reachable via subtle secondary link)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.bulkCardBuilderTab,
              style = MaterialTheme.typography.titleMedium,
              color = palette.textPrimary,
            )
            TextButton(
              onClick = { viewModel.onModeSelected(BulkEntryMode.QUICK_LIST) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("bulk_tab_quick_list"),
            ) {
              Text(
                text = strings.switchToQuickPaste,
                style = MaterialTheme.typography.labelMedium,
                color = palette.primaryAccent,
              )
            }
          }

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

      // Single Pinned Count-Aware CTA Footer (Disabled at 0 ready entries)
      GlassSurface(
        level = GlassLevel.BAR,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 20.dp, vertical = 14.dp),
          contentAlignment = Alignment.Center,
        ) {
          val count = state.readyCount
          val isBirthdayBatch = state.batchDefaults.category == ReminderCategory.BIRTHDAY
          val label =
            when {
              savedCountConfirmation != null ->
                strings.bulkAddedSnackbar(savedCountConfirmation ?: count)
              isBirthdayBatch && count > 0 -> strings.bulkSaveBirthdays(count)
              count > 0 -> strings.bulkSaveCount(count)
              else -> strings.bulkAddAllCount(0)
            }
          GlassPillButton(
            text = label,
            icon = if (savedCountConfirmation != null) Icons.Rounded.Check else null,
            isPrimary = true,
            enabled = count > 0 && !state.isSaving && savedCountConfirmation == null,
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              viewModel.saveAll(strings.bulkEmptyError)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("bulk_save_button"),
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

  val strings = LocalStrings.current
  GlassSurface(
    level = GlassLevel.CARD,
    shape = RoundedCornerShape(16.dp),
    tintOverlay = palette.warningColor,
    accentBorder = palette.warningColor.copy(alpha = 0.68f),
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
            tint = palette.warningColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "${strings.bulkFixStatus} • $reason",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.warningColor,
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
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background.copy(alpha = 0.55f))
            .border(1.dp, palette.warningColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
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
  forceIncludeDuplicate: Boolean,
  defaultTime: IstTime,
  nowMillis: Long,
  onToggleDuplicateInclude: () -> Unit,
  onUpdateValidEntry: (newTitle: String, newDate: IstDate, yearKnown: Boolean) -> Unit,
  onRemoveLine: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val draft = outcome.draft
  val style = categoryStyle(draft.category)
  val isDuplicate = outcome.duplicateReason != null
  val willSkip = isDuplicate && !forceIncludeDuplicate

  var isEditing by remember(entry.lineIndex) { mutableStateOf(false) }
  var editTitle by remember(entry.lineIndex, draft.title) { mutableStateOf(draft.title) }
  var editDate by remember(entry.lineIndex, draft.date) { mutableStateOf(draft.date) }
  var editYearKnown by remember(entry.lineIndex, draft.yearKnown) { mutableStateOf(draft.yearKnown) }
  var showEditDatePicker by remember { mutableStateOf(false) }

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
  val editDateText =
    if (editYearKnown) editDate.formatShort() else editDate.formatDayMonth()

  GlassSurface(
    level = GlassLevel.CARD,
    shape = RoundedCornerShape(16.dp),
    tintOverlay =
      when {
        isEditing -> palette.primaryAccent
        willSkip -> null
        else -> palette.successColor
      },
    accentBorder =
      when {
        isEditing -> palette.primaryAccent.copy(alpha = 0.60f)
        willSkip -> palette.textSecondary.copy(alpha = 0.35f)
        else -> palette.successColor.copy(alpha = 0.52f)
      },
    modifier = Modifier.fillMaxWidth().testTag("bulk_preview_row_${entry.lineIndex}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(32.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (willSkip) palette.textSecondary.copy(alpha = 0.14f)
                else palette.successColor.copy(alpha = 0.16f),
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (willSkip) Icons.Rounded.Close else style.icon,
            contentDescription = null,
            tint = if (willSkip) palette.textSecondary else palette.successColor,
            modifier = Modifier.size(16.dp),
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = draft.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (willSkip) palette.textSecondary else palette.textPrimary,
            softWrap = true,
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
            if (milestone != null) {
              PreviewMetaPill(
                text = milestone,
                fg = palette.primaryAccent,
                bg = palette.primaryAccent.copy(alpha = 0.14f),
              )
            }
            if (draft.hasExplicitTime) {
              PreviewMetaPill(
                text = draft.time.format12Hour(),
                fg = palette.textSecondary,
                bg = palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.10f else 0.50f),
              )
            }
            if (outcome.duplicateReason != null) {
              val dupLabel =
                when (outcome.duplicateReason) {
                  BulkDuplicateReason.ALREADY_SAVED -> strings.alreadyExists
                  BulkDuplicateReason.DUPLICATE_IN_LIST -> strings.duplicateInList
                }
              PreviewMetaPill(
                text = "${strings.bulkDuplicateStatus} • $dupLabel",
                fg = palette.textSecondary,
                bg = palette.textSecondary.copy(alpha = 0.16f),
              )
            } else {
              PreviewMetaPill(
                text = strings.bulkValidStatus,
                fg = palette.successColor,
                bg = palette.successColor.copy(alpha = 0.16f),
              )
            }
          }
        }

        if (isDuplicate) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(12.dp))
                .background(
                  if (forceIncludeDuplicate) palette.primaryAccent.copy(alpha = 0.16f)
                  else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f)
                )
                .border(
                  1.dp,
                  if (forceIncludeDuplicate) palette.primaryAccent
                  else palette.glassBorderBottom,
                  RoundedCornerShape(12.dp),
                )
                .clickable(onClick = onToggleDuplicateInclude)
                .minimumInteractiveComponentSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("bulk_dup_toggle_${entry.lineIndex}"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (forceIncludeDuplicate) strings.includeAnyway else strings.skippedLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (forceIncludeDuplicate) palette.primaryAccent else palette.textSecondary,
            )
          }
        }

        IconButton(
          onClick = {
            if (isEditing) {
              isEditing = false
            } else {
              editTitle = draft.title
              editDate = draft.date
              editYearKnown = draft.yearKnown
              isEditing = true
            }
          },
          modifier = Modifier.minimumInteractiveComponentSize().size(36.dp).testTag("bulk_preview_edit_${entry.lineIndex}"),
        ) {
          Icon(
            imageVector = if (isEditing) Icons.Rounded.Close else Icons.Outlined.Edit,
            contentDescription = strings.editEntryLabel,
            tint = if (isEditing) palette.primaryAccent else palette.textSecondary,
            modifier = Modifier.size(16.dp),
          )
        }

        IconButton(
          onClick = onRemoveLine,
          modifier = Modifier.minimumInteractiveComponentSize().size(36.dp).testTag("bulk_preview_remove_${entry.lineIndex}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Remove entry",
            tint = palette.textSecondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      AnimatedVisibility(visible = isEditing) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(palette.background.copy(alpha = 0.55f))
              .border(1.dp, palette.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
              .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BasicTextField(
            value = editTitle,
            onValueChange = { editTitle = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
            cursorBrush = SolidColor(palette.primaryAccent),
            modifier = Modifier.fillMaxWidth().testTag("bulk_preview_title_input_${entry.lineIndex}"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CompactRowChip(
              icon = Icons.Outlined.CalendarMonth,
              text = editDateText,
              highlighted = true,
              onClick = { showEditDatePicker = true },
            )

            TextButton(
              onClick = {
                val trimmed = editTitle.trim()
                if (trimmed.isNotEmpty()) {
                  onUpdateValidEntry(trimmed, editDate, editYearKnown)
                  isEditing = false
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("bulk_preview_save_${entry.lineIndex}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = strings.done,
                tint = palette.primaryAccent,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(strings.done, color = palette.primaryAccent)
            }
          }
        }
      }
    }
  }

  if (showEditDatePicker) {
    if (draft.category == ReminderCategory.BIRTHDAY) {
      BirthdayMonthDayPickerDialog(
        initialMonth = editDate.month,
        initialDay = editDate.day,
        initialYearKnown = editYearKnown,
        initialYear = editDate.year,
        onSelected = { m, d, yk, y ->
          val safeY = y.coerceIn(1900, 2100)
          val maxD = if (yk) IstDate.lastDayOfMonth(safeY, m) else IstDate.lastDayOfMonth(2024, m)
          editDate = IstDate(safeY, m, d.coerceIn(1, maxD))
          editYearKnown = yk
        },
        onDismiss = { showEditDatePicker = false },
      )
    } else {
      IstDatePickerDialog(
        initialDate = editDate,
        onDateSelected = {
          editDate = it
          editYearKnown = true
        },
        onDismiss = { showEditDatePicker = false },
      )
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
      Modifier.clip(RoundedCornerShape(8.dp))
        .background(bg)
        .border(0.75.dp, fg.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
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
    shape = RoundedCornerShape(16.dp),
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
              color = palette.textSecondary.copy(alpha = 0.65f),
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
              tint = palette.textSecondary,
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
              Modifier.clip(RoundedCornerShape(12.dp))
                .background(
                  if (selected) style.containerColor
                  else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.08f else 0.45f)
                )
                .border(
                  width = 1.dp,
                  color =
                    if (selected) style.contentColor.copy(alpha = 0.5f)
                    else palette.glassBorderBottom,
                  shape = RoundedCornerShape(12.dp),
                )
                .clickable { onCategorySelect(cat) }
                .padding(horizontal = 10.dp, vertical = 6.dp),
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
                text = strings.categoryName(cat),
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
      Modifier.clip(RoundedCornerShape(12.dp))
        .background(
          if (highlighted) palette.primaryAccent.copy(alpha = 0.14f)
          else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.08f else 0.45f)
        )
        .border(
          width = 1.dp,
          color =
            if (highlighted) palette.primaryAccent.copy(alpha = 0.45f)
            else palette.glassBorderBottom,
          shape = RoundedCornerShape(12.dp),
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
