package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.NoOpReminderScheduler
import com.example.alarm.ReminderScheduler
import com.example.data.local.RemindlyDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.model.DeliveryChannel
import com.example.domain.model.OffsetType
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.model.ReminderGroup
import com.example.domain.model.ReminderOffset
import com.example.domain.model.RepeatRuleType
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.ui.editor.BulkReminderViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GroupsAndBulkAlertsTest {

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
  }

  @Test
  fun `bulkUpdateReminderOffsets updates ONLY offsets and reschedules without changing DOB or metadata`() = runTest {
    val db =
      Room.inMemoryDatabaseBuilder(context, RemindlyDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val scheduledIds = mutableListOf<Long>()
    val trackingScheduler =
      object : ReminderScheduler by NoOpReminderScheduler {
        override fun scheduleReminder(
          reminder: Reminder,
          defaultHour: Int,
          defaultMinute: Int,
          nowMillis: Long,
        ) {
          scheduledIds.add(reminder.id)
        }
      }
    try {
      val repo = ReminderRepository(db.reminderDao(), PreferencesRepository(context), trackingScheduler)
      val id1 =
        repo.saveReminder(
          Reminder(
            title = "Rahul Sharma",
            note = "College friend",
            category = ReminderCategory.BIRTHDAY,
            anchorYear = 1995,
            anchorMonth = 3,
            anchorDay = 14,
            yearKnown = true,
            hasExplicitTime = true,
            hour = 10,
            minute = 30,
            repeatRule = RepeatRuleType.YEARLY,
            offsets = listOf(
              ReminderOffset(offsetType = OffsetType.MINUTES_BEFORE, offsetValue = 0, deliveryChannel = DeliveryChannel.NOTIFICATION, isEnabled = true),
            ),
          )
        )
      val id2 =
        repo.saveReminder(
          Reminder(
            title = "Priya Nair",
            note = "Office teammate",
            category = ReminderCategory.ANNIVERSARY,
            anchorYear = 2020,
            anchorMonth = 11,
            anchorDay = 25,
            yearKnown = false,
            hasExplicitTime = false,
            hour = 9,
            minute = 0,
            repeatRule = RepeatRuleType.YEARLY,
            offsets = listOf(
              ReminderOffset(offsetType = OffsetType.MINUTES_BEFORE, offsetValue = 0, deliveryChannel = DeliveryChannel.NOTIFICATION, isEnabled = true),
            ),
          )
        )
      val untouchedId =
        repo.saveReminder(
          Reminder(
            title = "Vikram",
            category = ReminderCategory.BILL,
            anchorYear = 2026,
            anchorMonth = 12,
            anchorDay = 28,
            repeatRule = RepeatRuleType.MONTHLY,
            offsets = listOf(
              ReminderOffset(offsetType = OffsetType.HOURS_BEFORE, offsetValue = 2, deliveryChannel = DeliveryChannel.NOTIFICATION, isEnabled = true),
            ),
          )
        )

      scheduledIds.clear()

      val newOffsets = listOf(
        ReminderOffset(offsetType = OffsetType.DAYS_BEFORE, offsetValue = 2, deliveryChannel = DeliveryChannel.ALARM, isEnabled = true),
        ReminderOffset(offsetType = OffsetType.MINUTES_BEFORE, offsetValue = 15, deliveryChannel = DeliveryChannel.NOTIFICATION, isEnabled = true),
      )

      val count = repo.bulkUpdateReminderOffsets(listOf(id1, id2), newOffsets)
      assertEquals(2, count)
      assertEquals(setOf(id1, id2), scheduledIds.toSet())

      val after1 = repo.getReminderById(id1)!!
      assertEquals("Rahul Sharma", after1.title)
      assertEquals("College friend", after1.note)
      assertEquals(1995, after1.anchorYear)
      assertEquals(3, after1.anchorMonth)
      assertEquals(14, after1.anchorDay)
      assertTrue(after1.yearKnown)
      assertTrue(after1.hasExplicitTime)
      assertEquals(10, after1.hour)
      assertEquals(30, after1.minute)
      assertEquals(RepeatRuleType.YEARLY, after1.repeatRule)
      assertEquals(2, after1.offsets.size)
      assertTrue(after1.offsets.any { it.offsetType == OffsetType.DAYS_BEFORE && it.offsetValue == 2 && it.deliveryChannel == DeliveryChannel.ALARM })

      val after2 = repo.getReminderById(id2)!!
      assertEquals("Priya Nair", after2.title)
      assertEquals(2020, after2.anchorYear)
      assertEquals(11, after2.anchorMonth)
      assertEquals(25, after2.anchorDay)
      assertEquals(false, after2.yearKnown)
      assertEquals(2, after2.offsets.size)

      val untouched = repo.getReminderById(untouchedId)!!
      assertEquals(1, untouched.offsets.size)
      assertEquals(OffsetType.HOURS_BEFORE, untouched.offsets.first().offsetType)
    } finally {
      db.close()
    }
  }

  @Test
  fun `saveGroup, assignRemindersToGroup, and deleteGroup maintain members and propagate alerts`() = runTest {
    val db =
      Room.inMemoryDatabaseBuilder(context, RemindlyDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    try {
      val repo = ReminderRepository(db.reminderDao(), PreferencesRepository(context))
      val aliceId =
        repo.saveReminder(
          Reminder(
            title = "Alice",
            category = ReminderCategory.BIRTHDAY,
            anchorYear = 1994,
            anchorMonth = 6,
            anchorDay = 10,
            repeatRule = RepeatRuleType.YEARLY,
          )
        )
      val bobId =
        repo.saveReminder(
          Reminder(
            title = "Bob",
            category = ReminderCategory.BIRTHDAY,
            anchorYear = 1992,
            anchorMonth = 8,
            anchorDay = 19,
            repeatRule = RepeatRuleType.YEARLY,
          )
        )

      val officeAlerts = listOf(
        ReminderOffset(offsetType = OffsetType.DAYS_BEFORE, offsetValue = 1, deliveryChannel = DeliveryChannel.ALARM, isEnabled = true),
        ReminderOffset(offsetType = OffsetType.MINUTES_BEFORE, offsetValue = 30, deliveryChannel = DeliveryChannel.NOTIFICATION, isEnabled = true),
      )
      val officeId =
        repo.saveGroup(
          group = ReminderGroup(name = "Office", colorKey = "blue", offsets = officeAlerts),
          selectedMemberIds = setOf(aliceId),
          applyOffsetsToMembers = true,
        )

      val savedOffice = repo.getGroupById(officeId)!!
      assertEquals("Office", savedOffice.name)
      assertEquals(2, savedOffice.offsets.size)

      val aliceInOffice = repo.getReminderById(aliceId)!!
      assertEquals(officeId, aliceInOffice.groupId)
      assertTrue(aliceInOffice.offsets.any { it.offsetType == OffsetType.DAYS_BEFORE && it.offsetValue == 1 && it.deliveryChannel == DeliveryChannel.ALARM })

      // Assign existing contact Bob to Office and apply Office alerts
      repo.assignRemindersToGroup(listOf(bobId), officeId, applyGroupOffsets = true)
      val bobInOffice = repo.getReminderById(bobId)!!
      assertEquals(officeId, bobInOffice.groupId)
      assertEquals(aliceInOffice.offsets.size, bobInOffice.offsets.size)

      // Deleting the group leaves Alice & Bob saved with groupId == null
      repo.deleteGroup(officeId)
      assertNull(repo.getGroupById(officeId))
      assertNull(repo.getReminderById(aliceId)?.groupId)
      assertNull(repo.getReminderById(bobId)?.groupId)
      assertNotNull(repo.getReminderById(aliceId))
      assertNotNull(repo.getReminderById(bobId))
    } finally {
      db.close()
    }
  }

  @Test
  fun `room MIGRATION_4_5 preserves reminders and adds group tables`() = runTest {
    val dbFile = File(context.cacheDir, "migration_4_5_test.db")
    dbFile.delete()
    val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
    rawDb.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `reminders` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `uuid` TEXT NOT NULL,
        `title` TEXT NOT NULL,
        `note` TEXT NOT NULL,
        `category` TEXT NOT NULL,
        `anchorYear` INTEGER NOT NULL,
        `anchorMonth` INTEGER NOT NULL,
        `anchorDay` INTEGER NOT NULL,
        `yearKnown` INTEGER NOT NULL,
        `hasExplicitTime` INTEGER NOT NULL,
        `hour` INTEGER NOT NULL,
        `minute` INTEGER NOT NULL,
        `repeatRule` TEXT NOT NULL,
        `repeatInterval` INTEGER NOT NULL,
        `repeatDaysOfWeekMask` INTEGER NOT NULL,
        `isActive` INTEGER NOT NULL,
        `isCompleted` INTEGER NOT NULL,
        `nextOccurrenceEpochMillis` INTEGER NOT NULL,
        `lastCompletedOccurrenceEpochMillis` INTEGER,
        `activeOverrideOriginalEpochMillis` INTEGER,
        `lastFiredOffsetForOccurrenceMillis` INTEGER,
        `wishedForYear` INTEGER,
        `isDeleted` INTEGER NOT NULL,
        `deletedAtMillis` INTEGER,
        `createdAtMillis` INTEGER NOT NULL,
        `updatedAtMillis` INTEGER NOT NULL
      )
      """.trimIndent()
    )
    rawDb.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_reminders_uuid` ON `reminders` (`uuid`)")
    rawDb.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_isDeleted_isCompleted_nextOccurrenceEpochMillis` ON `reminders` (`isDeleted`, `isCompleted`, `nextOccurrenceEpochMillis`)")
    rawDb.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `reminder_offsets` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `reminderId` INTEGER NOT NULL,
        `offsetType` TEXT NOT NULL,
        `offsetValue` INTEGER NOT NULL,
        `exactEpochMillis` INTEGER,
        `deliveryChannel` TEXT NOT NULL,
        `isEnabled` INTEGER NOT NULL,
        FOREIGN KEY(`reminderId`) REFERENCES `reminders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
      )
      """.trimIndent()
    )
    rawDb.execSQL("CREATE INDEX IF NOT EXISTS `index_reminder_offsets_reminderId` ON `reminder_offsets` (`reminderId`)")
    rawDb.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `occurrence_overrides` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `reminderId` INTEGER NOT NULL,
        `originalEpochMillis` INTEGER NOT NULL,
        `overriddenEpochMillis` INTEGER,
        `isSkipped` INTEGER NOT NULL,
        `createdAtMillis` INTEGER NOT NULL,
        FOREIGN KEY(`reminderId`) REFERENCES `reminders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
      )
      """.trimIndent()
    )
    rawDb.execSQL("CREATE INDEX IF NOT EXISTS `index_occurrence_overrides_reminderId_originalEpochMillis` ON `occurrence_overrides` (`reminderId`, `originalEpochMillis`)")
    rawDb.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `reminder_history` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `reminderId` INTEGER NOT NULL,
        `reminderTitle` TEXT NOT NULL,
        `category` TEXT NOT NULL,
        `eventType` TEXT NOT NULL,
        `deliveryChannel` TEXT NOT NULL,
        `offsetLabel` TEXT NOT NULL,
        `occurrenceEpochMillis` INTEGER NOT NULL,
        `eventEpochMillis` INTEGER NOT NULL
      )
      """.trimIndent()
    )
    rawDb.execSQL("CREATE INDEX IF NOT EXISTS `index_reminder_history_eventEpochMillis` ON `reminder_history` (`eventEpochMillis`)")
    rawDb.execSQL("CREATE INDEX IF NOT EXISTS `index_reminder_history_reminderId_occurrenceEpochMillis_eventType` ON `reminder_history` (`reminderId`, `occurrenceEpochMillis`, `eventType`)")
    rawDb.execSQL(
      """
      INSERT INTO `reminders` VALUES (
        1, 'uuid-v4-1', 'Kiran', '', 'BIRTHDAY', 1996, 5, 12, 1, 0, 9, 0,
        'YEARLY', 1, 0, 1, 0, 1796614200000, NULL, NULL, NULL, 2026, 0, NULL, 1000, 1000
      )
      """.trimIndent()
    )
    rawDb.version = 4
    rawDb.close()

    val migratedDb =
      Room.databaseBuilder(context, RemindlyDatabase::class.java, dbFile.absolutePath)
        .addMigrations(RemindlyDatabase.MIGRATION_4_5)
        .allowMainThreadQueries()
        .build()
    try {
      val repo = ReminderRepository(migratedDb.reminderDao(), PreferencesRepository(context))
      val loaded = repo.getReminderById(1L)
      assertEquals("Kiran", loaded?.title)
      assertEquals(2026, loaded?.wishedForYear)
      assertNull(loaded?.groupId)

      val schoolId = repo.saveGroup(ReminderGroup(name = "School", colorKey = "emerald"))
      repo.assignRemindersToGroup(listOf(1L), schoolId, applyGroupOffsets = false)
      assertEquals(schoolId, repo.getReminderById(1L)?.groupId)
    } finally {
      migratedDb.close()
      dbFile.delete()
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `BulkReminderViewModel supports inline preview edits and batch group save`() = runTest {
    val testDispatcher = UnconfinedTestDispatcher(testScheduler)
    Dispatchers.setMain(testDispatcher)
    val db =
      Room.inMemoryDatabaseBuilder(context, RemindlyDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val vmStore = ViewModelStore()
    try {
      val prefsRepo = PreferencesRepository(context)
      val repo = ReminderRepository(db.reminderDao(), prefsRepo)
      val collegeAlerts = listOf(
        ReminderOffset(offsetType = OffsetType.DAYS_BEFORE, offsetValue = 3, deliveryChannel = DeliveryChannel.ALARM, isEnabled = true),
      )
      val collegeGroupId =
        repo.saveGroup(ReminderGroup(name = "College", colorKey = "violet", offsets = collegeAlerts))

      val vm = BulkReminderViewModel(repo, prefsRepo)
      vmStore.put("bulk_vm", vm)
      val initial = vm.uiState.first { !it.isLoading }
      assertTrue(initial.groups.any { it.id == collegeGroupId && it.name == "College" })

      vm.onQuickTextChanged("Rahul, 14 Mar\nPriya, 22 Jul 1995")
      assertEquals(2, vm.uiState.value.readyCount)

      // Inline-edit parsed entry 0 ("Rahul, 14 Mar" -> "Rahul Verma, 15 Apr 1996")
      vm.updateValidEntryInline(
        lineIndex = 0,
        newTitle = "Rahul Verma",
        newDate = IstDate(1996, 4, 15),
        yearKnown = true,
        hasExplicitTime = false,
        time = IstTime(9, 0),
      )
      val editedDraft = vm.uiState.value.effectiveQuickDrafts.first()
      assertEquals("Rahul Verma", editedDraft.title)
      assertEquals(4, editedDraft.date.month)
      assertEquals(15, editedDraft.date.day)
      assertTrue(editedDraft.yearKnown)

      vm.onBatchGroupSelected(collegeGroupId)
      val savedEventDeferred = async { vm.events.first() }
      vm.saveAll("Error")
      savedEventDeferred.await()

      val saved = repo.getAllNonDeletedRemindersOnce()
      assertEquals(2, saved.size)
      assertTrue(saved.all { it.groupId == collegeGroupId })
      assertTrue(saved.all { rem -> rem.offsets.any { it.offsetType == OffsetType.DAYS_BEFORE && it.offsetValue == 3 && it.deliveryChannel == DeliveryChannel.ALARM } })
    } finally {
      vmStore.clear()
      Dispatchers.resetMain()
      db.close()
    }
  }
}
