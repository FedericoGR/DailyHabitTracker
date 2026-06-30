package com.daily.habittracker.data.backup

data class DailyBackup(
    val schemaVersion: Int,
    val app: String,
    val exportedAt: String?,
    val habits: List<BackupHabit>,
    val marks: List<BackupMark>,
) {
    companion object {
        const val CurrentSchemaVersion = 1
        const val AppName = "Daily Habit Tracker"
    }
}

data class BackupHabit(
    val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val reminderEnabled: Boolean,
    val reminderHour: Int?,
    val reminderMinute: Int?,
    val reminderMessage: String?,
    val reminderUpdatedAt: Long?,
)

data class BackupMark(
    val habitId: String,
    val date: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
)

data class BackupPreview(
    val schemaVersion: Int,
    val exportedAt: String?,
    val habitCount: Int,
    val markCount: Int,
    val enabledReminderCount: Int,
)

sealed interface BackupValidationResult {
    data class Valid(
        val backup: DailyBackup,
        val preview: BackupPreview,
    ) : BackupValidationResult

    data class Invalid(
        val error: BackupValidationError,
    ) : BackupValidationResult
}

enum class BackupValidationError {
    InvalidJson,
    MissingSchemaVersion,
    UnsupportedSchemaVersion,
    MissingHabits,
    MissingMarks,
    EmptyHabitId,
    InvalidHabitTitle,
    DuplicateHabitId,
    InvalidMarkHabitId,
    InvalidDate,
    InvalidStatus,
    InvalidReminderTime,
    InvalidReminderMessage,
    DuplicateMark,
}

class BackupValidationException(
    val error: BackupValidationError,
) : IllegalArgumentException(error.name)
