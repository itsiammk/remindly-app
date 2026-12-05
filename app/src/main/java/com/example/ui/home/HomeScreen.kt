package com.example.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.alarm.PermissionAndOemHelper
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderBucket
import com.example.domain.model.ReminderCategory
import com.example.domain.model.ReminderSortOption
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.domain.time.RecurrenceCalculator
import com.example.ui.components.IstDatePickerDialog
import com.example.ui.components.IstTimePickerDialog
import com.example.ui.components.ReminderCard
import com.example.ui.components.SendWishBottomSheet
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryStyle
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AmbientOrbBackground
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.LocalVisualPerformance
import com.example.ui.theme.RemindlyTokens
import com.example.ui.theme.SkeletonReminderPlaceholder
import com.example.ui.theme.tabular
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
  viewModel: HomeViewModel,
  onAddReminder: () -> Unit,
  onBulkAddReminder: () -> Unit = {},
  onImportContacts: () -> Unit = {},
  onEditReminder: (Long) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenReliabilityCheck: () -> Unit,
  onScrollMinimizedChanged: (Boolean) -> Unit = {},
  onScrolledChanged: (Boolean) -> Unit = {},
  showTopSettingsButton: Boolean = false,
  pendingDeletedReminder: Pair<Long, String>? = null,
  onPendingDeletedConsumed: () -> Unit = {},
) {
  val context = LocalContext.current
  val strings = LocalStrings.current
  val palette = LocalRemindlyPalette.current
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val focusManager = LocalFocusManager.current
  val listState = rememberLazyListState()
  val filterChipRowState = rememberLazyListState()

  var showSortMenu by remember { mutableStateOf(false) }
  var permissionsOk by remember { mutableStateOf(true) }
  var moveDateTarget by remember { mutableStateOf<Reminder?>(null) }
  var moveTimeTarget by remember { mutableStateOf<Pair<Reminder, IstDate>?>(null) }
  var deleteConfirmTargets by remember { mutableStateOf<List<Reminder>?>(null) }
  var wishTarget by remember { mutableStateOf<Reminder?>(null) }
  var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

  val isSelectionMode = selectedIds.isNotEmpty()
  BackHandler(enabled = isSelectionMode) {
    selectedIds = emptySet()
  }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    viewModel.refreshNow()
    permissionsOk = PermissionAndOemHelper.inspectStatus(context).allCoreChecksPassed
  }

  // Track vertical scroll state to transition bottom navbar to dark surface
  var prevIndex by remember { mutableIntStateOf(0) }
  var prevOffset by remember { mutableIntStateOf(0) }
  LaunchedEffect(listState) {
    snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
      .distinctUntilChanged()
      .collect { (idx, off) ->
        val isScrolled = idx > 0 || off > 12
        onScrolledChanged(isScrolled)
        if (idx == 0 && off < 20) {
          onScrollMinimizedChanged(false)
        } else if (idx > prevIndex || (idx == prevIndex && off > prevOffset + 24)) {
          onScrollMinimizedChanged(true)
        } else if (idx < prevIndex || (idx == prevIndex && off < prevOffset - 24)) {
          onScrollMinimizedChanged(false)
        }
        prevIndex = idx
        prevOffset = off
      }
  }

  val readyState = state as? HomeUiState.Ready

  // Always keep selected category chip scrolled into full view
  LaunchedEffect(readyState?.selectedCategory) {
    val selectedCat = readyState?.selectedCategory
    val targetIdx =
      if (selectedCat == null) 0 else ReminderCategory.entries.indexOf(selectedCat) + 1
    if (targetIdx >= 0) {
      filterChipRowState.animateScrollToItem(targetIdx)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        is HomeEvent.DeletedWithUndo -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Deleted \"${event.title}\"",
              actionLabel = strings.undo,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoDelete(event.reminderId)
          }
        }
        is HomeEvent.CompletedOneTimeWithUndo -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Completed \"${event.title}\"",
              actionLabel = strings.undo,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoCompleteOneTime(event.reminderId)
          }
        }
        is HomeEvent.CompletedRecurring -> {
          snackbarHostState.showSnackbar(
            message = "\"${event.title}\" done • Next: ${event.nextDateFormatted}",
            duration = SnackbarDuration.Short,
          )
        }
        is HomeEvent.WishedWithUndo -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "${strings.wished}: \"${event.previousState.title}\"",
              actionLabel = strings.undo,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoMarkWished(event.previousState)
          }
        }
        is HomeEvent.SkippedOccurrenceWithUndo -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Skipped once • Next: ${event.nextDateFormatted}",
              actionLabel = strings.undo,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoOccurrenceOverride(event.previousState)
          }
        }
        is HomeEvent.MovedOccurrenceWithUndo -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Moved once to ${event.movedDateTimeFormatted}",
              actionLabel = strings.undo,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoOccurrenceOverride(event.previousState)
          }
        }
        is HomeEvent.BulkAdded -> {
          snackbarHostState.showSnackbar(
            message = strings.bulkAddedSnackbar(event.count),
            duration = SnackbarDuration.Short,
          )
        }
      }
    }
  }

  LaunchedEffect(pendingDeletedReminder) {
    val deleted = pendingDeletedReminder ?: return@LaunchedEffect
    onPendingDeletedConsumed()
    val result =
      snackbarHostState.showSnackbar(
        message = "Deleted \"${deleted.second}\"",
        actionLabel = strings.undo,
        duration = SnackbarDuration.Short,
      )
    if (result == SnackbarResult.ActionPerformed) {
      viewModel.undoDelete(deleted.first)
    }
  }

  AmbientOrbBackground {
    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      val ready = state as? HomeUiState.Ready
      val allReadyItems =
        remember(ready?.sections) { ready?.sections?.flatMap { it.items }.orEmpty() }

      val todayBirthdayHero =
        remember(ready?.sections) {
          ready?.sections
            ?.firstOrNull { it.bucket == ReminderBucket.TODAY }
            ?.items
            ?.firstOrNull { it.category == ReminderCategory.BIRTHDAY && it.isActive && !it.isCompleted }
        }

      val nextUpHero =
        remember(ready?.sections) {
          ready?.sections
            ?.filter { it.bucket != ReminderBucket.PAUSED }
            ?.flatMap { it.items }
            ?.filter { it.isActive && !it.isCompleted }
            ?.minByOrNull { it.nextOccurrenceEpochMillis }
        }

      val activeHero = todayBirthdayHero ?: nextUpHero

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .animateContentSize(tween(durationMillis = RemindlyTokens.Motion.EXPAND_DURATION_MS)),
      ) {
        // Contextual Multi-select Bar OR Compact Greeting + 1-line Summary Header
        if (isSelectionMode && ready != null) {
          GlassSurface(
            level = GlassLevel.BAR,
            shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
            tintOverlay = palette.primaryAccent,
            accentBorder = palette.primaryAccent.copy(alpha = 0.45f),
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = RemindlyTokens.Spacing.xl, vertical = RemindlyTokens.Spacing.sm),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                IconButton(
                  onClick = { selectedIds = emptySet() },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear selection",
                    tint = palette.textPrimary,
                  )
                }
                Text(
                  text = strings.selectedCountLabel(selectedIds.size),
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.textPrimary,
                )
              }

              IconButton(
                onClick = {
                  val allIds = allReadyItems.map { it.id }.toSet()
                  selectedIds = if (selectedIds.size == allIds.size) emptySet() else allIds
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DoneAll,
                  contentDescription = "Select all",
                  tint = palette.primaryAccent,
                )
              }
            }
          }
        } else {
          val nowMillis = ready?.nowMillis ?: System.currentTimeMillis()
          val localHour = remember(nowMillis) { IstTime.fromEpochMillis(nowMillis).hour }
          val greeting =
            when (localHour) {
              in 5..11 -> "Good morning"
              in 12..16 -> "Good afternoon"
              in 17..20 -> "Good evening"
              else -> "Good night"
            }
          val summaryText =
            if (ready != null) {
              strings.todayMonthSummary(ready.todayCount, ready.thisMonthCount)
            } else {
              IstDate.today(nowMillis).formatWithWeekday()
            }

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(
                  start = RemindlyTokens.Spacing.xl,
                  end = RemindlyTokens.Spacing.xl,
                  top = RemindlyTokens.Spacing.md,
                  bottom = RemindlyTokens.Spacing.xs,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f).padding(end = 8.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = greeting,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                softWrap = true,
              )
              Text(
                text = summaryText,
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = palette.primaryAccent,
                softWrap = true,
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box {
                GlassIconButton(
                  icon = Icons.AutoMirrored.Rounded.Sort,
                  contentDescription = stringResource(R.string.sort_label),
                  size = 42.dp,
                  onClick = { showSortMenu = true },
                  modifier = Modifier.testTag("sort_button"),
                )

                DropdownMenu(
                  expanded = showSortMenu,
                  onDismissRequest = { showSortMenu = false },
                  containerColor = palette.dialogSolidFallback,
                  shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
                  border = BorderStroke(1.dp, palette.glassBorderBottom),
                ) {
                  ReminderSortOption.entries.forEach { option ->
                    DropdownMenuItem(
                      text = { Text(option.label, color = palette.textPrimary) },
                      trailingIcon = {
                        if (ready?.sortOption == option) {
                          Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = palette.primaryAccent,
                          )
                        }
                      },
                      onClick = {
                        viewModel.onSortOptionSelected(option)
                        showSortMenu = false
                      },
                    )
                  }
                }
              }

              if (showTopSettingsButton) {
                GlassIconButton(
                  icon = Icons.Outlined.Settings,
                  contentDescription = stringResource(R.string.nav_settings),
                  size = 42.dp,
                  onClick = onOpenSettings,
                  modifier = Modifier.testTag("settings_button"),
                )
              }
            }
          }
        }

        // Compact Search Bar
        AnimatedVisibility(
          visible = ready != null && (ready.totalCount > 0 || ready.searchQuery.isNotEmpty()),
          enter = fadeIn(tween(RemindlyTokens.Motion.EXPAND_DURATION_MS)) + expandVertically(),
          exit = fadeOut(tween(RemindlyTokens.Motion.PRESS_DURATION_MS)) + shrinkVertically(),
        ) {
          GlassSurface(
            level = GlassLevel.BAR,
            shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = RemindlyTokens.Spacing.xl, vertical = RemindlyTokens.Spacing.xs),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = strings.searchReminders,
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp),
              )
              Box(modifier = Modifier.weight(1f)) {
                val queryText = ready?.searchQuery.orEmpty()
                if (queryText.isEmpty()) {
                  Text(
                    text = strings.searchPlaceholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                  )
                }
                BasicTextField(
                  value = queryText,
                  onValueChange = viewModel::onSearchQueryChanged,
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
                  cursorBrush = SolidColor(palette.primaryAccent),
                  keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                  keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                  modifier = Modifier.fillMaxWidth().testTag("search_input"),
                )
              }
              if (!ready?.searchQuery.isNullOrEmpty()) {
                IconButton(
                  onClick = { viewModel.onSearchQueryChanged("") },
                  modifier = Modifier.size(28.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = strings.clearSearch,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }

        // Scrollable Category Filter Pills with peek & automatic scroll into full view
        if (ready != null && (ready.totalCount > 0 || ready.selectedCategory != null)) {
          val categories = remember { ReminderCategory.entries }
          LazyRow(
            state = filterChipRowState,
            modifier = Modifier.fillMaxWidth().padding(vertical = RemindlyTokens.Spacing.xs),
            contentPadding =
              PaddingValues(start = RemindlyTokens.Spacing.xl, end = RemindlyTokens.Spacing.xxxl),
            horizontalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
          ) {
            item(key = "filter_all") {
              GlassFilterPill(
                label = strings.filterAll,
                selected = ready.selectedCategory == null,
                onClick = { viewModel.onCategorySelected(null) },
                modifier = Modifier.testTag("filter_chip_all"),
              )
            }
            itemsIndexed(categories, key = { _, cat -> cat.name }) { _, category ->
              val selected = ready.selectedCategory == category
              GlassFilterPill(
                label = strings.categoryName(category),
                icon = categoryIcon(category),
                selected = selected,
                onClick = { viewModel.onCategorySelected(category) },
                modifier = Modifier.testTag("filter_chip_${category.name.lowercase()}"),
              )
            }
          }
        }

        // Subtle Reliability Banner
        if (!permissionsOk && ready != null && ready.totalCount > 0) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
            tintOverlay = palette.dangerColor,
            accentBorder = palette.dangerColor.copy(alpha = 0.48f),
            onClick = onOpenReliabilityCheck,
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = RemindlyTokens.Spacing.xl, vertical = RemindlyTokens.Spacing.xs)
                .testTag("home_reliability_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = strings.alarmPermissionBanner,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f).padding(end = 10.dp),
              )
              Text(
                text = strings.fix,
                style = MaterialTheme.typography.labelLarge,
                color = palette.dangerColor,
              )
            }
          }
        }

        // Main Content Area
        when (val uiState = state) {
          HomeUiState.Loading -> {
            SkeletonReminderPlaceholder(modifier = Modifier.fillMaxSize())
          }

          is HomeUiState.Ready -> {
            if (uiState.sections.isEmpty()) {
              val hasActiveFilters =
                uiState.searchQuery.isNotBlank() || uiState.selectedCategory != null
              HomeEmptyState(
                hasActiveFilters = hasActiveFilters,
                onAddReminder = onAddReminder,
                onBulkAddReminder = onBulkAddReminder,
                onImportContacts = onImportContacts,
                onClearFilters = viewModel::clearFilters,
              )
            } else {
              val showHero =
                activeHero != null &&
                  !isSelectionMode &&
                  uiState.searchQuery.isBlank() &&
                  uiState.selectedCategory == null

              val listSections =
                remember(uiState.sections, showHero, activeHero?.id) {
                  if (!showHero || activeHero == null) {
                    uiState.sections
                  } else {
                    uiState.sections.mapNotNull { section ->
                      val filteredItems = section.items.filterNot { it.id == activeHero.id }
                      if (filteredItems.isEmpty()) null else section.copy(items = filteredItems)
                    }
                  }
                }

              LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                  PaddingValues(
                    start = RemindlyTokens.Spacing.xl,
                    end = RemindlyTokens.Spacing.xl,
                    top = RemindlyTokens.Spacing.xs,
                    bottom = RemindlyTokens.Spacing.bottomNavClearance,
                  ),
                verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
              ) {
                if (showHero && todayBirthdayHero != null) {
                  item(key = "hero_today_birthday") {
                    val todayEpochDay = IstDate.today(uiState.nowMillis).toEpochDay()
                    val perf = LocalVisualPerformance.current
                    TodayBirthdayHeroCard(
                      reminder = todayBirthdayHero,
                      playConfetti =
                        uiState.shouldPlayDailyConfetti &&
                          !perf.reducedMotion &&
                          !perf.lowPowerVisuals,
                      onConfettiFinished = { viewModel.markConfettiShownToday(todayEpochDay) },
                      onSendWish = { wishTarget = todayBirthdayHero },
                      onMarkWished = { viewModel.markDone(todayBirthdayHero) },
                      onClick = { onEditReminder(todayBirthdayHero.id) },
                    )
                  }
                } else if (showHero && nextUpHero != null) {
                  item(key = "hero_next_up") {
                    HeroNextUpCard(
                      reminder = nextUpHero,
                      nowMillis = uiState.nowMillis,
                      onClick = { onEditReminder(nextUpHero.id) },
                    )
                  }
                }

                listSections.forEach { section ->
                  stickyHeader(key = "header_${section.sectionKey}") {
                    SectionStickyHeader(
                      title =
                        if (section.bucket == ReminderBucket.LATER) section.title
                        else strings.bucketTitle(section.bucket),
                      count = section.items.size,
                      isToday = section.bucket == ReminderBucket.TODAY,
                      isMissed = section.bucket == ReminderBucket.MISSED,
                    )
                  }

                  items(
                    items = section.items,
                    key = { "reminder_${it.id}" },
                  ) { reminder ->
                    val isSelected = reminder.id in selectedIds
                    ReminderCard(
                      reminder = reminder,
                      bucket = section.bucket,
                      nowMillis = uiState.nowMillis,
                      isSelectionMode = isSelectionMode,
                      isSelected = isSelected,
                      onClick = {
                        if (isSelectionMode) {
                          selectedIds =
                            if (isSelected) selectedIds - reminder.id else selectedIds + reminder.id
                        } else {
                          onEditReminder(reminder.id)
                        }
                      },
                      onLongPress = {
                        selectedIds = selectedIds + reminder.id
                      },
                      onMarkDone = { viewModel.markDone(reminder) },
                      onTogglePause = { viewModel.togglePause(reminder) },
                      onDelete = { deleteConfirmTargets = listOf(reminder) },
                      onSkipOccurrence = { viewModel.skipOccurrence(reminder) },
                      onMoveOccurrence = { moveDateTarget = reminder },
                      onSendWish = { wishTarget = reminder },
                      modifier = Modifier.animateItem(),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Contextual Floating Bulk Action Bar when multi-selecting
      AnimatedVisibility(
        visible = isSelectionMode && ready != null,
        enter = fadeIn(tween(RemindlyTokens.Motion.PRESS_DURATION_MS)),
        exit = fadeOut(tween(RemindlyTokens.Motion.PRESS_DURATION_MS)),
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 20.dp, vertical = 96.dp),
      ) {
        val chosenItems = allReadyItems.filter { it.id in selectedIds }
        GlassSurface(
          level = GlassLevel.BAR,
          shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
          modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(
              onClick = {
                chosenItems.forEach { viewModel.markDone(it) }
                selectedIds = emptySet()
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = palette.successColor,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.done, color = palette.textPrimary)
            }

            TextButton(
              onClick = {
                chosenItems.forEach { viewModel.togglePause(it) }
                selectedIds = emptySet()
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Outlined.PauseCircle,
                contentDescription = null,
                tint = palette.primaryAccent,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.pause, color = palette.textPrimary)
            }

            TextButton(
              onClick = { deleteConfirmTargets = chosenItems },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("bulk_delete_selected_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = palette.dangerColor,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.delete, color = palette.dangerColor)
            }
          }
        }
      }

      // Snackbar positioned clearly above the floating glass bottom bar
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 94.dp, start = 16.dp, end = 16.dp),
      )
    }
  }

  val targetForDate = moveDateTarget
  if (targetForDate != null) {
    val initialDate = IstDate.fromEpochMillis(targetForDate.nextOccurrenceEpochMillis)
    IstDatePickerDialog(
      initialDate = initialDate,
      onDateSelected = { pickedDate ->
        moveDateTarget = null
        moveTimeTarget = targetForDate to pickedDate
      },
      onDismiss = { moveDateTarget = null },
    )
  }

  val targetForTime = moveTimeTarget
  if (targetForTime != null) {
    val (targetReminder, pickedDate) = targetForTime
    val initialTime = IstTime.fromEpochMillis(targetReminder.nextOccurrenceEpochMillis)
    IstTimePickerDialog(
      initialTime = initialTime,
      title = "Move occurrence time",
      onTimeSelected = { pickedTime ->
        viewModel.moveOccurrence(targetReminder, pickedDate, pickedTime)
        moveTimeTarget = null
      },
      onDismiss = { moveTimeTarget = null },
    )
  }

  val pendingDeletes = deleteConfirmTargets
  if (!pendingDeletes.isNullOrEmpty()) {
    Dialog(onDismissRequest = { deleteConfirmTargets = null }) {
      GlassSurface(
        level = GlassLevel.DIALOG,
        shape = RoundedCornerShape(RemindlyTokens.Radius.sheetTop),
        modifier = Modifier.testTag("home_delete_confirm_dialog"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text =
              if (pendingDeletes.size == 1) strings.deleteConfirmTitle
              else strings.deleteMultipleConfirmTitle(pendingDeletes.size),
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
          )
          Text(
            text =
              if (pendingDeletes.size == 1) strings.deleteConfirmBody(pendingDeletes.first().title)
              else strings.deleteMultipleConfirmBody(pendingDeletes.size),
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
              onClick = { deleteConfirmTargets = null },
              modifier = Modifier.weight(1f).testTag("confirm_delete_cancel"),
            )
            GlassPillButton(
              text = strings.delete,
              isPrimary = true,
              onClick = {
                pendingDeletes.forEach { viewModel.deleteReminder(it) }
                selectedIds = emptySet()
                deleteConfirmTargets = null
              },
              modifier = Modifier.weight(1f).testTag("confirm_delete_confirm"),
            )
          }
        }
      }
    }
  }

  val currentWishTarget = wishTarget
  if (currentWishTarget != null) {
    SendWishBottomSheet(
      reminder = currentWishTarget,
      onDismiss = { wishTarget = null },
    )
  }
}

@Composable
private fun TodayBirthdayHeroCard(
  reminder: Reminder,
  playConfetti: Boolean,
  onConfettiFinished: () -> Unit,
  onSendWish: () -> Unit,
  onMarkWished: () -> Unit,
  onClick: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val milestone = RecurrenceCalculator.milestoneLabel(reminder)
  val isWished = RecurrenceCalculator.isWishedForCurrentOccurrence(reminder)

  val confettiProgress = remember { Animatable(0f) }
  LaunchedEffect(playConfetti, reminder.id) {
    if (playConfetti) {
      confettiProgress.snapTo(0f)
      confettiProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1900, easing = LinearEasing),
      )
      onConfettiFinished()
    }
  }

  val gradientBrush =
    remember(palette.primaryAccent, palette.secondaryOrb, palette.isDark) {
      Brush.linearGradient(
        colors =
          listOf(
            palette.primaryAccent.copy(alpha = if (palette.isDark) 0.28f else 0.16f),
            palette.secondaryOrb.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
          ),
      )
    }

  val confettiParticles = remember {
    listOf(
      Triple(0.12f, 0.7f, Color(0xFFA78BFA)),
      Triple(0.24f, 1.0f, Color(0xFFF472B6)),
      Triple(0.38f, 0.85f, Color(0xFF38BDF8)),
      Triple(0.54f, 1.1f, Color(0xFFFBBF24)),
      Triple(0.68f, 0.75f, Color(0xFF34D399)),
      Triple(0.82f, 0.95f, Color(0xFFC084FC)),
      Triple(0.91f, 0.8f, Color(0xFFF472B6)),
      Triple(0.31f, 0.65f, Color(0xFF60A5FA)),
    )
  }

  val shape = RoundedCornerShape(RemindlyTokens.Radius.hero)
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(bottom = RemindlyTokens.Spacing.xs)
        .clip(shape)
        .background(gradientBrush)
        .border(1.2.dp, palette.primaryAccent.copy(alpha = 0.45f), shape)
        .clickable(onClick = onClick)
        .testTag("hero_today_birthday_card"),
  ) {
    if (playConfetti && confettiProgress.value > 0f && confettiProgress.value < 1f) {
      val p = confettiProgress.value
      Canvas(modifier = Modifier.matchParentSize()) {
        confettiParticles.forEachIndexed { idx, (xFrac, speed, color) ->
          val baseX = size.width * xFrac
          val driftX = sin(p * 6.28f + idx) * 14.dp.toPx()
          val yPos = (p * speed * size.height * 1.1f) - 10.dp.toPx()
          val alpha = (1f - p).coerceIn(0f, 0.85f)
          val radius = if (idx % 2 == 0) 4.dp.toPx() else 3.dp.toPx()
          drawCircle(
            color = color.copy(alpha = alpha),
            radius = radius,
            center = Offset((baseX + driftX).coerceIn(8f, size.width - 8f), yPos.coerceAtLeast(4f)),
          )
        }
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().padding(RemindlyTokens.Spacing.lg),
      verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.md),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Cake,
            contentDescription = null,
            tint = palette.primaryAccent,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = strings.todayHeroSubtitle.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.primaryAccent,
          )
        }

        if (milestone != null) {
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(RemindlyTokens.Radius.chip))
                .background(palette.primarySoft)
                .border(1.dp, palette.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(RemindlyTokens.Radius.chip))
                .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = milestone,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.primaryAccent,
            )
          }
        }
      }

      Text(
        text = reminder.title,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
        softWrap = true,
        maxLines = Int.MAX_VALUE,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GlassPillButton(
          text = strings.sendWish,
          icon = Icons.Outlined.CardGiftcard,
          isPrimary = true,
          onClick = onSendWish,
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
          modifier = Modifier.testTag("hero_send_wish_button"),
        )
        GlassPillButton(
          text = if (isWished) "${strings.wished} ✓" else strings.wished,
          icon = Icons.Rounded.Check,
          isPrimary = false,
          onClick = onMarkWished,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
          modifier = Modifier.testTag("hero_mark_wished_button"),
        )
      }
    }
  }
}

@Composable
private fun HeroNextUpCard(
  reminder: Reminder,
  nowMillis: Long,
  onClick: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val style = categoryStyle(reminder.category)
  val todayDate = remember(nowMillis) { IstDate.today(nowMillis) }
  val occDateObj = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis)
  val occDate = occDateObj.formatCompactWithWeekday(referenceYear = todayDate.year)
  val occTime = IstTime.fromEpochMillis(reminder.nextOccurrenceEpochMillis).format12Hour()
  val daysDelta = RecurrenceCalculator.daysUntilReminder(reminder, nowMillis).coerceAtLeast(0)
  val pillLabel = RecurrenceCalculator.compactDaysPillLabel(reminder, nowMillis)
  val ringFraction =
    when {
      daysDelta == 0 -> 1f
      daysDelta >= 365 -> 0.06f
      else -> ((365f - daysDelta.toFloat()) / 365f).coerceIn(0.08f, 1f)
    }

  GlassSurface(
    level = GlassLevel.BAR,
    shape = RoundedCornerShape(RemindlyTokens.Radius.card),
    tintOverlay = palette.primaryAccent,
    accentBorder = palette.primaryAccent.copy(alpha = 0.40f),
    onClick = onClick,
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(bottom = RemindlyTokens.Spacing.xs)
        .testTag("hero_next_up_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(RemindlyTokens.Spacing.lg),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.md),
    ) {
      // Circular Countdown Progress Ring
      Box(
        modifier = Modifier.size(62.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val strokeWidth = 5.dp.toPx()
          val inset = strokeWidth / 2f
          val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
          drawArc(
            color = palette.primaryAccent.copy(alpha = 0.18f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
          drawArc(
            color = palette.primaryAccent,
            startAngle = -90f,
            sweepAngle = 360f * ringFraction,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
        }
        Text(
          text =
            when {
              daysDelta == 0 -> strings.todayButton
              daysDelta == 1 -> "1d"
              else -> pillLabel
            },
          style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
          color = palette.primaryAccent,
          maxLines = 1,
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = style.icon,
            contentDescription = strings.categoryName(reminder.category),
            tint = palette.primaryAccent,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = strings.nextUpLabel.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.primaryAccent,
          )
        }
        Text(
          text = reminder.title,
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
          softWrap = true,
          maxLines = Int.MAX_VALUE,
        )
        val occText = if (reminder.hasExplicitTime) "$occDate • $occTime" else occDate
        val milestone = RecurrenceCalculator.milestoneLabel(reminder)
        Text(
          text = if (milestone != null) "$occText • $milestone" else occText,
          style = MaterialTheme.typography.bodySmall.tabular(),
          color = palette.textSecondary,
          softWrap = true,
          maxLines = Int.MAX_VALUE,
        )
      }
    }
  }
}

@Composable
private fun GlassFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
  val palette = LocalRemindlyPalette.current
  val animSpec = tween<Color>(durationMillis = RemindlyTokens.Motion.CHIP_SCROLL_DURATION_MS)
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) palette.primaryAccent.copy(alpha = 0.55f) else palette.glassBorderBottom,
      animationSpec = animSpec,
      label = "filter_pill_border",
    )
  val textColor by
    animateColorAsState(
      targetValue = if (selected) palette.primaryAccent else palette.textPrimary,
      animationSpec = animSpec,
      label = "filter_pill_text",
    )
  GlassSurface(
    level = if (selected) GlassLevel.BAR else GlassLevel.CARD,
    shape = RoundedCornerShape(RemindlyTokens.Radius.chip),
    tintOverlay = if (selected) palette.primaryAccent else null,
    accentBorder = borderColor,
    onClick = onClick,
    modifier = modifier.height(38.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = textColor,
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = textColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SectionStickyHeader(
  title: String,
  count: Int,
  isToday: Boolean,
  isMissed: Boolean,
) {
  val palette = LocalRemindlyPalette.current
  val headerColor =
    when {
      isMissed -> palette.dangerColor
      isToday -> palette.primaryAccent
      else -> palette.textSecondary
    }
  val lineColor =
    when {
      isMissed -> palette.dangerColor.copy(alpha = 0.30f)
      isToday -> palette.primaryAccent.copy(alpha = 0.36f)
      else -> palette.glassBorderBottom
    }
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (isMissed || isToday) {
      Box(
        modifier = Modifier.size(7.dp).clip(RoundedCornerShape(2.dp)).background(headerColor),
      )
    }
    Text(
      text = "${title.uppercase()}  ·  $count",
      style =
        MaterialTheme.typography.titleSmall.tabular().copy(
          fontWeight = if (isToday || isMissed) FontWeight.Bold else FontWeight.SemiBold,
        ),
      color = headerColor,
    )
    Box(
      modifier =
        Modifier
          .weight(1f)
          .height(if (isToday) 1.dp else 0.75.dp)
          .background(lineColor),
    )
  }
}

@Composable
private fun HomeEmptyState(
  hasActiveFilters: Boolean,
  onAddReminder: () -> Unit,
  onBulkAddReminder: () -> Unit,
  onImportContacts: () -> Unit,
  onClearFilters: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 36.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier.size(104.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        val c = center
        drawCircle(
          color = palette.primaryAccent.copy(alpha = 0.14f),
          radius = size.minDimension * 0.46f,
          center = c,
        )
        drawCircle(
          color = palette.primaryAccent.copy(alpha = 0.45f),
          radius = size.minDimension * 0.36f,
          center = c,
          style = stroke,
        )
        if (hasActiveFilters) {
          val r = size.minDimension * 0.14f
          drawCircle(
            color = palette.textPrimary,
            radius = r,
            center = Offset(c.x - 4.dp.toPx(), c.y - 4.dp.toPx()),
            style = stroke,
          )
          drawLine(
            color = palette.textPrimary,
            start = Offset(c.x + 5.dp.toPx(), c.y + 5.dp.toPx()),
            end = Offset(c.x + 18.dp.toPx(), c.y + 18.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
          )
        } else {
          drawLine(
            color = palette.textPrimary,
            start = c,
            end = Offset(c.x, c.y - 16.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = palette.primaryAccent,
            start = c,
            end = Offset(c.x + 12.dp.toPx(), c.y + 7.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = if (hasActiveFilters) strings.emptySearchTitle else strings.emptyTitle,
      style = MaterialTheme.typography.titleLarge,
      color = palette.textPrimary,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = if (hasActiveFilters) strings.emptySearchSubtitle else strings.emptySubtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = palette.textSecondary.copy(alpha = 0.78f),
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(20.dp))

    if (hasActiveFilters) {
      GlassPillButton(
        text = strings.clearFilters,
        isPrimary = false,
        onClick = onClearFilters,
        modifier = Modifier.testTag("clear_filters_button"),
      )
    } else {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlassPillButton(
          text = strings.createFirstReminder,
          icon = Icons.Rounded.Add,
          isPrimary = true,
          onClick = onAddReminder,
          modifier = Modifier.testTag("empty_add_button"),
        )
        GlassPillButton(
          text = strings.importFromContacts,
          icon = Icons.Outlined.Contacts,
          isPrimary = false,
          onClick = onImportContacts,
          modifier = Modifier.testTag("empty_import_contacts_button"),
        )
        GlassPillButton(
          text = strings.bulkAddTitle,
          icon = Icons.Outlined.PlaylistAdd,
          isPrimary = false,
          onClick = onBulkAddReminder,
          modifier = Modifier.testTag("empty_bulk_add_button"),
        )
      }
    }
  }
}
