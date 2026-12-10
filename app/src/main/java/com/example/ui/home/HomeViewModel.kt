package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderBucket
import com.example.domain.model.ReminderCategory
import com.example.domain.model.ReminderGroup
import com.example.domain.model.ReminderOffset
import com.example.domain.model.ReminderSortOption
import com.example.domain.model.UserPreferences
import com.example.domain.time.AppTimeZone
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.domain.time.RecurrenceCalculator
import com.example.domain.usecase.MarkReminderWishedUseCase
import com.example.domain.usecase.ObserveHomeRemindersUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReminderSection(
  val bucket: ReminderBucket,
  val title: String,
  val items: List<Reminder>,
  val sectionKey: String = bucket.name,
)

sealed interface HomeUiState {
  data object Loading : HomeUiState

  data class Ready(
    val sections: List<ReminderSection>,
    val allReminders: List<Reminder> = emptyList(),
    val groups: List<ReminderGroup> = emptyList(),
    val selectedGroupId: Long? = null,
    val memberCountByGroupId: Map<Long, Int> = emptyMap(),
    val totalCount: Int,
    val todayCount: Int,
    val thisMonthCount: Int,
    val shouldPlayDailyConfetti: Boolean,
    val searchQuery: String,
    val selectedCategory: ReminderCategory?,
    val sortOption: ReminderSortOption,
    val nowMillis: Long,
    val preferences: UserPreferences,
  ) : HomeUiState
}

sealed interface HomeEvent {
  data class DeletedWithUndo(val reminderId: Long, val title: String) : HomeEvent

  data class CompletedOneTimeWithUndo(val reminderId: Long, val title: String) : HomeEvent

  data class CompletedRecurring(val title: String, val nextDateFormatted: String) : HomeEvent

  data class WishedWithUndo(val previousState: Reminder) : HomeEvent

  data class SkippedOccurrenceWithUndo(val previousState: Reminder, val nextDateFormatted: String) :
    HomeEvent

  data class MovedOccurrenceWithUndo(
    val previousState: Reminder,
    val movedDateTimeFormatted: String,
  ) : HomeEvent

  data class BulkAdded(val count: Int) : HomeEvent

  data class BulkAlertsUpdated(val count: Int) : HomeEvent

  data class AddedToGroup(val count: Int, val groupName: String) : HomeEvent

  data class GroupSaved(val name: String) : HomeEvent
}

class HomeViewModel(
  private val reminderRepository: ReminderRepository,
  private val preferencesRepository: PreferencesRepository,
  private val observeHomeRemindersUseCase: ObserveHomeRemindersUseCase =
    ObserveHomeRemindersUseCase(reminderRepository, preferencesRepository),
  private val markReminderWishedUseCase: MarkReminderWishedUseCase =
    MarkReminderWishedUseCase(reminderRepository),
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedCategory = MutableStateFlow<ReminderCategory?>(null)
  private val selectedGroupId = MutableStateFlow<Long?>(null)
  private val sortOption = MutableStateFlow(ReminderSortOption.SOONEST)
  private val refreshTrigger = MutableStateFlow(0L)

  private val _events = MutableSharedFlow<HomeEvent>()
  val events = _events.asSharedFlow()

  // Midnight-aware ticker: avoids wasteful 30s polling while flipping dates promptly at 00:00
  private val tickerFlow = flow {
    while (true) {
      val now = System.currentTimeMillis()
      emit(now)
      val untilMidnight = AppTimeZone.millisUntilNextMidnight(now).coerceIn(1_000L, 86_400_000L)
      delay(untilMidnight)
    }
  }

  init {
    viewModelScope.launch {
      reminderRepository.rolloverPassedRecurringReminders()
    }
  }

  private data class FilterCriteria(
    val query: String,
    val category: ReminderCategory?,
    val groupId: Long?,
    val sort: ReminderSortOption,
  )

  private val filterState =
    combine(searchQuery, selectedCategory, selectedGroupId, sortOption) { q, cat, grpId, sort ->
      FilterCriteria(q, cat, grpId, sort)
    }

  val uiState: StateFlow<HomeUiState> =
    combine(
      observeHomeRemindersUseCase(),
      reminderRepository.groups,
      preferencesRepository.userPreferences,
      filterState,
      tickerFlow,
      refreshTrigger,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      val reminders = values[0] as List<Reminder>
      @Suppress("UNCHECKED_CAST")
      val groups = values[1] as List<ReminderGroup>
      val prefs = values[2] as UserPreferences
      val criteria = values[3] as FilterCriteria
      val tickNow = values[4] as Long

      val query = criteria.query
      val category = criteria.category
      val activeGroupId =
        criteria.groupId?.takeIf { id -> groups.any { it.id == id } }
      val sort = criteria.sort

      val nowMillis = maxOf(tickNow, System.currentTimeMillis())
      val todayDate = IstDate.today(nowMillis)
      val todayEpochDay = todayDate.toEpochDay()

      val (todayCount, thisMonthCount) =
        RecurrenceCalculator.todayAndThisMonthCounts(reminders, nowMillis)

      val memberCountByGroupId =
        reminders.mapNotNull { it.groupId }.groupingBy { it }.eachCount()

      val filtered =
        reminders.filter { reminder ->
          val matchesCategory = category == null || reminder.category == category
          val matchesGroup = activeGroupId == null || reminder.groupId == activeGroupId
          val trimmedQuery = query.trim()
          val matchesQuery =
            trimmedQuery.isEmpty() ||
              reminder.title.contains(trimmedQuery, ignoreCase = true) ||
              reminder.note.contains(trimmedQuery, ignoreCase = true)
          matchesCategory && matchesGroup && matchesQuery
        }

      val sorted =
        when (sort) {
          ReminderSortOption.SOONEST ->
            filtered.sortedWith(
              compareBy<Reminder> { it.nextOccurrenceEpochMillis }.thenBy {
                it.title.lowercase()
              }
            )
          ReminderSortOption.TITLE_ASC ->
            filtered.sortedWith(
              compareBy<Reminder> { it.title.lowercase() }.thenBy { it.nextOccurrenceEpochMillis }
            )
          ReminderSortOption.CATEGORY ->
            filtered.sortedWith(
              compareBy<Reminder> { it.category.ordinal }
                .thenBy { it.nextOccurrenceEpochMillis }
                .thenBy { it.title.lowercase() }
            )
        }

      val grouped = sorted.groupBy { RecurrenceCalculator.classifyBucket(it, nowMillis) }
      val bucketOrder =
        listOf(
          ReminderBucket.MISSED to "Missed",
          ReminderBucket.TODAY to "Today",
          ReminderBucket.TOMORROW to "Tomorrow",
          ReminderBucket.THIS_WEEK to "This Week",
          ReminderBucket.LATER to "Later",
          ReminderBucket.PAUSED to "Paused",
        )

      val sections = buildList {
        bucketOrder.forEach { (bucket, label) ->
          val items = grouped[bucket].orEmpty()
          if (items.isNotEmpty()) {
            if (bucket == ReminderBucket.LATER) {
              val byMonth =
                items.groupBy { rem ->
                  val d = IstDate.fromEpochMillis(rem.nextOccurrenceEpochMillis)
                  d.year * 12 + (d.month - 1)
                }
              byMonth.keys.sorted().forEach { ymKey ->
                val monthItems = byMonth[ymKey].orEmpty()
                val firstDate =
                  IstDate.fromEpochMillis(monthItems.first().nextOccurrenceEpochMillis)
                add(
                  ReminderSection(
                    bucket = ReminderBucket.LATER,
                    title = firstDate.formatMonthYearFull(),
                    items = monthItems,
                    sectionKey = "LATER_${firstDate.year}_${firstDate.month}",
                  )
                )
              }
            } else {
              add(
                ReminderSection(
                  bucket = bucket,
                  title = label,
                  items = items,
                  sectionKey = bucket.name,
                )
              )
            }
          }
        }
      }

      val hasTodayBirthday =
        grouped[ReminderBucket.TODAY].orEmpty().any {
          it.category == ReminderCategory.BIRTHDAY && it.isActive && !it.isCompleted
        }
      val shouldPlayDailyConfetti =
        hasTodayBirthday &&
          !prefs.lowPowerVisuals &&
          prefs.lastConfettiEpochDay != todayEpochDay

      HomeUiState.Ready(
        sections = sections,
        allReminders = reminders,
        groups = groups,
        selectedGroupId = activeGroupId,
        memberCountByGroupId = memberCountByGroupId,
        totalCount = reminders.size,
        todayCount = todayCount,
        thisMonthCount = thisMonthCount,
        shouldPlayDailyConfetti = shouldPlayDailyConfetti,
        searchQuery = query,
        selectedCategory = category,
        sortOption = sort,
        nowMillis = nowMillis,
        preferences = prefs,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState.Loading,
      )

  fun onSearchQueryChanged(query: String) {
    searchQuery.value = query
  }

  fun onCategorySelected(category: ReminderCategory?) {
    selectedCategory.value = if (selectedCategory.value == category) null else category
  }

  fun onGroupSelected(groupId: Long?) {
    selectedGroupId.value = if (selectedGroupId.value == groupId) null else groupId
  }

  fun onSortOptionSelected(option: ReminderSortOption) {
    sortOption.value = option
  }

  fun clearFilters() {
    searchQuery.value = ""
    selectedCategory.value = null
    selectedGroupId.value = null
  }

  fun bulkUpdateOffsets(reminderIds: Collection<Long>, offsets: List<ReminderOffset>) {
    viewModelScope.launch {
      val updated = reminderRepository.bulkUpdateReminderOffsets(reminderIds, offsets)
      if (updated > 0) {
        _events.emit(HomeEvent.BulkAlertsUpdated(updated))
      }
    }
  }

  fun saveGroup(
    group: ReminderGroup,
    selectedMemberIds: Set<Long>,
    applyOffsetsToMembers: Boolean,
  ) {
    viewModelScope.launch {
      reminderRepository.saveGroup(
        group = group,
        selectedMemberIds = selectedMemberIds,
        applyOffsetsToMembers = applyOffsetsToMembers,
      )
      _events.emit(HomeEvent.GroupSaved(group.name.trim()))
    }
  }

  fun assignRemindersToGroup(
    reminderIds: Collection<Long>,
    group: ReminderGroup,
    applyGroupOffsets: Boolean,
  ) {
    viewModelScope.launch {
      val count =
        reminderRepository.assignRemindersToGroup(
          reminderIds = reminderIds,
          groupId = group.id,
          applyGroupOffsets = applyGroupOffsets,
        )
      if (count > 0) {
        _events.emit(HomeEvent.AddedToGroup(count, group.name))
      }
    }
  }

  fun removeRemindersFromGroup(reminderIds: Collection<Long>) {
    viewModelScope.launch {
      reminderRepository.assignRemindersToGroup(
        reminderIds = reminderIds,
        groupId = null,
        applyGroupOffsets = false,
      )
    }
  }

  fun deleteGroup(group: ReminderGroup) {
    if (selectedGroupId.value == group.id) {
      selectedGroupId.value = null
    }
    viewModelScope.launch {
      reminderRepository.deleteGroup(group.id)
    }
  }

  fun refreshNow() {
    refreshTrigger.value = System.currentTimeMillis()
    viewModelScope.launch {
      reminderRepository.rolloverPassedRecurringReminders()
    }
  }

  fun markConfettiShownToday(epochDay: Long) {
    viewModelScope.launch {
      preferencesRepository.setLastConfettiEpochDay(epochDay)
    }
  }

  fun markDone(reminder: Reminder) {
    viewModelScope.launch {
      val isWishEligible =
        reminder.category == ReminderCategory.BIRTHDAY ||
          reminder.category == ReminderCategory.ANNIVERSARY
      if (isWishEligible) {
        markReminderWishedUseCase.markWished(reminder.id)
        _events.emit(HomeEvent.WishedWithUndo(previousState = reminder))
      } else {
        reminderRepository.markReminderDone(reminder.id)
        val updated = reminderRepository.getReminderById(reminder.id)
        if (updated == null || updated.isCompleted) {
          _events.emit(HomeEvent.CompletedOneTimeWithUndo(reminder.id, reminder.title))
        } else {
          val nextDate =
            IstDate.fromEpochMillis(updated.nextOccurrenceEpochMillis).formatShort()
          _events.emit(HomeEvent.CompletedRecurring(reminder.title, nextDate))
        }
      }
    }
  }

  fun undoMarkWished(previousState: Reminder) {
    viewModelScope.launch {
      markReminderWishedUseCase.undoMarkWished(
        reminderId = previousState.id,
        previousWishedYear = previousState.wishedForYear,
      )
    }
  }

  fun undoCompleteOneTime(reminderId: Long) {
    viewModelScope.launch { reminderRepository.restoreCompletedOneTimeReminder(reminderId) }
  }

  fun togglePause(reminder: Reminder) {
    viewModelScope.launch {
      reminderRepository.setReminderActive(reminder.id, !reminder.isActive)
    }
  }

  fun deleteReminder(reminder: Reminder) {
    viewModelScope.launch {
      reminderRepository.softDeleteReminder(reminder.id)
      _events.emit(HomeEvent.DeletedWithUndo(reminder.id, reminder.title))
    }
  }

  fun undoDelete(reminderId: Long) {
    viewModelScope.launch { reminderRepository.restoreDeletedReminder(reminderId) }
  }

  fun skipOccurrence(reminder: Reminder) {
    viewModelScope.launch {
      val updated = reminderRepository.skipCurrentOccurrence(reminder.id)
      if (updated != null) {
        val nextDate = IstDate.fromEpochMillis(updated.nextOccurrenceEpochMillis).formatShort()
        _events.emit(HomeEvent.SkippedOccurrenceWithUndo(reminder, nextDate))
      }
    }
  }

  fun moveOccurrence(reminder: Reminder, date: IstDate, time: IstTime) {
    viewModelScope.launch {
      val newMillis = date.toEpochMillis(time.hour, time.minute)
      val updated = reminderRepository.moveCurrentOccurrence(reminder.id, newMillis)
      if (updated != null) {
        _events.emit(
          HomeEvent.MovedOccurrenceWithUndo(
            previousState = reminder,
            movedDateTimeFormatted = "${date.formatShort()} • ${time.format12Hour()}",
          )
        )
      }
    }
  }

  fun undoOccurrenceOverride(previousState: Reminder) {
    viewModelScope.launch { reminderRepository.restorePreviousOccurrenceState(previousState) }
  }

  fun notifyBulkAdded(count: Int) {
    if (count <= 0) return
    viewModelScope.launch { _events.emit(HomeEvent.BulkAdded(count)) }
  }

  companion object {
    fun factory(
      reminderRepository: ReminderRepository,
      preferencesRepository: PreferencesRepository,
      observeHomeRemindersUseCase: ObserveHomeRemindersUseCase =
        ObserveHomeRemindersUseCase(reminderRepository, preferencesRepository),
      markReminderWishedUseCase: MarkReminderWishedUseCase =
        MarkReminderWishedUseCase(reminderRepository),
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          HomeViewModel(
            reminderRepository = reminderRepository,
            preferencesRepository = preferencesRepository,
            observeHomeRemindersUseCase = observeHomeRemindersUseCase,
            markReminderWishedUseCase = markReminderWishedUseCase,
          ) as T
      }
  }
}
