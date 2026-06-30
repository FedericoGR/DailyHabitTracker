package com.daily.habittracker.domain.logic

import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class YearOverviewRulesTest {
    @Test
    fun `builds normal year with 365 in-month days`() {
        val year = CalendarBuilder.buildYear(
            year = 2025,
            marksByDate = emptyMap(),
            today = LocalDate.of(2025, 6, 30),
        )

        val inMonthDayCount = year.months.sumOf { month ->
            month.days.count { it.isInSelectedMonth }
        }

        assertEquals(365, inMonthDayCount)
    }

    @Test
    fun `builds leap year with february 29`() {
        val year = CalendarBuilder.buildYear(
            year = 2024,
            marksByDate = emptyMap(),
            today = LocalDate.of(2024, 2, 29),
        )

        val february = year.months.first { it.yearMonth.monthValue == 2 }

        assertEquals(29, february.days.count { it.isInSelectedMonth })
        assertEquals(29, february.days.first { it.date == LocalDate.of(2024, 2, 29) }.dayOfMonth)
    }

    @Test
    fun `marks from one year do not appear in another year`() {
        val year = CalendarBuilder.buildYear(
            year = 2026,
            marksByDate = mapOf(mark(LocalDate.of(2025, 6, 30), HabitDayStatus.Completed)),
            today = LocalDate.of(2026, 6, 30),
        )

        assertNull(
            year.months
                .flatMap { it.days }
                .first { it.date == LocalDate.of(2026, 6, 30) }
                .status,
        )
    }

    @Test
    fun `year with no data does not crash and remains unmarked`() {
        val year = CalendarBuilder.buildYear(
            year = 2030,
            marksByDate = emptyMap(),
            today = LocalDate.of(2026, 6, 30),
        )

        assertEquals(12, year.months.size)
        assertEquals(0, year.months.flatMap { it.days }.count { it.status != null })
    }

    @Test
    fun `future days do not become marked automatically`() {
        val today = LocalDate.of(2026, 6, 30)
        val year = CalendarBuilder.buildYear(
            year = 2026,
            marksByDate = emptyMap(),
            today = today,
        )
        val futureDay = year.months
            .flatMap { it.days }
            .first { it.date == today.plusDays(1) }

        assertFalse(futureDay.status == HabitDayStatus.Completed)
        assertFalse(futureDay.status == HabitDayStatus.Missed)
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
