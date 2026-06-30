package com.daily.habittracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        HabitEntity::class,
        HabitDayMarkEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class DailyDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN reminderEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE habits ADD COLUMN reminderHour INTEGER")
                db.execSQL("ALTER TABLE habits ADD COLUMN reminderMinute INTEGER")
                db.execSQL("ALTER TABLE habits ADD COLUMN reminderMessage TEXT")
                db.execSQL("ALTER TABLE habits ADD COLUMN reminderUpdatedAt INTEGER")
            }
        }

        fun create(context: Context): DailyDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                DailyDatabase::class.java,
                "daily.db",
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
