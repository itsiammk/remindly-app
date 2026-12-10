package com.example.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.model.Weekday
import com.example.domain.time.AppTimeZone
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.ui.components.BirthdayMonthDayPickerDialog
import com.example.ui.components.GroupColorPreset
import com.example.ui.components.IstDatePickerDialog
import com.example.ui.components.IstTimePickerDialog
import com.example.ui.components.SendWishBottomSheet
import com.example.ui.components.WhenToRemindYouEditor
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryStyle
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AmbientOrbBackground
import com.example.ui.theme.AnimatedCheckmark
import com.example.ui.theme.FadingSnapChipLazyRow
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSwitch
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import com.example.ui.theme.tabular
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ReminderEditorScreen(
  viewModel: ReminderEditorViewModel,
  onNavigateBack: () -> Unit,
  onDeleted: (Long, String) -> Unit,
) {
  AmbientOrbBackground {
    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      ReminderEditorSheetContent(
        viewModel = viewModel,
        isBottomSheet = false,
        onDismiss = onNavigateBack,
        onDeleted = onDeleted,
      )
    }
  }
}

@Composable
fun ReminderEditorSheetOverlay(
  viewModel: ReminderEditorViewModel,
  bulkViewModel: BulkReminderViewModel? = null,
  initialBulkMode: Boolean = false,
  onDismiss: () -> Unit,
  onDeleted: (Long, String) -> Unit,
  onBulkSaved: (Int) -> Unit = {},
) {
  val palette = LocalRemindlyPalette.current
  val singleState by viewModel.uiState.collectAsStateWithLifecycle()
  var isBulkMode by remember(initialBulkMode, singleState.isEditMode) {
    mutableStateOf(initialBulkMode && !singleState.isEditMode && bulkViewModel != null)
  }
  val scope = rememberCoroutineScope()
  val dragOffsetY = remember { Animatable(0f) }
  val dismissThresholdPx = with(LocalDensity.current) { 120.dp.toPx() }

  BackHandler(onBack = onDismiss)

  val sheetDragModifier =
    Modifier.pointerInput(onDismiss) {
      detectVerticalDragGestures(
        onVerticalDrag = { _, dragAmount ->
          val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
          scope.launch { dragOffsetY.snapTo(next) }
        },
        onDragCancel = {
          scope.launch { dragOffsetY.animateTo(0f, spring()) }
        },
        onDragEnd = {
          if (dragOffsetY.value >= dismissThresholdPx) {
            onDismiss()
          } else {
            scope.launch { dragOffsetY.animateTo(0f, spring()) }
          }
        },
      )
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = if (palette.isDark) 0.62f else 0.36f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
    contentAlignment = Alignment.BottomCenter,
  ) {
    GlassSurface(
      level = GlassLevel.BAR,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 680.dp)
          .fillMaxHeight(0.93f)
          .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
          .imePadding()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
    ) {
      if (isBulkMode && bulkViewModel != null && !singleState.isEditMode) {
        val strings = LocalStrings.current
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 660.dp)) {
          Column(modifier = Modifier.fillMaxWidth().then(sheetDragModifier)) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(palette.textSecondary.copy(alpha = 0.45f)),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              GlassIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.nav_back),
                size = 42.dp,
                onClick = onDismiss,
                modifier = Modifier.testTag("editor_back_button"),
              )

              Text(
                text = strings.bulkAddTitle,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
              )

              Spacer(modifier = Modifier.size(42.dp))
            }
          }

          BulkReminderSheetContent(
            viewModel = bulkViewModel,
            onSaved = onBulkSaved,
            modifier = Modifier.weight(1f),
          )
        }
      } else {
        ReminderEditorSheetContent(
          viewModel = viewModel,
          isBottomSheet = true,
          headerDragModifier = sheetDragModifier,
          onDismiss = onDismiss,
          onDeleted = onDeleted,
        )
      }
    }
  }
}

@Composable
fun ReminderEditorSheetContent(
  viewModel: ReminderEditorViewModel,
  isBottomSheet: Boolean,
  onDismiss: () -> Unit,
  onDeleted: (Long, String) -> Unit,
  headerDragModifier: Modifier = Modifier,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val haptic = LocalHapticFeedback.current
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  var showDatePicker by remember { mutableStateOf(false) }
  var showBirthdayPicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var showMoveOccDatePicker by remember { mutableStateOf(false) }
  var moveOccPendingDate by remember { mutableStateOf<IstDate?>(null) }
  var showSendWishDialog by remember { mutableStateOf(false) }
  var savedConfirmation by remember { mutableStateOf(false) }
  var advancedExpanded by remember(state.reminderId, state.isEditMode) {
    mutableStateOf(state.isEditMode && (state.hasExplicitTime || state.note.isNotBlank()))
  }
  val titleFocusRequester = remember { FocusRequester() }
  val categoryRowState = rememberLazyListState()
  val groupRowState = rememberLazyListState()
  val repeatRowState = rememberLazyListState()

  LaunchedEffect(state.isLoading, state.isEditMode) {
    if (!state.isLoading && !state.isEditMode) {
      delay(80)
      runCatching { titleFocusRequester.requestFocus() }
    }
  }

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        EditorEvent.Saved -> {
          savedConfirmation = true
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          delay(180)
          onDismiss()
        }
        is EditorEvent.Deleted -> onDeleted(event.reminderId, event.title)
      }
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().widthIn(max = 660.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth().then(if (isBottomSheet) headerDragModifier else Modifier)) {
      if (isBottomSheet) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(palette.textSecondary.copy(alpha = 0.45f)),
          )
        }
      }

      // Header Row
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
      GlassIconButton(
        icon = if (isBottomSheet) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = stringResource(R.string.nav_back),
        size = 42.dp,
        onClick = onDismiss,
        modifier = Modifier.testTag("editor_back_button"),
      )

      Text(
        text =
          stringResource(
            if (state.isEditMode) R.string.form_edit_title else R.string.form_new_title
          ),
        style = MaterialTheme.typography.titleLarge,
        color = palette.textPrimary,
      )

      if (state.isEditMode) {
        GlassIconButton(
          icon = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.action_delete),
          tint = palette.dangerColor,
          size = 42.dp,
          onClick = { showDeleteConfirm = true },
          modifier = Modifier.testTag("editor_delete_button"),
        )
      } else {
        Spacer(modifier = Modifier.size(42.dp))
      }
      }
    }

    if (state.isLoading) {
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = palette.primaryAccent)
      }
    } else {
      val nowMillis = remember(state) { System.currentTimeMillis() }
      val previewOccurrenceMillis =
        remember(state, nowMillis) { state.previewOccurrenceMillis(nowMillis) }
      val plannedFutureFires =
        remember(state, nowMillis) { state.previewPlannedFires(nowMillis) }
      val nextFireMillis = plannedFutureFires.firstOrNull()?.fireAtMillis ?: previewOccurrenceMillis
      val showNextAlertBanner = state.hasCustomDate && state.isActive && nextFireMillis > nowMillis
      val todayYear = remember(nowMillis) { IstDate.today(nowMillis).year }
      val effectiveTime = if (state.hasExplicitTime) state.time else state.defaultTime
      val occDate = remember(nextFireMillis) { IstDate.fromEpochMillis(nextFireMillis) }
      val occTime = remember(nextFireMillis) { IstTime.fromEpochMillis(nextFireMillis) }
      val nextAlertSummary =
        "${occDate.formatCompactWithWeekday(referenceYear = todayYear)}, ${occTime.format12Hour()}"
      val isBirthdayCategory = state.category == ReminderCategory.BIRTHDAY
      val isYearKnownCategory =
        state.category == ReminderCategory.BIRTHDAY || state.category == ReminderCategory.ANNIVERSARY

      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .animateContentSize(tween(durationMillis = RemindlyTokens.Motion.EXPAND_DURATION_MS))
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // 1. Essential: Name / Title (auto-focused on New reminder)
        val titleInteraction = remember { MutableInteractionSource() }
        val titleFocused by titleInteraction.collectIsFocusedAsState()
        val underlineColor by
          animateColorAsState(
            targetValue =
              when {
                state.titleError != null -> palette.dangerColor
                titleFocused -> palette.primaryAccent
                else -> palette.textSecondary.copy(alpha = 0.35f)
              },
            animationSpec = tween(160),
            label = "title_underline_color",
          )
        val underlineHeight by
          animateDpAsState(
            targetValue = if (titleFocused || state.titleError != null) 2.dp else 1.dp,
            label = "title_underline_height",
          )

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
          Text(
            text =
              if (isBirthdayCategory) strings.nameFieldLabel.uppercase()
              else stringResource(R.string.field_title_label).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
          )
          Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            if (state.title.isEmpty()) {
              Text(
                text =
                  if (isBirthdayCategory) strings.nameFieldPlaceholder
                  else stringResource(R.string.field_title_placeholder),
                style =
                  MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = palette.textSecondary.copy(alpha = 0.65f),
              )
            }
            BasicTextField(
              value = state.title,
              onValueChange = viewModel::onTitleChanged,
              singleLine = true,
              interactionSource = titleInteraction,
              textStyle =
                MaterialTheme.typography.headlineSmall.copy(
                  fontSize = 21.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = palette.textPrimary,
                ),
              cursorBrush = SolidColor(palette.primaryAccent),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .focusRequester(titleFocusRequester)
                  .testTag("title_input"),
            )
          }
          Box(
            modifier = Modifier.fillMaxWidth().height(underlineHeight).background(underlineColor),
          )
          if (state.titleError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = state.titleError.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = palette.dangerColor,
            )
          }
        }

        // 2. Essential: Category (scrollable row with peek + active chip scrolls into view)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.field_category_label).uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 20.dp),
          )
          FadingSnapChipLazyRow(
            selectedIndex = ReminderCategory.entries.indexOf(state.category),
            listState = categoryRowState,
            contentPadding = PaddingValues(start = 20.dp, end = 36.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(ReminderCategory.entries, key = { it.name }) { cat ->
              val selected = state.category == cat
              val catStyle = categoryStyle(cat)
              GlassSurface(
                level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
                tintOverlay = if (selected) catStyle.contentColor else null,
                accentBorder = if (selected) catStyle.contentColor.copy(alpha = 0.65f) else null,
                onClick = { viewModel.onCategorySelected(cat) },
                modifier = Modifier.testTag("category_chip_${cat.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                  Icon(
                    imageVector = categoryIcon(cat),
                    contentDescription = null,
                    tint = if (selected) catStyle.contentColor else palette.textSecondary,
                    modifier = Modifier.size(16.dp),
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
        }

        // 2b. Optional Group selector (Office, College, School...)
        if (state.groups.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = strings.groupOptionalFieldLabel.uppercase(),
              style = MaterialTheme.typography.titleSmall,
              color = palette.textSecondary,
              modifier = Modifier.padding(horizontal = 20.dp),
            )
            val selectedGrpIdx =
              if (state.groupId == null) 0
              else (state.groups.indexOfFirst { it.id == state.groupId } + 1).coerceAtLeast(0)
            FadingSnapChipLazyRow(
              selectedIndex = selectedGrpIdx,
              listState = groupRowState,
              contentPadding = PaddingValues(start = 20.dp, end = 36.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              item(key = "editor_group_none") {
                val selected = state.groupId == null
                GlassSurface(
                  level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                  shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
                  tintOverlay = if (selected) palette.primaryAccent else null,
                  accentBorder = if (selected) palette.primaryAccent.copy(alpha = 0.55f) else null,
                  onClick = { viewModel.onGroupSelected(null) },
                  modifier = Modifier.testTag("editor_group_none"),
                ) {
                  Text(
                    text = strings.groupNoneLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) palette.primaryAccent else palette.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                  )
                }
              }
              items(state.groups, key = { it.id }) { grp ->
                val selected = state.groupId == grp.id
                val grpColor = GroupColorPreset.colorForKey(grp.colorKey)
                GlassSurface(
                  level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                  shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
                  tintOverlay = if (selected) grpColor else null,
                  accentBorder =
                    if (selected) grpColor.copy(alpha = 0.70f) else grpColor.copy(alpha = 0.28f),
                  onClick = { viewModel.onGroupSelected(grp.id) },
                  modifier = Modifier.testTag("editor_group_${grp.id}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                  ) {
                    Box(
                      modifier = Modifier.size(9.dp).clip(CircleShape).background(grpColor),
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

        // 3. Essential: Birthday Month+Day + optional "+ Add birth year" link OR standard Date card
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(RemindlyTokens.Radius.card),
            accentBorder = if (!state.hasCustomDate) palette.primaryAccent.copy(alpha = 0.40f) else null,
            onClick = {
              if (isBirthdayCategory) showBirthdayPicker = true else showDatePicker = true
            },
            modifier = Modifier.fillMaxWidth().testTag("date_picker_row"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(15.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.CalendarMonth,
                  contentDescription = null,
                  tint = palette.primaryAccent,
                  modifier = Modifier.size(20.dp),
                )
                Column {
                  Text(
                    text =
                      if (isBirthdayCategory) strings.selectBirthdayTitle.uppercase()
                      else stringResource(R.string.field_date_label).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                  )
                  Text(
                    text =
                      when {
                        !state.hasCustomDate -> strings.selectDayAndMonth
                        isBirthdayCategory && !state.yearKnown -> state.date.formatDayMonth()
                        isBirthdayCategory -> state.date.formatShort()
                        else -> state.date.formatWithWeekday()
                      },
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    color = if (state.hasCustomDate) palette.textPrimary else palette.textSecondary,
                  )
                }
              }
              Text(
                text = strings.tapToCustomize,
                style = MaterialTheme.typography.labelMedium,
                color = palette.primaryAccent,
              )
            }
          }

          if (isBirthdayCategory) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.repeatAlwaysYearlyHint,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
              if (state.hasCustomDate || state.yearKnown) {
                Text(
                  text = if (state.yearKnown) strings.removeYearLink else strings.addYearLink,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.primaryAccent,
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .clickable {
                        if (state.yearKnown) {
                          viewModel.onYearKnownChanged(false)
                        } else {
                          viewModel.onYearKnownChanged(true)
                          showBirthdayPicker = true
                        }
                      }
                      .padding(horizontal = 8.dp, vertical = 6.dp)
                      .testTag("add_year_link"),
                )
              }
            }
          } else if (isYearKnownCategory) {
            GlassSurface(
              level = GlassLevel.CARD,
              shape = RoundedCornerShape(RemindlyTokens.Radius.card),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                  Text(
                    text = "Year known",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                  )
                  Text(
                    text = "Shows years completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                  )
                }
                GlassSwitch(
                  checked = state.yearKnown,
                  onCheckedChange = viewModel::onYearKnownChanged,
                  modifier = Modifier.testTag("year_known_switch"),
                )
              }
            }
          }
        }

        // 4. Repeat Rule (Hidden for Birthdays since Birthdays always repeat yearly)
        if (!isBirthdayCategory) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.field_repeat_label).uppercase(),
              style = MaterialTheme.typography.titleSmall,
              color = palette.textSecondary,
              modifier = Modifier.padding(horizontal = 20.dp),
            )

            FadingSnapChipLazyRow(
              selectedIndex = RepeatRuleType.entries.indexOf(state.repeatRule),
              listState = repeatRowState,
              contentPadding = PaddingValues(start = 20.dp, end = 36.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(RepeatRuleType.entries, key = { it.name }) { rule ->
                val selected = state.repeatRule == rule
                GlassSurface(
                  level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
                  shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
                  tintOverlay = if (selected) palette.primaryAccent else null,
                  accentBorder = if (selected) palette.primaryAccent.copy(alpha = 0.6f) else null,
                  onClick = { viewModel.onRepeatRuleSelected(rule) },
                  modifier = Modifier.testTag("repeat_chip_${rule.name.lowercase()}"),
                ) {
                  Text(
                    text = repeatRuleLabel(rule),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) palette.primaryAccent else palette.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                  )
                }
              }
            }

          AnimatedVisibility(
            visible = state.repeatRule == RepeatRuleType.WEEKLY,
            enter = fadeIn(tween(160)) + expandVertically(tween(180)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
            modifier = Modifier.padding(horizontal = 20.dp),
          ) {
            GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(16.dp)) {
              Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                  text = "Repeat on",
                  style = MaterialTheme.typography.labelMedium,
                  color = palette.textSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Weekday.entries.forEach { day ->
                    val selected = day in state.selectedWeekdays
                    val dayBg by
                      animateColorAsState(
                        targetValue =
                          if (selected) palette.primaryAccent
                          else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.12f else 0.6f),
                        animationSpec = tween(160),
                        label = "weekday_bg",
                      )
                    val dayBorder by
                      animateColorAsState(
                        targetValue = if (selected) palette.primaryAccent else palette.glassBorderBottom,
                        animationSpec = tween(160),
                        label = "weekday_border",
                      )
                    val dayFg by
                      animateColorAsState(
                        targetValue = if (selected) palette.onPrimaryAccent else palette.textPrimary,
                        animationSpec = tween(160),
                        label = "weekday_fg",
                      )
                    Box(
                      modifier =
                        Modifier.size(40.dp)
                          .clip(RoundedCornerShape(12.dp))
                          .background(dayBg)
                          .border(
                            width = 1.dp,
                            color = dayBorder,
                            shape = RoundedCornerShape(12.dp),
                          )
                          .clickable { viewModel.onWeekdayToggled(day) }
                          .testTag("weekday_${day.name.lowercase()}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = day.shortLabel.take(1),
                        style = MaterialTheme.typography.labelLarge,
                        color = dayFg,
                      )
                    }
                  }
                }
              }
            }
          }

          AnimatedVisibility(
            visible = state.repeatRule == RepeatRuleType.EVERY_N_DAYS,
            enter = fadeIn(tween(160)) + expandVertically(tween(180)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
            modifier = Modifier.padding(horizontal = 20.dp),
          ) {
            GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Repeat interval",
                  style = MaterialTheme.typography.bodyLarge,
                  color = palette.textPrimary,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  IconButton(
                    onClick = { viewModel.onRepeatIntervalChanged(state.repeatInterval - 1) },
                    enabled = state.repeatInterval > 1,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("interval_minus"),
                  ) {
                    Icon(
                      Icons.Rounded.Remove,
                      contentDescription = "Decrease days",
                      tint = palette.textPrimary,
                    )
                  }
                  Text(
                    text =
                      if (state.repeatInterval == 1) "1 day"
                      else "${state.repeatInterval} days",
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    color = palette.textPrimary,
                  )
                  IconButton(
                    onClick = { viewModel.onRepeatIntervalChanged(state.repeatInterval + 1) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("interval_plus"),
                  ) {
                    Icon(
                      Icons.Rounded.Add,
                      contentDescription = "Increase days",
                      tint = palette.textPrimary,
                    )
                  }
                }
              }
            }
          }
        }
      }

        // Show "Next alert: ..." strictly when a future occurrence exists
        if (showNextAlertBanner) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(RemindlyTokens.Radius.card),
            tintOverlay = palette.primaryAccent,
            accentBorder = palette.primaryAccent.copy(alpha = 0.35f),
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("live_preview_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = palette.primaryAccent,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.nextAlertLabel(nextAlertSummary),
                style = MaterialTheme.typography.bodyMedium.tabular().copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
                softWrap = true,
              )
            }
          }
        }

        // 5. Collapsible Advanced Section: Specific time, When to remind you (deduplicated & clean), Notes
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(16.dp),
            onClick = { advancedExpanded = !advancedExpanded },
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("editor_advanced_toggle"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = strings.advancedSection,
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.textPrimary,
                )
                Text(
                  text = strings.advancedSectionSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
              Icon(
                imageVector =
                  if (advancedExpanded) Icons.Rounded.KeyboardArrowUp
                  else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = palette.textSecondary,
              )
            }
          }

          AnimatedVisibility(
            visible = advancedExpanded,
            enter = fadeIn(tween(160)) + expandVertically(tween(180)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              // Specific time switch + time picker row
              GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                  Row(
                    modifier =
                      Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                      Text(
                        text = stringResource(R.string.field_specific_time_toggle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textPrimary,
                      )
                      Text(
                        text =
                          if (state.hasExplicitTime) "Fires at ${state.time.format12Hour()}"
                          else "Date-only • uses ${state.defaultTime.format12Hour()}",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = palette.textSecondary,
                      )
                    }
                    GlassSwitch(
                      checked = state.hasExplicitTime,
                      onCheckedChange = viewModel::onExplicitTimeToggled,
                      modifier = Modifier.testTag("specific_time_switch"),
                    )
                  }

                  AnimatedVisibility(visible = state.hasExplicitTime) {
                    Column {
                      Box(
                        modifier =
                          Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(1.dp)
                            .background(palette.glassBorderBottom),
                      )
                      Row(
                        modifier =
                          Modifier.fillMaxWidth()
                            .clickable { showTimePicker = true }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("time_picker_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = palette.primaryAccent,
                            modifier = Modifier.size(18.dp),
                          )
                          Text(
                            text = stringResource(R.string.field_time_label),
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textPrimary,
                          )
                        }
                        Text(
                          text = state.time.format12Hour(),
                          style = MaterialTheme.typography.titleMedium.tabular(),
                          color = palette.primaryAccent,
                        )
                      }
                    }
                  }
                }
              }

              // Reusable When to remind you checklist
              WhenToRemindYouEditor(
                offsets = state.offsets,
                effectiveTime = effectiveTime,
                defaultDate = state.date,
                defaultChannel = state.prefs.defaultDeliveryChannel,
                onOffsetsChanged = viewModel::onOffsetsUpdated,
                testTagPrefix = "offset",
              )

              // Notes field inside Advanced
              GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(16.dp)) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = stringResource(R.string.field_note_label).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                  )
                  Box(modifier = Modifier.fillMaxWidth()) {
                    if (state.note.isEmpty()) {
                      Text(
                        text = stringResource(R.string.field_note_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textSecondary.copy(alpha = 0.65f),
                      )
                    }
                    BasicTextField(
                      value = state.note,
                      onValueChange = viewModel::onNoteChanged,
                      minLines = 2,
                      maxLines = 4,
                      textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                      cursorBrush = SolidColor(palette.primaryAccent),
                      modifier = Modifier.fillMaxWidth().testTag("note_input"),
                    )
                  }
                }
              }

              Text(
                text = strings.timezoneAdvancedLabel(AppTimeZone.defaultZone().id),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp),
              )
            }
          }
        }

        // Active / Paused Switch (edit mode)
        if (state.isEditMode) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                  text = stringResource(R.string.field_active_toggle),
                  style = MaterialTheme.typography.bodyLarge,
                  color = palette.textPrimary,
                )
                Text(
                  text =
                    if (state.isActive) "Active and scheduled"
                    else "Paused until you resume it",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
              GlassSwitch(
                checked = state.isActive,
                onCheckedChange = viewModel::onActiveToggled,
                modifier = Modifier.testTag("active_switch"),
              )
            }
          }
        }

        // Single Occurrence Actions (edit mode)
        if (state.isEditMode && state.repeatRule != RepeatRuleType.NONE) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(16.dp),
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("single_occurrence_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "THIS OCCURRENCE ONLY",
                style = MaterialTheme.typography.titleSmall,
                color = palette.textSecondary,
              )
              Text(
                text =
                  if (state.activeOverrideOriginalEpochMillis != null)
                    "Moved once without changing your future repeat schedule."
                  else "Skip or reschedule only the current occurrence without changing the series.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GlassPillButton(
                  text = "Skip once",
                  icon = Icons.Outlined.SkipNext,
                  isPrimary = false,
                  onClick = viewModel::skipThisOccurrence,
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  modifier = Modifier.weight(1f).testTag("editor_skip_once_button"),
                )
                GlassPillButton(
                  text = "Move once",
                  icon = Icons.Outlined.EditCalendar,
                  isPrimary = false,
                  onClick = { showMoveOccDatePicker = true },
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  modifier = Modifier.weight(1f).testTag("editor_move_once_button"),
                )
              }
            }
          }
        }

        // Send wish quick action when editing Birthday or Anniversary
        if (
          state.isEditMode &&
            (state.category == ReminderCategory.BIRTHDAY ||
              state.category == ReminderCategory.ANNIVERSARY)
        ) {
          GlassPillButton(
            text = strings.sendWish,
            icon = Icons.Outlined.CardGiftcard,
            isPrimary = false,
            onClick = { showSendWishDialog = true },
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("editor_send_wish_button"),
          )
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }

    // Pinned 56dp Gradient Bottom Save CTA Footer with clear disabled hint
    GlassSurface(
      level = GlassLevel.BAR,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val hintText =
          when {
            state.title.isBlank() -> strings.enterNameToSave
            !state.hasCustomDate -> strings.selectDateToSave
            else -> null
          }
        if (hintText != null && !state.isLoading) {
          Text(
            text = hintText,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            maxLines = 1,
            modifier = Modifier.testTag("save_disabled_hint"),
          )
        }
        val saveLabel =
          stringResource(if (state.isEditMode) R.string.action_update else R.string.action_save)
        val canSave =
          state.title.isNotBlank() &&
            state.hasCustomDate &&
            !state.isSaving &&
            !state.isLoading &&
            !savedConfirmation
        GlassPillButton(
          text = if (savedConfirmation) strings.done else saveLabel,
          icon = if (savedConfirmation) Icons.Rounded.Check else null,
          isPrimary = true,
          enabled = canSave,
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.save()
          },
          modifier = Modifier.fillMaxWidth().height(56.dp).testTag("save_reminder_button"),
        )
      }
    }
  }

  if (showBirthdayPicker) {
    BirthdayMonthDayPickerDialog(
      initialMonth = state.date.month,
      initialDay = state.date.day,
      initialYearKnown = state.yearKnown,
      initialYear = state.date.year,
      onSelected = { m, d, yk, y -> viewModel.onBirthdayDateSelected(m, d, yk, y) },
      onDismiss = { showBirthdayPicker = false },
    )
  }

  if (showDatePicker) {
    IstDatePickerDialog(
      initialDate = state.date,
      onDateSelected = viewModel::onDateSelected,
      onDismiss = { showDatePicker = false },
    )
  }

  if (showTimePicker) {
    IstTimePickerDialog(
      initialTime = state.time,
      onTimeSelected = viewModel::onTimeSelected,
      onDismiss = { showTimePicker = false },
    )
  }

  if (showMoveOccDatePicker) {
    IstDatePickerDialog(
      initialDate = state.date,
      onDateSelected = { pickedDate ->
        showMoveOccDatePicker = false
        moveOccPendingDate = pickedDate
      },
      onDismiss = { showMoveOccDatePicker = false },
    )
  }

  val pendingMoveDate = moveOccPendingDate
  if (pendingMoveDate != null) {
    IstTimePickerDialog(
      initialTime = if (state.hasExplicitTime) state.time else state.defaultTime,
      title = "Move occurrence time",
      onTimeSelected = { pickedTime ->
        viewModel.moveThisOccurrence(pendingMoveDate, pickedTime)
        moveOccPendingDate = null
      },
      onDismiss = { moveOccPendingDate = null },
    )
  }

  if (showDeleteConfirm) {
    Dialog(onDismissRequest = { showDeleteConfirm = false }) {
      GlassSurface(
        level = GlassLevel.DIALOG,
        shape = RoundedCornerShape(24.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = strings.deleteConfirmTitle,
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
          )
          Text(
            text = strings.deleteConfirmBody(state.title),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GlassPillButton(
              text = strings.cancel,
              isPrimary = false,
              onClick = { showDeleteConfirm = false },
              modifier = Modifier.weight(1f),
            )
            GlassPillButton(
              text = strings.delete,
              isPrimary = true,
              onClick = {
                showDeleteConfirm = false
                viewModel.delete()
              },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }

  if (showSendWishDialog) {
    val wishReminder =
      remember(state) {
        Reminder(
          id = state.reminderId ?: 0L,
          title = state.title.trim().ifEmpty { "Friend" },
          category = state.category,
          anchorYear = state.date.year,
          anchorMonth = state.date.month,
          anchorDay = state.date.day,
          yearKnown = state.yearKnown,
          nextOccurrenceEpochMillis = state.previewOccurrenceMillis(System.currentTimeMillis()),
        )
      }
    SendWishBottomSheet(
      reminder = wishReminder,
      onDismiss = { showSendWishDialog = false },
    )
  }
}

private fun repeatRuleLabel(rule: RepeatRuleType): String =
  when (rule) {
    RepeatRuleType.NONE -> "One-time"
    RepeatRuleType.DAILY -> "Daily"
    RepeatRuleType.WEEKLY -> "Weekly"
    RepeatRuleType.MONTHLY -> "Monthly"
    RepeatRuleType.YEARLY -> "Yearly"
    RepeatRuleType.EVERY_N_DAYS -> "Every N days"
  }
