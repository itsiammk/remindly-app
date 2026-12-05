package com.example

import android.app.Application
import com.example.alarm.AlarmReconcileWorker
import com.example.alarm.AlarmScheduler
import com.example.alarm.NotificationChannels
import com.example.alarm.ReminderScheduler
import com.example.backup.DefaultReminderBackupManager
import com.example.backup.ReminderBackupManager
import com.example.data.local.RemindlyDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.contacts.AndroidContactsBirthdayImporter
import com.example.domain.contacts.ContactsBirthdayImporter
import com.example.domain.usecase.BulkSaveRemindersUseCase
import com.example.domain.usecase.ImportContactsBirthdaysUseCase
import com.example.domain.usecase.MarkReminderWishedUseCase
import com.example.domain.usecase.ObserveHomeRemindersUseCase
import com.example.domain.usecase.ReconcileAlarmsUseCase
import com.example.domain.usecase.SaveReminderUseCase
import com.example.widget.RemindlyWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(private val application: Application) {
  val database: RemindlyDatabase by lazy { RemindlyDatabase.getInstance(application) }
  val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(application) }
  val scheduler: ReminderScheduler by lazy { AlarmScheduler(application) }
  val onWidgetRefreshRequested: () -> Unit = { RemindlyWidgetUpdater.requestUpdate(application) }
  val reminderRepository: ReminderRepository by lazy {
    ReminderRepository(
      reminderDao = database.reminderDao(),
      preferencesRepository = preferencesRepository,
      scheduler = scheduler,
      onRemindersChanged = onWidgetRefreshRequested,
    )
  }
  val contactsBirthdayImporter: ContactsBirthdayImporter by lazy {
    AndroidContactsBirthdayImporter(application)
  }
  val reminderBackupManager: ReminderBackupManager by lazy {
    DefaultReminderBackupManager(
      reminderRepository = reminderRepository,
      preferencesRepository = preferencesRepository,
    )
  }
  val observeHomeRemindersUseCase: ObserveHomeRemindersUseCase by lazy {
    ObserveHomeRemindersUseCase(
      reminderRepository = reminderRepository,
      preferencesRepository = preferencesRepository,
    )
  }
  val saveReminderUseCase: SaveReminderUseCase by lazy {
    SaveReminderUseCase(reminderRepository)
  }
  val bulkSaveRemindersUseCase: BulkSaveRemindersUseCase by lazy {
    BulkSaveRemindersUseCase(reminderRepository)
  }
  val markReminderWishedUseCase: MarkReminderWishedUseCase by lazy {
    MarkReminderWishedUseCase(reminderRepository)
  }
  val importContactsBirthdaysUseCase: ImportContactsBirthdaysUseCase by lazy {
    ImportContactsBirthdaysUseCase(
      contactsImporter = contactsBirthdayImporter,
      reminderRepository = reminderRepository,
      preferencesRepository = preferencesRepository,
    )
  }
  val reconcileAlarmsUseCase: ReconcileAlarmsUseCase by lazy {
    ReconcileAlarmsUseCase(
      reminderRepository = reminderRepository,
      preferencesRepository = preferencesRepository,
      scheduler = scheduler,
      onWidgetRefreshRequested = onWidgetRefreshRequested,
    )
  }
}

class RemindlyApplication : Application() {
  lateinit var container: AppContainer
    private set

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)

    AlarmReconcileWorker.enqueuePeriodicReconcile(this)

    appScope.launch {
      container.reconcileAlarmsUseCase()
    }
  }
}
