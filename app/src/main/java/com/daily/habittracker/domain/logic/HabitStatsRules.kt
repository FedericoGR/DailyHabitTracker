package com.daily.habittracker.domain.logic

import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import com.daily.habittracker.domain.model.HabitStatsUiModel
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

object HabitStatsRules {
    fun calculateStats(
        marksByDate: Map<LocalDate, HabitDayMark>,
        today: LocalDate,
    ): HabitStatsUiModel =
        HabitStatsUiModel(
            currentStreak = HabitCalculations.streakCount(marksByDate, today),
            bestStreak = calculateBestStreak(marksByDate),
            completedThisMonth = calculateCompletedThisMonth(marksByDate, today),
            completionRateThisMonth = calculateCompletionRateThisMonth(marksByDate, today),
            totalCompleted = calculateTotalCompleted(marksByDate),
        )

    fun calculateBestStreak(marksByDate: Map<LocalDate, HabitDayMark>): Int {
        val completedDates = marksByDate
            .filterValues { it.status == HabitDayStatus.Completed }
            .keys
            .sorted()

        var best = 0
        var current = 0
        var previous: LocalDate? = null

        completedDates.forEach { date ->
            current = if (previous?.plusDays(1) == date) {
                current + 1
            } else {
                1
            }
            best = maxOf(best, current)
            previous = date
        }

        return best
    }

    fun calculateCompletedThisMonth(
        marksByDate: Map<LocalDate, HabitDayMark>,
        today: LocalDate,
    ): Int {
        val currentMonth = YearMonth.from(today)
        return marksByDate.count { (date, mark) ->
            YearMonth.from(date) == currentMonth &&
                !date.isAfter(today) &&
                mark.status == HabitDayStatus.Completed
        }
    }

    fun calculateCompletionRateThisMonth(
        marksByDate: Map<LocalDate, HabitDayMark>,
        today: LocalDate,
    ): Int {
        val elapsedDays = today.dayOfMonth
        if (elapsedDays <= 0) return 0
        val completed = calculateCompletedThisMonth(marksByDate, today)
        return ((completed.toDouble() / elapsedDays.toDouble()) * 100).roundToInt()
    }

    fun calculateTotalCompleted(marksByDate: Map<LocalDate, HabitDayMark>): Int =
        marksByDate.count { (_, mark) -> mark.status == HabitDayStatus.Completed }
}
