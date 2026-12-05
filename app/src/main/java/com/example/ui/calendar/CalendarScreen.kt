package com.example.ui.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.Reminder
import com.example.domain.model.UserPreferences
import com.example.domain.time.IstDate
import com.example.domain.time.RecurrenceCalculator
import com.example.ui.components.CalendarWeekStrip
import com.example.ui.components.IstMonthCalendarGrid
import com.example.ui.components.ReminderCard
import com.example.ui.components.SendWishBottomSheet
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AmbientOrbBackground
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val MONTH_NAMES_FULL =
  listOf(
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December",
  )

@Composable
fun CalendarScreen(
  reminders: List<Reminder>,
  preferences: UserPreferences,
  nowMillis: Long,
  onEditReminder: (Long) -> Unit,
  onMarkDone: (Reminder) -> Unit,
  onTogglePause: (Reminder) -> Unit,
  onDelete: (Reminder) -> Unit,
  onAddOnDate: (IstDate) -> Unit = {},
  onScrolledChanged: (Boolean) -> Unit = {},
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val scope = rememberCoroutineScope()
  val dayListState = rememberLazyListState()

  val isDayListScrolled by remember {
    derivedStateOf {
      dayListState.firstVisibleItemIndex > 0 || dayListState.firstVisibleItemScrollOffset > 28
    }
  }
  var manualWeekCollapsed by remember { mutableStateOf(false) }
  val isWeekCollapsed = manualWeekCollapsed || isDayListScrolled

  LaunchedEffect(isDayListScrolled) {
    snapshotFlow { isDayListScrolled }
      .distinctUntilChanged()
      .collect { scrolled -> onScrolledChanged(scrolled) }
  }

  val todayDate = remember(nowMillis) { IstDate.today(nowMillis) }
  var selectedDate by remember { mutableStateOf(todayDate) }
  var deleteConfirmTarget by remember { mutableStateOf<Reminder?>(null) }
  var wishTarget by remember { mutableStateOf<Reminder?>(null) }

  val basePage = 1200
  val pagerState = rememberPagerState(initialPage = basePage, pageCount = { 2401 })

  fun monthForPage(page: Int): Pair<Int, Int> {
    val offsetMonths = page - basePage
    val totalMonths = (todayDate.year * 12 + (todayDate.month - 1)) + offsetMonths
    val year = Math.floorDiv(totalMonths, 12)
    val month = Math.floorMod(totalMonths, 12) + 1
    return year to month
  }

  val (currentYear, currentMonth) = monthForPage(pagerState.currentPage)
  val isViewingTodayMonthAndDay =
    selectedDate == todayDate && currentYear == todayDate.year && currentMonth == todayDate.month

  val currentMonthMap =
    remember(reminders, currentYear, currentMonth, preferences.defaultHour, preferences.defaultMinute) {
      RecurrenceCalculator.remindersByDayInMonth(
        reminders = reminders,
        year = currentYear,
        month = currentMonth,
        defaultHour = preferences.defaultHour,
        defaultMinute = preferences.defaultMinute,
      )
    }

  val selectedDayReminders =
    remember(reminders, selectedDate, preferences.defaultHour, preferences.defaultMinute) {
      val map =
        RecurrenceCalculator.remindersByDayInMonth(
          reminders = reminders,
          year = selectedDate.year,
          month = selectedDate.month,
          defaultHour = preferences.defaultHour,
          defaultMinute = preferences.defaultMinute,
        )
      map[selectedDate.day].orEmpty()
    }

  AmbientOrbBackground {
    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = RemindlyTokens.Spacing.xl),
      ) {
        Spacer(modifier = Modifier.height(RemindlyTokens.Spacing.md))

        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.navCalendar,
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
            )
            Text(
              text = todayDate.formatCompactWithWeekday(todayDate.year),
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (!isViewingTodayMonthAndDay) {
              GlassPillButton(
                text = strings.todayButton,
                isPrimary = false,
                onClick = {
                  selectedDate = todayDate
                  scope.launch { pagerState.animateScrollToPage(basePage) }
                },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("calendar_today_button"),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(RemindlyTokens.Spacing.md))

        // Collapsible Calendar Card: Full Month Grid -> 7-day Week Strip when scrolled
        GlassSurface(
          level = GlassLevel.CARD,
          shape = RoundedCornerShape(RemindlyTokens.Radius.card),
          modifier =
            Modifier
              .fillMaxWidth()
              .animateContentSize(tween(durationMillis = RemindlyTokens.Motion.EXPAND_DURATION_MS))
              .testTag("calendar_month_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(RemindlyTokens.Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              GlassIconButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Previous",
                size = 40.dp,
                onClick = {
                  if (isWeekCollapsed) {
                    selectedDate = selectedDate.plusDays(-7)
                  } else {
                    scope.launch {
                      pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                    }
                  }
                },
              )

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(RemindlyTokens.Radius.chip))
                    .clickable {
                      if (isDayListScrolled) {
                        scope.launch { dayListState.animateScrollToItem(0) }
                        manualWeekCollapsed = false
                      } else {
                        manualWeekCollapsed = !manualWeekCollapsed
                      }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("calendar_collapse_toggle"),
              ) {
                Text(
                  text =
                    if (isWeekCollapsed) {
                      "${MONTH_NAMES_FULL[selectedDate.month - 1]} ${selectedDate.year}"
                    } else {
                      "${MONTH_NAMES_FULL[currentMonth - 1]} $currentYear"
                    },
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = palette.textPrimary,
                )
                Icon(
                  imageVector =
                    if (isWeekCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                  contentDescription =
                    if (isWeekCollapsed) strings.calendarShowMonth else strings.calendarWeekCollapsed,
                  tint = palette.textSecondary,
                  modifier = Modifier.size(18.dp),
                )
              }

              GlassIconButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next",
                size = 40.dp,
                onClick = {
                  if (isWeekCollapsed) {
                    selectedDate = selectedDate.plusDays(7)
                  } else {
                    scope.launch {
                      pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(2400))
                    }
                  }
                },
              )
            }

            if (isWeekCollapsed) {
              val weekMaps =
                remember(reminders, selectedDate, preferences.defaultHour, preferences.defaultMinute) {
                  val start = selectedDate.plusDays(-selectedDate.weekday().ordinal)
                  (0..6).map { start.plusDays(it) }
                    .map { it.year to it.month }
                    .distinct()
                    .associateWith { (y, m) ->
                      RecurrenceCalculator.remindersByDayInMonth(
                        reminders = reminders,
                        year = y,
                        month = m,
                        defaultHour = preferences.defaultHour,
                        defaultMinute = preferences.defaultMinute,
                      )
                    }
                }
              CalendarWeekStrip(
                selectedDate = selectedDate,
                today = todayDate,
                dotColorsForDate = { date ->
                  weekMaps[date.year to date.month]
                    ?.get(date.day)
                    .orEmpty()
                    .take(3)
                    .map { rem ->
                      palette.calendarDotColors[rem.category] ?: palette.primaryAccent
                    }
                },
                hasOverflowForDate = { date ->
                  weekMaps[date.year to date.month]
                    ?.get(date.day)
                    .orEmpty()
                    .size > 3
                },
                onDateSelected = { selectedDate = it },
                modifier = Modifier.testTag("calendar_week_strip"),
              )
            } else {
              HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
              ) { page ->
                val (y, m) = monthForPage(page)
                val monthMap =
                  remember(reminders, y, m, preferences.defaultHour, preferences.defaultMinute) {
                    if (y == currentYear && m == currentMonth) {
                      currentMonthMap
                    } else {
                      RecurrenceCalculator.remindersByDayInMonth(
                        reminders = reminders,
                        year = y,
                        month = m,
                        defaultHour = preferences.defaultHour,
                        defaultMinute = preferences.defaultMinute,
                      )
                    }
                  }
                val dotColorsByDay =
                  remember(monthMap, palette) {
                    monthMap.mapValues { (_, list) ->
                      list.take(3).map { rem ->
                        palette.calendarDotColors[rem.category] ?: palette.primaryAccent
                      }
                    }
                  }
                val overflowDays =
                  remember(monthMap) {
                    monthMap.filterValues { it.size > 3 }.keys
                  }

                IstMonthCalendarGrid(
                  year = y,
                  month = m,
                  today = todayDate,
                  selectedDate = selectedDate,
                  dotColorsByDay = dotColorsByDay,
                  overflowDays = overflowDays,
                  onDaySelected = { day ->
                    selectedDate = IstDate(y, m, day)
                  },
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(RemindlyTokens.Spacing.md))

        // Selected Day List (scrolling it collapses the month grid above into a 7-day strip)
        LazyColumn(
          state = dayListState,
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(bottom = RemindlyTokens.Spacing.bottomNavClearance),
          verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
        ) {
          item(key = "selected_day_header") {
            Text(
              text = "${selectedDate.formatCompactWithWeekday(todayDate.year)} • ${selectedDayReminders.size}".uppercase(),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = palette.textSecondary,
              modifier = Modifier.padding(bottom = RemindlyTokens.Spacing.xs),
            )
          }

          if (selectedDayReminders.isEmpty()) {
            item(key = "selected_day_empty") {
              AnimatedContent(
                targetState = selectedDate,
                transitionSpec = {
                  fadeIn(tween(RemindlyTokens.Motion.EXPAND_DURATION_MS)) togetherWith
                    fadeOut(tween(RemindlyTokens.Motion.PRESS_DURATION_MS))
                },
                label = "calendar_empty_day",
              ) { targetDate ->
                GlassSurface(
                  level = GlassLevel.CARD,
                  shape = RoundedCornerShape(RemindlyTokens.Radius.card),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(RemindlyTokens.Spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.md),
                  ) {
                    Text(
                      text = strings.calendarEmptyDay,
                      style = MaterialTheme.typography.bodyMedium,
                      color = palette.textSecondary,
                    )
                    GlassPillButton(
                      text = strings.addOnThisDate,
                      isPrimary = false,
                      onClick = { onAddOnDate(targetDate) },
                      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                      modifier = Modifier.testTag("calendar_add_on_date_button"),
                    )
                  }
                }
              }
            }
          } else {
            items(
              items = selectedDayReminders,
              key = { "cal_rem_${selectedDate}_${it.id}" },
            ) { reminder ->
              val bucket = RecurrenceCalculator.classifyBucket(reminder, nowMillis)
              ReminderCard(
                reminder = reminder,
                bucket = bucket,
                nowMillis = nowMillis,
                onClick = { onEditReminder(reminder.id) },
                onMarkDone = { onMarkDone(reminder) },
                onTogglePause = { onTogglePause(reminder) },
                onDelete = { deleteConfirmTarget = reminder },
                onSendWish = { wishTarget = reminder },
              )
            }
          }
        }
      }
    }
  }

  val pendingDelete = deleteConfirmTarget
  if (pendingDelete != null) {
    Dialog(onDismissRequest = { deleteConfirmTarget = null }) {
      GlassSurface(
        level = GlassLevel.DIALOG,
        shape = RoundedCornerShape(RemindlyTokens.Radius.sheetTop),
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
            text = strings.deleteConfirmBody(pendingDelete.title),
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
              onClick = { deleteConfirmTarget = null },
              modifier = Modifier.weight(1f),
            )
            GlassPillButton(
              text = strings.delete,
              isPrimary = true,
              onClick = {
                onDelete(pendingDelete)
                deleteConfirmTarget = null
              },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }

  val currentWish = wishTarget
  if (currentWish != null) {
    SendWishBottomSheet(
      reminder = currentWish,
      onDismiss = { wishTarget = null },
    )
  }
}
