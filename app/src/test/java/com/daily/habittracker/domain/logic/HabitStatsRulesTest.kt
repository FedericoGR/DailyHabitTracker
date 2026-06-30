package com.daily.habittracker.domain.logic

import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class HabitStatsRulesTest {
    @Test
    fun `best streak is zero without marks`() {
        assertEquals(0, HabitStatsRules.calculateBestStreak(emptyMap()))
    }

    @Test
    fun `best streak counts isolated completed day`() {
        val marks = mapOf(mark(LocalDate.of(2026, 6, 30), HabitDayStatus.Completed))

        assertEquals(1, HabitStatsRules.calculateBestStreak(marks))
    }

    @Test
    fun `best streak counts completed chain`() {
        val marks = mapOf(
            mark(LocalDate.of(2026, 6, 28), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 29), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 30), HabitDayStatus.Completed),
        )

        assertEquals(3, HabitStatsRules.calculateBestStreak(marks))
    }

    @Test
    fun `best streak is cut by missed day`() {
        val marks = mapOf(
            mark(LocalDate.of(2026, 6, 27), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 28), HabitDayStatus.Missed),
            mark(LocalDate.of(2026, 6, 29), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 30), HabitDayStatus.Completed),
        )

        assertEquals(2, HabitStatsRules.calculateBestStreak(marks))
    }

    @Test
    fun `best streak is cut by implicit unmarked day`() {
        val marks = mapOf(
            mark(LocalDate.of(2026, 6, 26), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 28), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 29), HabitDayStatus.Completed),
        )

        assertEquals(2, HabitStatsRules.calculateBestStreak(marks))
    }

    @Test
    fun `best streak crosses month`() {
        val marks = mapOf(
            mark(LocalDate.of(2026, 5, 31), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 1), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 2), HabitDayStatus.Completed),
        )

        assertEquals(3, HabitStatsRules.calculateBestStreak(marks))
    }

    @Test
    fun `best streak crosses year`() {
        val marks = mapOf(
            mark(LocalDate.of(2025, 12, 31), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 1, 1), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 1, 2), HabitDayStatus.Completed),
        )

        assertEquals(3, HabitStatsRules.calculateBestStreak(marks))
    }

    @Test
    fun `completed this month counts only completed days in current month up to today`() {
        val today = LocalDate.of(2026, 6, 30)
        val marks = mapOf(
            mark(LocalDate.of(2026, 5, 31), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 1), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 2), HabitDayStatus.Missed),
            mark(LocalDate.of(2026, 6, 30), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 7, 1), HabitDayStatus.Completed),
        )

        assertEquals(2, HabitStatsRules.calculateCompletedThisMonth(marks, today))
    }

    @Test
    fun `completion rate uses elapsed days through today`() {
        val today = LocalDate.of(2026, 6, 4)
        val marks = mapOf(
            mark(LocalDate.of(2026, 6, 1), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 2), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 6, 3), HabitDayStatus.Missed),
            mark(LocalDate.of(2026, 6, 5), HabitDayStatus.Completed),
        )

        assertEquals(50, HabitStatsRules.calculateCompletionRateThisMonth(marks, today))
    }

    @Test
    fun `completion rate rounds to nearest integer`() {
        val today = LocalDate.of(2026, 6, 3)
        val marks = mapOf(mark(LocalDate.of(2026, 6, 1), HabitDayStatus.Completed))

        assertEquals(33, HabitStatsRules.calculateCompletionRateThisMonth(marks, today))
    }

    @Test
    fun `total completed counts all completed marks`() {
        val marks = mapOf(
            mark(LocalDate.of(2025, 12, 31), HabitDayStatus.Completed),
            mark(LocalDate.of(2026, 1, 1), HabitDayStatus.Missed),
            mark(LocalDate.of(2026, 6, 30), HabitDayStatus.Completed),
        )

        assertEquals(2, HabitStatsRules.calculateTotalCompleted(marks))
    }

    private fun mark(
        date: LocalDate,
        status: HabitDayStatus,
    ): Pair<LocalDate, HabitDayMark> =
        date to HabitDayMark(
            habitId = "habit",
            date = date,
            status = status,
            createdAt = 0L,
            updatedAt = 0L,
        )
}
