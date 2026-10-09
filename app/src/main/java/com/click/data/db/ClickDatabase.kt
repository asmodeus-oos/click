package com.click.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [AlarmEntity::class, ZoneEntity::class, TimerEntity::class, StopwatchStateEntity::class, LapEntity::class],
    version = 5,
    exportSchema = true,
)
abstract class ClickDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun zoneDao(): ZoneDao
    abstract fun timerDao(): TimerDao
    abstract fun stopwatchDao(): StopwatchDao

    companion object {
        /** v1 (alarms only) → v2 (zones). Matches @Entity exactly or Room refuses. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `zones` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`zoneId` TEXT NOT NULL, " +
                        "`label` TEXT NOT NULL, " +
                        "`sortOrder` INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_zones_zoneId` " +
                        "ON `zones` (`zoneId`)",
                )
            }
        }

        /** v2 → v3: per-alarm behavior columns with safe defaults. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `alarms` ADD COLUMN `volumeRampSec` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `alarms` ADD COLUMN `vibration` TEXT NOT NULL DEFAULT 'standard'")
                db.execSQL("ALTER TABLE `alarms` ADD COLUMN `maxSnoozes` INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE `alarms` ADD COLUMN `challenge` TEXT NOT NULL DEFAULT 'none'")
                db.execSQL("ALTER TABLE `alarms` ADD COLUMN `themeVariant` TEXT NOT NULL DEFAULT 'auto'")
            }
        }

        /** v3 → v4: timers table. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `timers` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`label` TEXT NOT NULL, " +
                        "`totalMillis` INTEGER NOT NULL, " +
                        "`remainingMillis` INTEGER NOT NULL, " +
                        "`state` TEXT NOT NULL, " +
                        "`endElapsedRealtime` INTEGER NOT NULL, " +
                        "`wallEndMillis` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)",
                )
            }
        }

        /** v4 → v5: stopwatch state + laps. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `stopwatch_state` (" +
                        "`id` INTEGER PRIMARY KEY NOT NULL, " +
                        "`accumulatedMillis` INTEGER NOT NULL, " +
                        "`running` INTEGER NOT NULL, " +
                        "`startElapsedRealtime` INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `laps` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`lapNumber` INTEGER NOT NULL, " +
                        "`lapMillis` INTEGER NOT NULL, " +
                        "`totalMillis` INTEGER NOT NULL)",
                )
            }
        }
    }
}
