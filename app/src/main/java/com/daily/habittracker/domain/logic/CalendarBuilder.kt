package com.daily.habittracker.domain.logic

import com.daily.habittracker.domain.model.CalendarDayUiModel
import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.MonthUiModel
import com.daily.habittracker.domain.model.YearOverviewUiModel
import java.time.YearMonth
import java.time.LocalDate

object CalendarBuilder {
    private const val DaysInCalendarGrid = 42

    fun buildMonth(
        yearMonth: YearMonth,
        marksByDate: Map<LocalDate, HabitDayMark>,
        today: LocalDate,
    ): MonthUiModel {
        val firstDay = yearMonth.atDay(1)
        val daysSinceSunday = firstDay.dayOfWeek.value % 7
        val gridStart = firstDay.minusDays(daysSinceSunday.toLong())
        val days = (0 until DaysInCalendarGrid).map { index ->
            val date = gridStart.plusDays(index.toLong())
            CalendarDayUiModel(
                date = date,
                dayOfMonth = date.dayOfMonth,
                status = marksByDate[date]?.status,
                isInSelectedMonth = YearMonth.from(date) == yearMonth,
                isFuture = date.isAfter(today),
                isToday = date == today,
            )
        }
        return MonthUiModel(yearMonth = yearMonth, days = days)
    }

    fun buildYear(
        year: Int,
        marksByDate: Map<LocalDate, HabitDayMark>,
        today: LocalDate,
    ): YearOverviewUiModel {
        val months = (1..12).map { month ->
            buildMonth(
                yearMonth = YearMonth.of(year, month),
                marksByDate = marksByDate,
                today = today,
            )
        }
        return YearOverviewUiModel(year = year, months = months)
    }
}
