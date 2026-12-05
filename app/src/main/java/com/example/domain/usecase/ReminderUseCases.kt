package com.example.domain.usecase

import com.example.alarm.ReminderScheduler
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.contacts.ContactsBirthdayImporter
import com.example.domain.contacts.ContactsImportLoadResult
import com.example.domain.contacts.ContactBirthdayCandidate
import com.example.domain.model.HistoryEventType
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderHistoryEntry
import com.example.domain.model.UserPreferences
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import kotlinx.coroutines.flow.Flow

class ObserveHomeRemindersUseCase(
  private val reminderRepository: ReminderRepository,
  private val preferencesRepository: PreferencesRepository,
) {
  val activeReminders: Flow<List<Reminder>> = reminderRepository.activeReminders
  val preferences: Flow<UserPreferences> = preferencesRepository.userPreferences

  operator fun invoke(): Flow<List<Reminder>> = activeReminders

  suspend fun rolloverPassed(nowMillis: Long = System.currentTimeMillis()): Int =
    reminderRepository.rolloverPassedRecurringReminders(nowMillis = nowMillis)

  suspend fun markConfettiShownToday(epochDay: Long) {
    preferencesRepository.setLastConfettiEpochDay(epochDay)
  }
}

class SaveReminderUseCase(
  private val reminderRepository: ReminderRepository,
) {
  suspend operator fun invoke(
    reminder: Reminder,
    nowMillis: Long = System.currentTimeMillis(),
  ): Long = reminderRepository.saveReminder(reminder, nowMillis)
}

class BulkSaveRemindersUseCase(
  private val reminderRepository: ReminderRepository,
) {
  suspend operator fun invoke(
    reminders: List<Reminder>,
    nowMillis: Long = System.currentTimeMillis(),
  ): List<Long> = reminderRepository.saveBulkReminders(reminders, nowMillis)
}

class MarkReminderWishedUseCase(
  private val reminderRepository: ReminderRepository,
) {
  suspend fun markWished(reminderId: Long, nowMillis: Long = System.currentTimeMillis()): Int? =
    reminderRepository.markWished(reminderId, nowMillis)

  suspend fun undoMarkWished(reminderId: Long, previousWishedYear: Int?) {
    reminderRepository.undoMarkWished(reminderId, previousWishedYear)
  }

  suspend fun markDone(reminderId: Long, nowMillis: Long = System.currentTimeMillis()): Reminder? {
    reminderRepository.markReminderDone(reminderId, nowMillis)
    return reminderRepository.getReminderById(reminderId)
  }

  suspend fun undoCompleteOneTime(reminderId: Long) {
    reminderRepository.restoreCompletedOneTimeReminder(reminderId)
  }

  suspend fun togglePause(reminder: Reminder) {
    reminderRepository.setReminderActive(reminder.id, !reminder.isActive)
  }

  suspend fun softDelete(reminderId: Long) {
    reminderRepository.softDeleteReminder(reminderId)
  }

  suspend fun undoDelete(reminderId: Long) {
    reminderRepository.restoreDeletedReminder(reminderId)
  }

  suspend fun skipOccurrence(reminderId: Long): Reminder? =
    reminderRepository.skipCurrentOccurrence(reminderId)

  suspend fun moveOccurrence(reminderId: Long, date: IstDate, time: IstTime): Reminder? =
    reminderRepository.moveCurrentOccurrence(reminderId, date.toEpochMillis(time.hour, time.minute))

  suspend fun restorePreviousOccurrence(previous: Reminder) {
    reminderRepository.restorePreviousOccurrenceState(previous)
  }
}

class ImportContactsBirthdaysUseCase(
  private val contactsImporter: ContactsBirthdayImporter,
  private val reminderRepository: ReminderRepository,
  private val preferencesRepository: PreferencesRepository,
) {
  fun hasPermission(): Boolean = contactsImporter.hasReadContactsPermission()

  suspend fun loadCandidates(): ContactsImportLoadResult {
    val existing = reminderRepository.getAllNonDeletedRemindersOnce()
    return contactsImporter.readBirthdayCandidates(existing)
  }

  suspend fun importSelected(candidates: List<ContactBirthdayCandidate>): Int {
    if (candidates.isEmpty()) return 0
    val prefs = preferencesRepository.currentPreferences()
    val reminders = contactsImporter.toReminders(candidates, prefs.defaultDeliveryChannel)
    return reminderRepository.saveBulkReminders(reminders).size
  }
}

class ReconcileAlarmsUseCase(
  private val reminderRepository: ReminderRepository,
  private val preferencesRepository: PreferencesRepository,
  private val scheduler: ReminderScheduler,
  private val onWidgetRefreshRequested: () -> Unit,
) {
  suspend operator fun invoke(nowMillis: Long = System.currentTimeMillis()): List<Reminder> {
    val prefs = preferencesRepository.currentPreferences()
    reminderRepository.rolloverPassedRecurringReminders(nowMillis = nowMillis)
    val active = reminderRepository.getAllActiveRemindersOnce()
    val missed = scheduler.rescheduleAll(active, prefs.defaultHour, prefs.defaultMinute, nowMillis)
    missed.forEach { reminder ->
      reminderRepository.recordHistoryIfNotLogged(
        ReminderHistoryEntry(
          reminderId = reminder.id,
          reminderTitle = reminder.title,
          category = reminder.category,
          eventType = HistoryEventType.MISSED,
          deliveryChannel = reminder.primaryDeliveryChannel(),
          occurrenceEpochMillis = reminder.nextOccurrenceEpochMillis,
          eventEpochMillis = nowMillis,
        )
      )
    }
    scheduler.scheduleWeeklyBackupReminder(prefs.weeklyBackupReminderEnabled, nowMillis)
    onWidgetRefreshRequested()
    return missed
  }
}
