package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.alarm.AlarmReconcileWorker
import com.example.data.local.RemindlyDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ReminderRepository
import com.example.domain.contacts.buildContactBirthdayCandidates
import com.example.domain.contacts.parseContactBirthdayString
import com.example.domain.model.AppDisplaySize
import com.example.domain.model.AppThemeMode
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.model.UserPreferences
import com.example.domain.time.IstDate
import com.example.domain.time.RecurrenceCalculator
import com.example.ui.components.avatarColorsFor
import com.example.ui.components.extractAvatarGrapheme
import com.example.ui.editor.ReminderEditorViewModel
import androidx.lifecycle.ViewModelStore
import com.example.ui.theme.RemindlyTokens
import com.example.ui.theme.visualPaletteFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StaffUpgradeTests {

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
  }

  @Test
  fun `contacts birthday parser handles unknown year iso, full iso, regional and rejects bad dates`() {
    assertEquals(Triple(7, 22, null), parseContactBirthdayString("--07-22"))
    assertEquals(Triple(2, 29, null), parseContactBirthdayString("--02-29"))
    assertEquals(Triple(7, 22, 1995), parseContactBirthdayString("1995-07-22"))
    assertEquals(Triple(3, 14, 1998), parseContactBirthdayString("14/03/1998"))
    assertEquals(Triple(12, 7, null), parseContactBirthdayString("7 Dec"))
    assertEquals(Triple(3, 14, 1995), parseContactBirthdayString("Mar 14, 1995"))

    assertNull(parseContactBirthdayString(""))
    assertNull(parseContactBirthdayString("--02-30"))
    assertNull(parseContactBirthdayString("1999-02-29"))
    assertNull(parseContactBirthdayString("not a date"))
  }

  @Test
  fun `buildContactBirthdayCandidates detects duplicates and sorts new birthdays first`() {
    val saved =
      listOf(
        Reminder(
          id = 1L,
          title = "Rahul Verma",
          category = ReminderCategory.BIRTHDAY,
          anchorYear = 1994,
          anchorMonth = 3,
          anchorDay = 14,
          repeatRule = RepeatRuleType.YEARLY,
        )
      )

    val candidates =
      buildContactBirthdayCandidates(
        rawEntries =
          listOf(
            "Rahul Verma" to "1994-03-14",
            "Priya Sharma" to "--07-22",
            "Priya Sharma" to "1995-07-22", // same person/date deduplicated
            "प्रिया" to "1999-01-05",
            "Broken Entry" to "99-99-99",
          ),
        existingReminders = saved,
      )

    assertEquals(3, candidates.size)
    // Non-duplicates sorted before duplicate
    assertFalse(candidates[0].isAlreadySaved)
    assertFalse(candidates[1].isAlreadySaved)
    assertTrue(candidates[2].isAlreadySaved)
    assertEquals("Rahul Verma", candidates[2].name)
  }

  @Test
  fun `markWished sets wishedForYear, undo restores, and rollover clears wishedForYear`() = runTest {
    val db =
      Room.inMemoryDatabaseBuilder(context, RemindlyDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    try {
      val repo = ReminderRepository(db.reminderDao(), PreferencesRepository(context))
      val now = IstDate(2026, 11, 17).toEpochMillis(8, 0)
      val id =
        repo.saveReminder(
          Reminder(
            title = "Rohan",
            category = ReminderCategory.BIRTHDAY,
            anchorYear = 1996,
            anchorMonth = 11,
            anchorDay = 17,
            yearKnown = true,
            repeatRule = RepeatRuleType.YEARLY,
          ),
          nowMillis = now,
        )

      val previousWished = repo.markWished(id, nowMillis = now)
      assertNull(previousWished)
      assertEquals(2026, repo.getReminderById(id)?.wishedForYear)

      // Undo restores null
      repo.undoMarkWished(id, previousWishedForYear = null)
      assertNull(repo.getReminderById(id)?.wishedForYear)

      // Re-mark and rollover next year clears wishedForYear
      repo.markWished(id, nowMillis = now)
      assertEquals(2026, repo.getReminderById(id)?.wishedForYear)

      val nextYearNow = IstDate(2026, 11, 20).toEpochMillis(8, 0)
      val rolled = repo.rolloverPassedRecurringReminders(nowMillis = nextYearNow)
      assertEquals(1, rolled)
      val afterRollover = repo.getReminderById(id)!!
      assertEquals(IstDate(2027, 11, 17), IstDate.fromEpochMillis(afterRollover.nextOccurrenceEpochMillis))
      assertNull(afterRollover.wishedForYear)
    } finally {
      db.close()
    }
  }

  @Test
  fun `room MIGRATION_3_4 adds wishedForYear column while preserving existing reminders`() = runTest {
    val dbFile = File(context.cacheDir, "migration_3_4_test.db")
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
        `isDeleted` INTEGER NOT NULL,
        `deletedAtMillis` INTEGER,
        `createdAtMillis` INTEGER NOT NULL,
        `updatedAtMillis` INTEGER NOT NULL
      )
      """.trimIndent()
    )
    rawDb.execSQL(
      "CREATE UNIQUE INDEX IF NOT EXISTS `index_reminders_uuid` ON `reminders` (`uuid`)"
    )
    rawDb.execSQL(
      "CREATE INDEX IF NOT EXISTS `index_reminders_isDeleted_isCompleted_nextOccurrenceEpochMillis` ON `reminders` (`isDeleted`, `isCompleted`, `nextOccurrenceEpochMillis`)"
    )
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
    rawDb.execSQL(
      "CREATE INDEX IF NOT EXISTS `index_reminder_offsets_reminderId` ON `reminder_offsets` (`reminderId`)"
    )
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
    rawDb.execSQL(
      "CREATE INDEX IF NOT EXISTS `index_occurrence_overrides_reminderId_originalEpochMillis` ON `occurrence_overrides` (`reminderId`, `originalEpochMillis`)"
    )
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
    rawDb.execSQL(
      "CREATE INDEX IF NOT EXISTS `index_reminder_history_eventEpochMillis` ON `reminder_history` (`eventEpochMillis`)"
    )
    rawDb.execSQL(
      "CREATE INDEX IF NOT EXISTS `index_reminder_history_reminderId_occurrenceEpochMillis_eventType` ON `reminder_history` (`reminderId`, `occurrenceEpochMillis`, `eventType`)"
    )
    rawDb.execSQL(
      """
      INSERT INTO `reminders` VALUES (
        1, 'uuid-v3-1', 'Ananya', '', 'BIRTHDAY', 1998, 12, 7, 1, 0, 9, 0,
        'YEARLY', 1, 0, 1, 0, 1796614200000, NULL, NULL, NULL, 0, NULL, 1000, 1000
      )
      """.trimIndent()
    )
    rawDb.version = 3
    rawDb.close()

    val migratedDb =
      Room.databaseBuilder(context, RemindlyDatabase::class.java, dbFile.absolutePath)
        .addMigrations(RemindlyDatabase.MIGRATION_3_4, RemindlyDatabase.MIGRATION_4_5)
        .allowMainThreadQueries()
        .build()
    try {
      val repo = ReminderRepository(migratedDb.reminderDao(), PreferencesRepository(context))
      val loaded = repo.getReminderById(1L)
      assertEquals("Ananya", loaded?.title)
      assertNull(loaded?.wishedForYear)
    } finally {
      migratedDb.close()
      dbFile.delete()
    }
  }

  @Test
  fun `AlarmReconcileWorker executes successfully via WorkManager test builder`() = runTest {
    val worker = TestListenableWorkerBuilder<AlarmReconcileWorker>(context).build()
    val result = worker.doWork()
    assertEquals(ListenableWorker.Result.success(), result)
  }

  @Test
  fun `design tokens meet WCAG 4_5 contrast across Midnight Glass and Light Twin`() {
    val c = RemindlyTokens.ColorTokens
    val midnight = visualPaletteFor(AppThemeMode.AURORA, systemDark = true)
    assertEquals("Midnight Glass", AppThemeMode.AURORA.label)
    assertTrue(contrastRatio(midnight.textPrimary, midnight.background) >= 4.5)
    assertTrue(contrastRatio(midnight.textSecondary, midnight.background) >= 4.5)
    assertTrue(contrastRatio(midnight.textPrimary, c.MidnightCard) >= 4.5)
    assertTrue(contrastRatio(midnight.textSecondary, c.MidnightCard) >= 4.5)
    assertTrue(contrastRatio(midnight.textPrimary, c.MidnightBar) >= 4.5)
    assertTrue(contrastRatio(midnight.textPrimary, c.MidnightDialog) >= 4.5)
    assertTrue(contrastRatio(midnight.textDisabled, midnight.disabledContainer) >= 4.5)
    assertTrue(contrastRatio(midnight.onAccentGradient, midnight.accentGradientStart) >= 4.5)
    assertTrue(contrastRatio(midnight.onAccentGradient, midnight.accentGradientEnd) >= 4.5)
    assertTrue(contrastRatio(midnight.onPrimaryAccent, midnight.primaryAccent) >= 4.5)

    val light = visualPaletteFor(AppThemeMode.MONOCHROME_LIGHT, systemDark = false)
    assertEquals("Light Twin", AppThemeMode.MONOCHROME_LIGHT.label)
    assertTrue(contrastRatio(light.textPrimary, light.background) >= 4.5)
    assertTrue(contrastRatio(light.textSecondary, light.background) >= 4.5)
    assertTrue(contrastRatio(light.textPrimary, c.LightCard) >= 4.5)
    assertTrue(contrastRatio(light.textSecondary, c.LightCard) >= 4.5)
    assertTrue(contrastRatio(light.textPrimary, c.LightBar) >= 4.5)
    assertTrue(contrastRatio(light.textDisabled, light.disabledContainer) >= 4.5)
    assertTrue(contrastRatio(light.onPrimaryAccent, light.primaryAccent) >= 4.5)
    assertTrue(contrastRatio(light.onAccentGradient, light.accentGradientStart) >= 4.5)
    assertTrue(contrastRatio(light.onAccentGradient, light.accentGradientEnd) >= 4.5)

    c.DarkAvatarPairs.forEach { (bg, fg) -> assertTrue(contrastRatio(fg, bg) >= 4.5) }
    c.LightAvatarPairs.forEach { (bg, fg) -> assertTrue(contrastRatio(fg, bg) >= 4.5) }

    val a1 = avatarColorsFor("Priya Sharma", isDark = true)
    val a2 = avatarColorsFor("Priya Sharma", isDark = true)
    assertEquals(a1, a2)
    assertNotEquals(Color.Transparent, a1.first)
    assertEquals("प्रि", extractAvatarGrapheme("प्रिया शर्मा"))
    assertEquals("रा", extractAvatarGrapheme("राहुल"))
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `default display size is Medium and editor leaves date unset until picked without forced year`() = runTest {
    val defaultPrefs = UserPreferences()
    assertEquals(AppDisplaySize.MEDIUM, defaultPrefs.displaySize)
    assertEquals(AppThemeMode.AURORA, defaultPrefs.themeMode)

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
      val vm = ReminderEditorViewModel(reminderId = null, reminderRepository = repo, preferencesRepository = prefsRepo)
      vmStore.put("editor_vm", vm)

      val loadedState = vm.uiState.first { !it.isLoading }
      assertFalse(loadedState.hasCustomDate)
      assertFalse(loadedState.yearKnown)
      assertEquals(ReminderCategory.BIRTHDAY, loadedState.category)

      // Switching category before date picked keeps hasCustomDate == false and birthday/anniversary yearKnown == false
      vm.onCategorySelected(ReminderCategory.ANNIVERSARY)
      assertFalse(vm.uiState.value.hasCustomDate)
      assertFalse(vm.uiState.value.yearKnown)

      // Picking Dec 5 without year leaves yearKnown == false and previewOccurrence strictly future matching Dec 5
      vm.onBirthdayDateSelected(month = 12, day = 5, yearKnown = false, year = 1995)
      val picked = vm.uiState.value
      assertTrue(picked.hasCustomDate)
      assertFalse(picked.yearKnown)
      val now = IstDate(2026, 12, 6).toEpochMillis(9, 0)
      val nextOcc = picked.previewOccurrenceMillis(now)
      assertTrue(nextOcc > now)
      val nextDate = IstDate.fromEpochMillis(nextOcc)
      assertEquals(12, nextDate.month)
      assertEquals(5, nextDate.day)
      assertEquals(2027, nextDate.year)
    } finally {
      vmStore.clear()
      Dispatchers.resetMain()
      db.close()
    }
  }

  @Test
  fun `calendar day map returns all 4+ events to trigger overflow indicator`() {
    val events =
      (1..4).map { idx ->
        Reminder(
          id = idx.toLong(),
          title = "Event $idx",
          category = ReminderCategory.BIRTHDAY,
          anchorYear = 1995,
          anchorMonth = 12,
          anchorDay = 15,
          repeatRule = RepeatRuleType.YEARLY,
        )
      }
    val map = RecurrenceCalculator.remindersByDayInMonth(events, year = 2026, month = 12, defaultHour = 9, defaultMinute = 0)
    assertEquals(4, map[15]?.size)
  }

  private fun contrastRatio(fg: Color, bg: Color): Double {
    val l1 = relativeLuminance(fg)
    val l2 = relativeLuminance(bg)
    val brighter = max(l1, l2)
    val darker = min(l1, l2)
    return (brighter + 0.05) / (darker + 0.05)
  }

  private fun relativeLuminance(c: Color): Double {
    fun lin(v: Float): Double {
      val d = v.toDouble()
      return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * lin(c.red) + 0.7152 * lin(c.green) + 0.0722 * lin(c.blue)
  }
}
