package com.daily.habittracker.domain.model

import java.time.YearMonth

data class MonthUiModel(
    val yearMonth: YearMonth,
    val days: List<CalendarDayUiModel>,
)
