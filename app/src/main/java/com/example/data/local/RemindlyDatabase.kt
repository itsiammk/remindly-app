package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    ReminderEntity::class,
    ReminderOffsetEntity::class,
    ReminderOccurrenceOverrideEntity::class,
    ReminderHistoryEntity::class,
    ReminderGroupEntity::class,
    ReminderGroupOffsetEntity::class,
  ],
  version = 5,
  exportSchema = false,
)
@TypeConverters(ReminderConverters::class)
abstract class RemindlyDatabase : RoomDatabase() {
  abstract fun reminderDao(): ReminderDao

  companion object {
    @Volatile private var instance: RemindlyDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE reminders ADD COLUMN activeOverrideOriginalEpochMillis INTEGER"
          )
          db.execSQL(
            "ALTER TABLE reminders ADD COLUMN lastFiredOffsetForOccurrenceMillis INTEGER"
          )
        }
      }

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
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
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminder_history_eventEpochMillis` ON `reminder_history` (`eventEpochMillis`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminder_history_reminderId_occurrenceEpochMillis_eventType` ON `reminder_history` (`reminderId`, `occurrenceEpochMillis`, `eventType`)"
          )
        }
      }

    val MIGRATION_3_4 =
      object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE reminders ADD COLUMN wishedForYear INTEGER")
        }
      }

    val MIGRATION_4_5 =
      object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reminder_groups` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `name` TEXT NOT NULL,
              `colorKey` TEXT NOT NULL,
              `createdAtMillis` INTEGER NOT NULL,
              `updatedAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminder_groups_name` ON `reminder_groups` (`name`)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reminder_group_offsets` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `groupId` INTEGER NOT NULL,
              `offsetType` TEXT NOT NULL,
              `offsetValue` INTEGER NOT NULL,
              `exactEpochMillis` INTEGER,
              `deliveryChannel` TEXT NOT NULL,
              `isEnabled` INTEGER NOT NULL,
              FOREIGN KEY(`groupId`) REFERENCES `reminder_groups`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminder_group_offsets_groupId` ON `reminder_group_offsets` (`groupId`)"
          )
          db.execSQL("ALTER TABLE reminders ADD COLUMN groupId INTEGER")
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_reminders_groupId` ON `reminders` (`groupId`)"
          )
        }
      }

    fun getInstance(context: Context): RemindlyDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                RemindlyDatabase::class.java,
                "remindly.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
              .build()
              .also { instance = it }
        }
  }
}
