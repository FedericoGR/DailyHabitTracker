package com.daily.habittracker.data.backup

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class BackupImportValidatorTest {
    private val validator = BackupImportValidator()

    @Test
    fun `valid backup creates preview counts`() {
        val result = validator.validate(validBackup())

        val valid = assertIs<BackupValidationResult.Valid>(result)
        assertEquals(1, valid.preview.schemaVersion)
        assertEquals(1, valid.preview.habitCount)
        assertEquals(1, valid.preview.markCount)
        assertEquals(1, valid.preview.enabledReminderCount)
        assertEquals("2026-06-30T14:30:00Z", valid.preview.exportedAt)
    }

    @Test
    fun `missing schema version is invalid`() {
        val result = validator.validateJson("""{"habits":[],"marks":[]}""")

        assertInvalid(result, BackupValidationError.MissingSchemaVersion)
    }

    @Test
    fun `empty file is invalid json`() {
        assertInvalid(
            validator.validateJson(""),
            BackupValidationError.InvalidJson,
        )
    }

    @Test
    fun `missing habits array is invalid`() {
        assertInvalid(
            validator.validateJson("""{"schemaVersion":1,"marks":[]}"""),
            BackupValidationError.MissingHabits,
        )
    }

    @Test
    fun `missing marks array is invalid`() {
        assertInvalid(
            validator.validateJson("""{"schemaVersion":1,"habits":[]}"""),
            BackupValidationError.MissingMarks,
        )
    }

    @Test
    fun `unsupported schema version is invalid`() {
        assertInvalid(
            validator.validate(validBackup(schemaVersion = 99)),
            BackupValidationError.UnsupportedSchemaVersion,
        )
    }

    @Test
    fun `habit without title is invalid`() {
        assertInvalid(
            validator.validate(validBackup(habits = listOf(validHabit(title = "   ")))),
            BackupValidationError.InvalidHabitTitle,
        )
    }

    @Test
    fun `mark for missing habit is invalid`() {
        assertInvalid(
            validator.validate(validBackup(marks = listOf(validMark(habitId = "missing")))),
            BackupValidationError.InvalidMarkHabitId,
        )
    }

    @Test
    fun `invalid date is invalid`() {
        assertInvalid(
            validator.validate(validBackup(marks = listOf(validMark(date = "2026-02-30")))),
            BackupValidationError.InvalidDate,
        )
    }

    @Test
    fun `invalid status is invalid`() {
        assertInvalid(
            validator.validate(validBackup(marks = listOf(validMark(status = "Done")))),
            BackupValidationError.InvalidStatus,
        )
    }

    @Test
    fun `invalid reminder hour is invalid`() {
        assertInvalid(
            validator.validate(validBackup(habits = listOf(validHabit(reminderHour = 24)))),
            BackupValidationError.InvalidReminderTime,
        )
    }

    @Test
    fun `invalid reminder minute is invalid`() {
        assertInvalid(
            validator.validate(validBackup(habits = listOf(validHabit(reminderMinute = 60)))),
            BackupValidationError.InvalidReminderTime,
        )
    }

    @Test
    fun `enabled reminder without complete time is invalid`() {
        assertInvalid(
            validator.validate(validBackup(habits = listOf(validHabit(reminderHour = 17, reminderMinute = null)))),
            BackupValidationError.InvalidReminderTime,
        )
    }

    @Test
    fun `disabled reminder without time is valid`() {
        val result = validator.validate(
            validBackup(
                habits = listOf(
                    validHabit(
                        reminderEnabled = false,
                        reminderHour = null,
                        reminderMinute = null,
                        reminderMessage = null,
                    ),
                ),
                marks = emptyList(),
            ),
        )

        val valid = assertIs<BackupValidationResult.Valid>(result)
        assertEquals(0, valid.preview.enabledReminderCount)
    }

    @Test
    fun `long reminder message is invalid`() {
        assertInvalid(
            validator.validate(validBackup(habits = listOf(validHabit(reminderMessage = "a".repeat(121))))),
            BackupValidationError.InvalidReminderMessage,
        )
    }

    @Test
    fun `duplicate habit id is invalid`() {
        assertInvalid(
            validator.validate(validBackup(habits = listOf(validHabit(), validHabit()))),
            BackupValidationError.DuplicateHabitId,
        )
    }

    @Test
    fun `duplicate mark is invalid`() {
        assertInvalid(
            validator.validate(validBackup(marks = listOf(validMark(), validMark()))),
            BackupValidationError.DuplicateMark,
        )
    }

    private fun assertInvalid(
        result: BackupValidationResult,
        error: BackupValidationError,
    ) {
        val invalid = assertIs<BackupValidationResult.Invalid>(result)
        assertEquals(error, invalid.error)
    }

    private fun validBackup(
        schemaVersion: Int = DailyBackup.CurrentSchemaVersion,
        habits: List<BackupHabit> = listOf(validHabit()),
        marks: List<BackupMark> = listOf(validMark()),
    ): DailyBackup =
        DailyBackup(
            schemaVersion = schemaVersion,
            app = DailyBackup.AppName,
            exportedAt = "2026-06-30T14:30:00Z",
            habits = habits,
            marks = marks,
        )

    private fun validHabit(
        id: String = "habit-1",
        title: String = "Read 20 minutes",
        reminderEnabled: Boolean = true,
        reminderHour: Int? = 17,
        reminderMinute: Int? = 15,
        reminderMessage: String? = "Read before dinner",
    ): BackupHabit =
        BackupHabit(
            id = id,
            title = title,
            createdAt = 1L,
            updatedAt = 2L,
            reminderEnabled = reminderEnabled,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute,
            reminderMessage = reminderMessage,
            reminderUpdatedAt = 3L,
        )

    private fun validMark(
        habitId: String = "habit-1",
        date: String = "2026-06-30",
        status: String = "Completed",
    ): BackupMark =
        BackupMark(
            habitId = habitId,
            date = date,
            status = status,
            createdAt = 1L,
            updatedAt = 2L,
        )
}
