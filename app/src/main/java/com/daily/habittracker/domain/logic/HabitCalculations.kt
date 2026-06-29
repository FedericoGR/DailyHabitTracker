package com.daily.habittracker.domain.logic

import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object HabitCalculations {
    fun nextStatus(current: HabitDayStatus?): HabitDayStatus? =
        when (current) {
            null -> HabitDayStatus.Completed
            HabitDayStatus.Completed -> HabitDayStatus.Missed
            HabitDayStatus.Missed -> null
        }

    fun isToggleAllowed(date: LocalDate, today: LocalDate): Boolean =
        !date.isAfter(today)

    fun weeklyCompletedCount(
        marksByDate: Map<LocalDate, HabitDayMark>,
        today: LocalDate,
    ): Int {
        val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        return (0L..6L).count { offset ->
            marksByDate[startOfWeek.plusDays(offset)]?.status == HabitDayStatus.Completed
        }
    }

    fun streakCount(
        marksByDate: Map<LocalDate, HabitDayMark>,
        today: LocalDate,
    ): Int {
        val todayStatus = marksByDate[today]?.status
        if (todayStatus == HabitDayStatus.Missed) return 0

        var cursor = if (todayStatus == HabitDayStatus.Completed) {
            today
        } else {
            today.minusDays(1)
        }
        var count = 0

        while (marksByDate[cursor]?.status == HabitDayStatus.Completed) {
            count += 1
            cursor = cursor.minusDays(1)
        }

        return count
    }
}
