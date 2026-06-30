package com.daily.habittracker.data.backup

import com.daily.habittracker.data.local.HabitDao
import com.daily.habittracker.data.local.PreferencesDataSource
import com.daily.habittracker.data.reminders.HabitReminderScheduler
import java.time.Instant

class BackupRepositoryImpl(
    private val habitDao: HabitDao,
    private val preferencesDataSource: PreferencesDataSource,
    private val reminderScheduler: HabitReminderScheduler? = null,
    private val codec: BackupJsonCodec = BackupJsonCodec(),
    private val validator: BackupImportValidator = BackupImportValidator(codec),
    private val nowInstant: () -> Instant = { Instant.now() },
) : BackupRepository {
    override suspend fun exportBackupJson(): String {
        val habits = habitDao.getAllHabits()
        val marks = habitDao.getAllMarks()
        return codec.encode(
            DailyBackup(
                schemaVersion = DailyBackup.CurrentSchemaVersion,
                app = DailyBackup.AppName,
                exportedAt = nowInstant().toString(),
                habits = habits.map { habit ->
                    BackupHabit(
                        id = habit.id,
                        title = habit.title,
                        createdAt = habit.createdAt,
                        updatedAt = habit.updatedAt,
                        reminderEnabled = habit.reminderEnabled,
                        reminderHour = habit.reminderHour,
                        reminderMinute = habit.reminderMinute,
                        reminderMessage = habit.reminderMessage,
                        reminderUpdatedAt = habit.reminderUpdatedAt,
                    )
                },
                marks = marks.map { mark ->
                    BackupMark(
                        habitId = mark.habitId,
                        date = mark.date,
                        status = mark.status.name,
                        createdAt = mark.createdAt,
                        updatedAt = mark.updatedAt,
                    )
                },
            ),
        )
    }

    override fun validateBackupJson(json: String): BackupValidationResult =
        validator.validateJson(json)

    override suspend fun importBackupReplace(backup: DailyBackup) {
        val validBackup = when (val result = validator.validate(backup)) {
            is BackupValidationResult.Valid -> result.backup
            is BackupValidationResult.Invalid -> throw BackupValidationException(result.error)
        }
        habitDao.getAllHabits().forEach { habit ->
            reminderScheduler?.cancelHabitReminder(habit.id)
        }

        val habits = BackupMapper.toHabitEntities(validBackup)
        val marks = BackupMapper.toMarkEntities(validBackup)
        habitDao.replaceAllData(habits = habits, marks = marks)
        preferencesDataSource.setActiveHabitId(habits.firstOrNull()?.id)
        reminderScheduler?.rescheduleAllEnabledReminders()
    }
}
