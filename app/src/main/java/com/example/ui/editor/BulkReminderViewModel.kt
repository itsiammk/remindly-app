package com.example.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.model.DeliveryChannel
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.model.ReminderGroup
import com.example.domain.model.ReminderOffset
import com.example.domain.model.RepeatRuleType
import com.example.domain.model.UserPreferences
import com.example.domain.model.Weekday
import com.example.domain.time.BulkBatchDefaults
import com.example.domain.time.BulkLineOutcome
import com.example.domain.time.BulkParseAnalysis
import com.example.domain.time.BulkReminderDraft
import com.example.domain.time.BulkReminderParser
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.domain.time.OffsetCalculator
import com.example.domain.usecase.BulkSaveRemindersUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BulkEntryMode {
  QUICK_LIST,
  CARD_BUILDER,
}

data class BulkRowDraft(
  val rowId: Long,
  val title: String = "",
  val category: ReminderCategory = ReminderCategory.BIRTHDAY,
  val date: IstDate = IstDate.today(),
  val yearKnown: Boolean = true,
  val hasExplicitTime: Boolean = false,
  val time: IstTime = IstTime(9, 0),
  val repeatRule: RepeatRuleType = RepeatRuleType.YEARLY,
  val repeatInterval: Int = 2,
  val selectedWeekdays: Set<Weekday> = setOf(IstDate.today().weekday()),
  val channel: DeliveryChannel = DeliveryChannel.NOTIFICATION,
)

data class BulkReminderUiState(
  val isLoading: Boolean = true,
  val mode: BulkEntryMode = BulkEntryMode.QUICK_LIST,
  val quickText: String = "",
  val batchDefaults: BulkBatchDefaults = BulkBatchDefaults(),
  val groups: List<ReminderGroup> = emptyList(),
  val selectedGroupId: Long? = null,
  val existingReminders: List<Reminder> = emptyList(),
  val analysis: BulkParseAnalysis = BulkParseAnalysis(),
  val parsedDrafts: List<BulkReminderDraft> = emptyList(),
  val forceIncludeDuplicateLineIndices: Set<Int> = emptySet(),
  val cardRows: List<BulkRowDraft> = emptyList(),
  val errorMessage: String? = null,
  val isSaving: Boolean = false,
  val prefs: UserPreferences = UserPreferences(),
) {
  val effectiveQuickDrafts: List<BulkReminderDraft>
    get() =
      analysis.lines.mapNotNull { entry ->
        val valid = entry.outcome as? BulkLineOutcome.Valid ?: return@mapNotNull null
        if (valid.duplicateReason == null || entry.lineIndex in forceIncludeDuplicateLineIndices) {
          valid.draft
        } else {
          null
        }
      }

  val readyCount: Int
    get() =
      when (mode) {
        BulkEntryMode.QUICK_LIST -> effectiveQuickDrafts.size
        BulkEntryMode.CARD_BUILDER -> cardRows.count { it.title.isNotBlank() }
      }
}

sealed interface BulkEvent {
  data class Saved(val count: Int) : BulkEvent
}

class BulkReminderViewModel(
  private val reminderRepository: ReminderRepository,
  private val preferencesRepository: PreferencesRepository,
  private val bulkSaveRemindersUseCase: BulkSaveRemindersUseCase =
    BulkSaveRemindersUseCase(reminderRepository),
) : ViewModel() {

  private val _uiState = MutableStateFlow(BulkReminderUiState())
  val uiState: StateFlow<BulkReminderUiState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<BulkEvent>(extraBufferCapacity = 8)
  val events = _events.asSharedFlow()

  private var nextRowId = 1L

  init {
    viewModelScope.launch {
      val prefs = preferencesRepository.currentPreferences()
      val existing = reminderRepository.getAllNonDeletedRemindersOnce()
      val groups = reminderRepository.getGroupsOnce()
      val today = IstDate.today()
      val defaultTime = IstTime(prefs.defaultHour, prefs.defaultMinute)
      val defaults =
        BulkBatchDefaults(
          category = ReminderCategory.BIRTHDAY,
          date = today,
          hasExplicitTime = false,
          time = IstTime(9, 0),
          defaultTime = defaultTime,
          repeatRule = RepeatRuleType.YEARLY,
          repeatInterval = 2,
          selectedWeekdays = setOf(today.weekday()),
          channel = prefs.defaultDeliveryChannel,
        )
      val initialRows = listOf(createBlankRow(defaults), createBlankRow(defaults))
      _uiState.value =
        BulkReminderUiState(
          isLoading = false,
          mode = BulkEntryMode.QUICK_LIST,
          batchDefaults = defaults,
          groups = groups,
          existingReminders = existing,
          cardRows = initialRows,
          prefs = prefs,
        )
    }
    viewModelScope.launch {
      reminderRepository.groups.collect { latest ->
        _uiState.update { it.copy(groups = latest) }
      }
    }
  }

  private fun createBlankRow(defaults: BulkBatchDefaults): BulkRowDraft =
    BulkRowDraft(
      rowId = nextRowId++,
      title = "",
      category = defaults.category,
      date = defaults.date,
      yearKnown =
        defaults.category == ReminderCategory.BIRTHDAY ||
          defaults.category == ReminderCategory.ANNIVERSARY,
      hasExplicitTime = defaults.hasExplicitTime,
      time = defaults.time,
      repeatRule = defaults.repeatRule,
      repeatInterval = defaults.repeatInterval,
      selectedWeekdays = defaults.selectedWeekdays,
      channel = defaults.channel,
    )

  private fun reanalyze(
    rawText: String,
    defaults: BulkBatchDefaults,
    existing: List<Reminder>,
  ): BulkParseAnalysis =
    BulkReminderParser.analyzeLines(
      rawText = rawText,
      defaults = defaults,
      existingReminders = existing,
    )

  fun onModeSelected(mode: BulkEntryMode) {
    _uiState.update { current ->
      val draftsToConvert = current.analysis.validNonDuplicateDrafts
      if (mode == BulkEntryMode.CARD_BUILDER && current.cardRows.all { it.title.isBlank() } && draftsToConvert.isNotEmpty()) {
        val converted =
          draftsToConvert.map { draft ->
            BulkRowDraft(
              rowId = nextRowId++,
              title = draft.title,
              category = draft.category,
              date = draft.date,
              yearKnown = draft.yearKnown,
              hasExplicitTime = draft.hasExplicitTime,
              time = draft.time,
              repeatRule = draft.repeatRule,
              repeatInterval = draft.repeatInterval,
              selectedWeekdays = draft.selectedWeekdays,
              channel = draft.channel,
            )
          }
        current.copy(mode = mode, cardRows = converted, errorMessage = null)
      } else {
        current.copy(mode = mode, errorMessage = null)
      }
    }
  }

  fun onQuickTextChanged(value: String) {
    _uiState.update { current ->
      val analysis = reanalyze(value, current.batchDefaults, current.existingReminders)
      val validIndices = analysis.lines.mapTo(mutableSetOf()) { it.lineIndex }
      current.copy(
        quickText = value,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
        forceIncludeDuplicateLineIndices =
          current.forceIncludeDuplicateLineIndices.intersect(validIndices),
        errorMessage = null,
      )
    }
  }

  fun appendExampleLine(exampleLine: String) {
    val currentText = _uiState.value.quickText
    val next =
      if (currentText.isBlank()) exampleLine
      else "${currentText.trimEnd()}\n$exampleLine"
    onQuickTextChanged(next)
  }

  fun toggleDuplicateInclude(lineIndex: Int) {
    _uiState.update { current ->
      val updated =
        if (lineIndex in current.forceIncludeDuplicateLineIndices) {
          current.forceIncludeDuplicateLineIndices - lineIndex
        } else {
          current.forceIncludeDuplicateLineIndices + lineIndex
        }
      current.copy(forceIncludeDuplicateLineIndices = updated, errorMessage = null)
    }
  }

  fun updateLineInline(lineIndex: Int, updatedLineText: String) {
    _uiState.update { current ->
      val nextText = BulkReminderParser.replaceLine(current.quickText, lineIndex, updatedLineText)
      val analysis = reanalyze(nextText, current.batchDefaults, current.existingReminders)
      current.copy(
        quickText = nextText,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
        errorMessage = null,
      )
    }
  }

  fun updateValidEntryInline(
    lineIndex: Int,
    newTitle: String,
    newDate: IstDate,
    yearKnown: Boolean,
    hasExplicitTime: Boolean,
    time: IstTime,
  ) {
    val cleanTitle = newTitle.trim().replace(",", " ")
    if (cleanTitle.isEmpty()) return
    val datePart = if (yearKnown) newDate.formatShort() else newDate.formatDayMonth()
    val updatedLine =
      if (hasExplicitTime) "$cleanTitle, $datePart, ${time.format12Hour()}"
      else "$cleanTitle, $datePart"
    updateLineInline(lineIndex, updatedLine)
  }

  fun onBatchGroupSelected(groupId: Long?) {
    _uiState.update { current ->
      val next = if (current.selectedGroupId == groupId) null else groupId
      current.copy(selectedGroupId = next)
    }
  }

  fun removeLineInline(lineIndex: Int) {
    _uiState.update { current ->
      val mutable = current.quickText.lines().toMutableList()
      if (lineIndex !in mutable.indices) return@update current
      mutable.removeAt(lineIndex)
      val nextText = mutable.joinToString("\n")
      val analysis = reanalyze(nextText, current.batchDefaults, current.existingReminders)
      current.copy(
        quickText = nextText,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
        errorMessage = null,
      )
    }
  }

  fun onBatchCategorySelected(category: ReminderCategory) {
    _uiState.update { current ->
      val suggestedRepeat =
        when (category) {
          ReminderCategory.BIRTHDAY,
          ReminderCategory.ANNIVERSARY -> RepeatRuleType.YEARLY
          ReminderCategory.BILL -> RepeatRuleType.MONTHLY
          ReminderCategory.MEDICINE -> RepeatRuleType.DAILY
          ReminderCategory.OTHER -> RepeatRuleType.YEARLY
        }
      val suggestedHasTime =
        when (category) {
          ReminderCategory.MEDICINE -> true
          ReminderCategory.BIRTHDAY,
          ReminderCategory.ANNIVERSARY -> false
          else -> current.batchDefaults.hasExplicitTime
        }
      val suggestedChannel =
        if (category == ReminderCategory.MEDICINE) DeliveryChannel.ALARM
        else current.prefs.defaultDeliveryChannel
      val updatedDefaults =
        current.batchDefaults.copy(
          category = category,
          repeatRule = suggestedRepeat,
          hasExplicitTime = suggestedHasTime,
          channel = suggestedChannel,
        )
      val analysis = reanalyze(current.quickText, updatedDefaults, current.existingReminders)
      current.copy(
        batchDefaults = updatedDefaults,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
      )
    }
  }

  fun onBatchDateSelected(date: IstDate) {
    _uiState.update { current ->
      val updatedDefaults =
        current.batchDefaults.copy(
          date = date,
          selectedWeekdays =
            if (current.batchDefaults.repeatRule == RepeatRuleType.WEEKLY &&
              current.batchDefaults.selectedWeekdays.size <= 1
            ) {
              setOf(date.weekday())
            } else {
              current.batchDefaults.selectedWeekdays
            },
        )
      val analysis = reanalyze(current.quickText, updatedDefaults, current.existingReminders)
      current.copy(
        batchDefaults = updatedDefaults,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
      )
    }
  }

  fun onBatchTimeSelected(time: IstTime) {
    _uiState.update { current ->
      val updatedDefaults = current.batchDefaults.copy(time = time, hasExplicitTime = true)
      val analysis = reanalyze(current.quickText, updatedDefaults, current.existingReminders)
      current.copy(
        batchDefaults = updatedDefaults,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
      )
    }
  }

  fun onBatchExplicitTimeToggled(enabled: Boolean) {
    _uiState.update { current ->
      val updatedDefaults = current.batchDefaults.copy(hasExplicitTime = enabled)
      val analysis = reanalyze(current.quickText, updatedDefaults, current.existingReminders)
      current.copy(
        batchDefaults = updatedDefaults,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
      )
    }
  }

  fun onBatchRepeatSelected(rule: RepeatRuleType) {
    _uiState.update { current ->
      val updatedDefaults = current.batchDefaults.copy(repeatRule = rule)
      val analysis = reanalyze(current.quickText, updatedDefaults, current.existingReminders)
      current.copy(
        batchDefaults = updatedDefaults,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
      )
    }
  }

  fun onBatchChannelToggled() {
    _uiState.update { current ->
      val nextChannel =
        if (current.batchDefaults.channel == DeliveryChannel.ALARM) DeliveryChannel.NOTIFICATION
        else DeliveryChannel.ALARM
      val updatedDefaults = current.batchDefaults.copy(channel = nextChannel)
      val analysis = reanalyze(current.quickText, updatedDefaults, current.existingReminders)
      current.copy(
        batchDefaults = updatedDefaults,
        analysis = analysis,
        parsedDrafts = analysis.validNonDuplicateDrafts,
      )
    }
  }

  fun customizeLinesAsCards() {
    _uiState.update { current ->
      val valid = current.analysis.validNonDuplicateDrafts
      if (valid.isEmpty()) return@update current
      val rows =
        valid.map { draft ->
          BulkRowDraft(
            rowId = nextRowId++,
            title = draft.title,
            category = draft.category,
            date = draft.date,
            yearKnown = draft.yearKnown,
            hasExplicitTime = draft.hasExplicitTime,
            time = draft.time,
            repeatRule = draft.repeatRule,
            repeatInterval = draft.repeatInterval,
            selectedWeekdays = draft.selectedWeekdays,
            channel = draft.channel,
          )
        }
      current.copy(mode = BulkEntryMode.CARD_BUILDER, cardRows = rows, errorMessage = null)
    }
  }

  fun addCardRow() {
    _uiState.update { current ->
      current.copy(
        cardRows = current.cardRows + createBlankRow(current.batchDefaults),
        errorMessage = null,
      )
    }
  }

  fun removeCardRow(rowId: Long) {
    _uiState.update { current ->
      val remaining = current.cardRows.filterNot { it.rowId == rowId }
      val nextRows =
        if (remaining.isEmpty()) listOf(createBlankRow(current.batchDefaults)) else remaining
      current.copy(cardRows = nextRows)
    }
  }

  fun updateRowTitle(rowId: Long, title: String) {
    updateRow(rowId) { it.copy(title = title) }
    _uiState.update { it.copy(errorMessage = null) }
  }

  fun updateRowCategory(rowId: Long, category: ReminderCategory) {
    updateRow(rowId) { row ->
      val suggestedRepeat =
        when (category) {
          ReminderCategory.BIRTHDAY,
          ReminderCategory.ANNIVERSARY -> RepeatRuleType.YEARLY
          ReminderCategory.BILL -> RepeatRuleType.MONTHLY
          ReminderCategory.MEDICINE -> RepeatRuleType.DAILY
          ReminderCategory.OTHER -> row.repeatRule
        }
      row.copy(
        category = category,
        repeatRule = suggestedRepeat,
        yearKnown =
          category == ReminderCategory.BIRTHDAY || category == ReminderCategory.ANNIVERSARY,
        hasExplicitTime =
          if (category == ReminderCategory.MEDICINE) true else row.hasExplicitTime,
        channel =
          if (category == ReminderCategory.MEDICINE) DeliveryChannel.ALARM else row.channel,
      )
    }
  }

  fun updateRowDate(rowId: Long, date: IstDate) {
    updateRow(rowId) { it.copy(date = date) }
  }

  fun updateRowTime(rowId: Long, time: IstTime) {
    updateRow(rowId) { it.copy(time = time, hasExplicitTime = true) }
  }

  fun toggleRowExplicitTime(rowId: Long) {
    updateRow(rowId) { it.copy(hasExplicitTime = !it.hasExplicitTime) }
  }

  fun cycleRowRepeat(rowId: Long) {
    val cycle =
      listOf(
        RepeatRuleType.NONE,
        RepeatRuleType.DAILY,
        RepeatRuleType.WEEKLY,
        RepeatRuleType.MONTHLY,
        RepeatRuleType.YEARLY,
      )
    updateRow(rowId) { row ->
      val nextIdx = (cycle.indexOf(row.repeatRule) + 1) % cycle.size
      row.copy(repeatRule = cycle[nextIdx])
    }
  }

  fun toggleRowChannel(rowId: Long) {
    updateRow(rowId) { row ->
      val next =
        if (row.channel == DeliveryChannel.ALARM) DeliveryChannel.NOTIFICATION
        else DeliveryChannel.ALARM
      row.copy(channel = next)
    }
  }

  private fun updateRow(rowId: Long, transform: (BulkRowDraft) -> BulkRowDraft) {
    _uiState.update { current ->
      current.copy(
        cardRows = current.cardRows.map { row -> if (row.rowId == rowId) transform(row) else row }
      )
    }
  }

  fun saveAll(emptyErrorText: String) {
    val state = _uiState.value
    if (state.isSaving || state.isLoading) return

    val prefs = state.prefs
    val defaultTime = IstTime(prefs.defaultHour, prefs.defaultMinute)

    val drafts: List<BulkReminderDraft> =
      when (state.mode) {
        BulkEntryMode.QUICK_LIST -> state.effectiveQuickDrafts
        BulkEntryMode.CARD_BUILDER ->
          state.cardRows
            .filter { it.title.isNotBlank() }
            .map { row ->
              BulkReminderDraft(
                title = row.title.trim(),
                category = row.category,
                date = row.date,
                yearKnown = row.yearKnown,
                hasExplicitTime = row.hasExplicitTime,
                time = row.time,
                repeatRule = row.repeatRule,
                repeatInterval = row.repeatInterval,
                selectedWeekdays = row.selectedWeekdays,
                channel = row.channel,
              )
            }
      }

    if (drafts.isEmpty()) {
      _uiState.update { it.copy(errorMessage = emptyErrorText) }
      return
    }

    _uiState.update { it.copy(isSaving = true, errorMessage = null) }
    viewModelScope.launch {
      val selectedGroup =
        state.selectedGroupId?.let { gid -> state.groups.firstOrNull { it.id == gid } }
      val groupOffsets =
        selectedGroup
          ?.offsets
          ?.takeIf { it.isNotEmpty() }
          ?.let { OffsetCalculator.deduplicateOffsets(it) }
      val reminders =
        drafts.map { draft ->
          val base = draft.toReminder(defaultTime)
          val offsets =
            groupOffsets
              ?: ReminderOffset.defaultOffsets(
                channel = draft.channel,
                includeAtTime = !base.hasExplicitTime || prefs.defaultIncludeAtTimeForTimed,
                include1DayBefore = prefs.defaultInclude1DayBefore,
                include4HoursBefore = prefs.defaultInclude4HoursBefore,
                include5MinutesBefore = prefs.defaultInclude5MinutesBefore,
                includeFallback8Am = prefs.defaultIncludeFallback8Am,
              )
          base.copy(groupId = selectedGroup?.id, offsets = offsets)
        }
      val savedIds = bulkSaveRemindersUseCase(reminders)
      _uiState.update { it.copy(isSaving = false) }
      _events.emit(BulkEvent.Saved(savedIds.size))
    }
  }

  companion object {
    fun factory(
      reminderRepository: ReminderRepository,
      preferencesRepository: PreferencesRepository,
      bulkSaveRemindersUseCase: BulkSaveRemindersUseCase =
        BulkSaveRemindersUseCase(reminderRepository),
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          BulkReminderViewModel(
            reminderRepository = reminderRepository,
            preferencesRepository = preferencesRepository,
            bulkSaveRemindersUseCase = bulkSaveRemindersUseCase,
          ) as T
      }
  }
}
