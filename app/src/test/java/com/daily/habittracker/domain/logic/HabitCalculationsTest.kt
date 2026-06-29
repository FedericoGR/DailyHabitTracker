package com.daily.habittracker.domain.logic

import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HabitCalculationsTest {
    @Test
    fun nextStatusCyclesFromUnmarkedToCompletedToMissedToUnmarked() {
        val completed = HabitCalculations.nextStatus(null)
        val missed = HabitCalculations.nextStatus(completed)
        val unmarked = HabitCalculations.nextStatus(missed)

        assertEquals(HabitDayStatus.Completed, completed)
        assertEquals(HabitDayStatus.Missed, missed)
        assertEquals(null, unmarked)
    }

    @Test
    fun weeklyCompletedCountCountsOnlyCompletedDaysInSundayToSaturdayWeek() {
        val today = LocalDate.of(2025, 6, 28)
        val marks = mapOf(
            mark(LocalDate.of(2025, 6, 22), HabitDayStatus.Completed),
            mark(LocalDate.of(2025, 6, 23), HabitDayStatus.Missed),
            mark(LocalDate.of(2025, 6, 24), HabitDayStatus.Completed),
            mark(LocalDate.of(2025, 6, 25), HabitDayStatus.Completed),
            mark(LocalDate.of(2025, 6, 28), HabitDayStatus.Completed),
            mark(LocalDate.of(2025, 6, 29), HabitDayStatus.Completed),
        )

        assertEquals(4, HabitCalculations.weeklyCompletedCount(marks, today))
    }

    @Test
    fun streakCountsBackFromTodayWhenTodayIsCompleted() {
        val today = LocalDate.of(2025, 6, 28)
        val marks = mapOf(
            mark(today, HabitDayStatus.Completed),
            mark(today.minusDays(1), HabitDayStatus.Completed),
            mark(today.minusDays(2), HabitDayStatus.Completed),
            mark(today.minusDays(3), HabitDayStatus.Missed),
        )

        assertEquals(3, HabitCalculations.streakCount(marks, today))
    }

    @Test
    fun streakIsOneWhenTodayCompletedAndYesterdayMissed() {
        val today = LocalDate.of(2025, 6, 28)
        val marks = mapOf(
            mark(today, HabitDayStatus.Completed),
            mark(today.minusDays(1), HabitDayStatus.Missed),
        )

        assertEquals(1, HabitCalculations.streakCount(marks, today))
    }

    @Test
    fun streakIsOneWhenTodayCompletedAndYesterdayUnmarked() {
        val today = LocalDate.of(2025, 6, 28)
        val marks = mapOf(
            mark(today, HabitDayStatus.Completed),
        )

        assertEquals(1, HabitCalculations.streakCount(marks, today))
    }

    @Test
    fun streakUsesYesterdayWhenTodayIsUnmarked() {
        val today = LocalDate.of(2025, 6, 28)
        val marks = mapOf(
            mark(today.minusDays(1), HabitDayStatus.Completed),
            mark(today.minusDays(2), HabitDayStatus.Completed),
            mark(today.minusDays(3), HabitDayStatus.Missed),
        )

        assertEquals(2, HabitCalculations.streakCount(marks, today))
    }

    @Test
    fun streakIsZeroWhenTodayIsMissedEvenIfYesterdayCompleted() {
        val today = LocalDate.of(2025, 6, 28)
        val marks = mapOf(
            mark(today, HabitDayStatus.Missed),
            mark(today.minusDays(1), HabitDayStatus.Completed),
        )

        assertEquals(0, HabitCalculations.streakCount(marks, today))
    }

    @Test
    fun streakIsHiddenWhenTodayIsMissedOrChainIsBroken() {
        val today = LocalDate.of(2025, 6, 28)
        val missedToday = mapOf(
            mark(today, HabitDayStatus.Missed),
            mark(today.minusDays(1), HabitDayStatus.Completed),
        )
        val brokenYesterday = mapOf(
            mark(today.minusDays(2), HabitDayStatus.Completed),
        )

        assertEquals(0, HabitCalculations.streakCount(missedToday, today))
        assertEquals(0, HabitCalculations.streakCount(brokenYesterday, today))
    }

    @Test
    fun futureDaysAreNotToggleable() {
        val today = LocalDate.of(2025, 6, 28)

        assertTrue(HabitCalculations.isToggleAllowed(today.minusDays(1), today))
        assertTrue(HabitCalculations.isToggleAllowed(today, today))
        assertFalse(HabitCalculations.isToggleAllowed(today.plusDays(1), today))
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
