package com.daily.habittracker.domain.model

import java.time.LocalDate

data class HabitDayMark(
    val habitId: String,
    val date: LocalDate,
    val status: HabitDayStatus,
    val createdAt: Long,
    val updatedAt: Long,
)
