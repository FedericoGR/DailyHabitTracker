package com.daily.habittracker.data.backup

import kotlin.test.Test
import kotlin.test.assertEquals

class BackupMapperTest {
    @Test
    fun `valid backup maps to internal entities`() {
        val backup = backup(
            title = "Read 20 minutes",
            reminderMessage = "Take a quiet minute",
        )

        val habits = BackupMapper.toHabitEntities(backup)
        val marks = BackupMapper.toMarkEntities(backup)

        assertEquals("Read 20 minutes", habits.first().title)
        assertEquals("Take a quiet minute", habits.first().reminderMessage)
        assertEquals("habit-1", marks.first().habitId)
        assertEquals("Completed", marks.first().status.name)
    }

    @Test
    fun `titles and reminder messages are trimmed on import mapping`() {
        val backup = backup(
            title = "  Read 20 minutes  ",
            reminderMessage = "  Read before dinner  ",
        )

        val habit = BackupMapper.toHabitEntities(backup).first()

        assertEquals("Read 20 minutes", habit.title)
        assertEquals("Read before dinner", habit.reminderMessage)
    }

    private fun backup(
        title: String,
        reminderMessage: String?,
    ): DailyBackup =
        DailyBackup(
            schemaVersion = DailyBackup.CurrentSchemaVersion,
            app = DailyBackup.AppName,
            exportedAt = "2026-06-30T14:30:00Z",
            habits = listOf(
                BackupHabit(
                    id = "habit-1",
                    title = title,
                    createdAt = 1L,
                    updatedAt = 2L,
                    reminderEnabled = true,
                    reminderHour = 17,
                    reminderMinute = 15,
                    reminderMessage = reminderMessage,
                    reminderUpdatedAt = 3L,
                ),
            ),
            marks = listOf(
                BackupMark(
                    habitId = "habit-1",
                    date = "2026-06-30",
                    status = "Completed",
                    createdAt = 1L,
                    updatedAt = 2L,
                ),
            ),
        )
}
