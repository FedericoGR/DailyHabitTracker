package com.daily.habittracker.data.backup

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class BackupJsonCodecTest {
    private val codec = BackupJsonCodec()

    @Test
    fun `backup json includes schema habits marks and reminders`() {
        val backup = sampleBackup()

        val json = codec.encode(backup)
        val decoded = codec.decode(json)

        assertEquals(DailyBackup.CurrentSchemaVersion, decoded.schemaVersion)
        assertEquals(1, decoded.habits.size)
        assertEquals(1, decoded.marks.size)
        assertEquals(true, decoded.habits.first().reminderEnabled)
        assertEquals(17, decoded.habits.first().reminderHour)
        assertEquals("Read before dinner", decoded.habits.first().reminderMessage)
    }

    @Test
    fun `unmarked days are absent from backup marks`() {
        val backup = sampleBackup(marks = emptyList())

        val decoded = codec.decode(codec.encode(backup))

        assertFalse(decoded.marks.any { it.status == "Unmarked" })
        assertEquals(0, decoded.marks.size)
    }

    private fun sampleBackup(
        marks: List<BackupMark> = listOf(
            BackupMark(
                habitId = "habit-1",
                date = "2026-06-30",
                status = "Completed",
                createdAt = 1L,
                updatedAt = 2L,
            ),
        ),
    ): DailyBackup =
        DailyBackup(
            schemaVersion = DailyBackup.CurrentSchemaVersion,
            app = DailyBackup.AppName,
            exportedAt = "2026-06-30T14:30:00Z",
            habits = listOf(
                BackupHabit(
                    id = "habit-1",
                    title = "Read 20 minutes",
                    createdAt = 1L,
                    updatedAt = 2L,
                    reminderEnabled = true,
                    reminderHour = 17,
                    reminderMinute = 15,
                    reminderMessage = "Read before dinner",
                    reminderUpdatedAt = 3L,
                ),
            ),
            marks = marks,
        )
}
