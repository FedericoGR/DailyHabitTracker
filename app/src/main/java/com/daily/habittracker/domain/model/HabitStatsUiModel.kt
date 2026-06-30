package com.daily.habittracker.domain.model

data class HabitStatsUiModel(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val completedThisMonth: Int = 0,
    val completionRateThisMonth: Int = 0,
    val totalCompleted: Int = 0,
)
