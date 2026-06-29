package com.daily.habittracker.domain.model

data class YearOverviewUiModel(
    val year: Int,
    val months: List<MonthUiModel>,
)
