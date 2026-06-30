package com.daily.habittracker.data.backup

import com.daily.habittracker.domain.logic.HabitTitleRules
import com.daily.habittracker.domain.logic.ReminderMessageRules
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.LocalDate

class BackupImportValidator(
    private val codec: BackupJsonCodec = BackupJsonCodec(),
) {
    fun validateJson(json: String): BackupValidationResult {
        val backup = try {
            codec.decode(json)
        } catch (exception: BackupValidationException) {
            return BackupValidationResult.Invalid(exception.error)
        }
        return validate(backup)
    }

    fun validate(backup: DailyBackup): BackupValidationResult {
        if (backup.schemaVersion != DailyBackup.CurrentSchemaVersion) {
            return BackupValidationResult.Invalid(BackupValidationError.UnsupportedSchemaVersion)
        }

        val habitIds = mutableSetOf<String>()
        backup.habits.forEach { habit ->
            if (habit.id.isBlank()) {
                return BackupValidationResult.Invalid(BackupValidationError.EmptyHabitId)
            }
            if (!habitIds.add(habit.id)) {
                return BackupValidationResult.Invalid(BackupValidationError.DuplicateHabitId)
            }
            if (HabitTitleRules.normalize(habit.title).isBlank()) {
                return BackupValidationResult.Invalid(BackupValidationError.InvalidHabitTitle)
            }
            if (!isReminderTimeValid(habit)) {
                return BackupValidationResult.Invalid(BackupValidationError.InvalidReminderTime)
            }
            if (habit.reminderMessage != null && habit.reminderMessage.trim().length > ReminderMessageRules.MaxLength) {
                return BackupValidationResult.Invalid(BackupValidationError.InvalidReminderMessage)
            }
        }

        val markKeys = mutableSetOf<String>()
        backup.marks.forEach { mark ->
            if (mark.habitId !in habitIds) {
                return BackupValidationResult.Invalid(BackupValidationError.InvalidMarkHabitId)
            }
            if (!isIsoDate(mark.date)) {
                return BackupValidationResult.Invalid(BackupValidationError.InvalidDate)
            }
            if (runCatching { HabitDayStatus.valueOf(mark.status) }.isFailure) {
                return BackupValidationResult.Invalid(BackupValidationError.InvalidStatus)
            }
            if (!markKeys.add("${mark.habitId}|${mark.date}")) {
                return BackupValidationResult.Invalid(BackupValidationError.DuplicateMark)
            }
        }

        return BackupValidationResult.Valid(
            backup = backup,
            preview = BackupPreview(
                schemaVersion = backup.schemaVersion,
                exportedAt = backup.exportedAt,
                habitCount = backup.habits.size,
                markCount = backup.marks.size,
                enabledReminderCount = backup.habits.count { it.reminderEnabled },
            ),
        )
    }

    private fun isReminderTimeValid(habit: BackupHabit): Boolean {
        val hour = habit.reminderHour
        val minute = habit.reminderMinute
        val bothNull = hour == null && minute == null
        if (!habit.reminderEnabled && bothNull) return true
        if (hour == null || minute == null) return false
        return hour in 0..23 && minute in 0..59
    }

    private fun isIsoDate(rawDate: String): Boolean {
        val parsed = runCatching { LocalDate.parse(rawDate) }.getOrNull() ?: return false
        return parsed.toString() == rawDate
    }
}
