package com.example.backup

import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ImportDuplicatePolicy
import com.example.data.repository.ImportSummary
import com.example.data.repository.ReminderRepository
import com.example.domain.model.Reminder

interface ReminderBackupManager {
  suspend fun exportAllReminders(password: String? = null): Pair<String, Int>

  fun parseBackupContent(rawContent: String): RemindParseResult

  fun decryptBackup(envelope: EncryptedRemindEnvelope, password: String): RemindParseResult

  suspend fun importReminders(
    reminders: List<Reminder>,
    policy: ImportDuplicatePolicy,
  ): ImportSummary

  suspend fun markBackupCompleted(timestampMillis: Long = System.currentTimeMillis())
}

class DefaultReminderBackupManager(
  private val reminderRepository: ReminderRepository,
  private val preferencesRepository: PreferencesRepository,
) : ReminderBackupManager {

  override suspend fun exportAllReminders(password: String?): Pair<String, Int> {
    val reminders = reminderRepository.getAllNonDeletedRemindersOnce()
    val json = RemindBackupCodec.encode(reminders = reminders, password = password)
    return json to reminders.size
  }

  override fun parseBackupContent(rawContent: String): RemindParseResult =
    RemindBackupCodec.parse(rawContent)

  override fun decryptBackup(
    envelope: EncryptedRemindEnvelope,
    password: String,
  ): RemindParseResult = RemindBackupCodec.decrypt(envelope, password)

  override suspend fun importReminders(
    reminders: List<Reminder>,
    policy: ImportDuplicatePolicy,
  ): ImportSummary = reminderRepository.importReminders(reminders, policy)

  override suspend fun markBackupCompleted(timestampMillis: Long) {
    preferencesRepository.setLastBackupEpochMillis(timestampMillis)
  }
}
