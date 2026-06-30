package com.daily.habittracker.data.backup

import com.daily.habittracker.data.local.HabitDayMarkEntity
import com.daily.habittracker.data.local.HabitEntity
import com.daily.habittracker.domain.logic.HabitTitleRules
import com.daily.habittracker.domain.logic.ReminderMessageRules
import com.daily.habittracker.domain.model.HabitDayStatus

object BackupMapper {
    fun toHabitEntities(backup: DailyBackup): List<HabitEntity> =
        backup.habits.map { habit ->
            val enabled = habit.reminderEnabled
            HabitEntity(
                id = habit.id,
                title = HabitTitleRules.normalize(habit.title),
                createdAt = habit.createdAt,
                updatedAt = habit.updatedAt,
                reminderEnabled = enabled,
                reminderHour = habit.reminderHour,
                reminderMinute = habit.reminderMinute,
                reminderMessage = habit.reminderMessage
                    ?.let(ReminderMessageRules::normalize)
                    ?.ifBlank { null },
                reminderUpdatedAt = habit.reminderUpdatedAt,
            )
        }

    fun toMarkEntities(backup: DailyBackup): List<HabitDayMarkEntity> =
        backup.marks.map { mark ->
            HabitDayMarkEntity(
                habitId = mark.habitId,
                date = mark.date,
                status = HabitDayStatus.valueOf(mark.status),
                createdAt = mark.createdAt,
                updatedAt = mark.updatedAt,
            )
        }
}
