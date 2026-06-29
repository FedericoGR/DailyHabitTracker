package com.daily.habittracker.domain.model

import java.time.LocalDate

data class CalendarDayUiModel(
    val date: LocalDate,
    val dayOfMonth: Int,
    val status: HabitDayStatus?,
    val isInSelectedMonth: Boolean,
    val isFuture: Boolean,
    val isToday: Boolean,
)
