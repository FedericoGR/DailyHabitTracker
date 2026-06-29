package com.daily.habittracker.domain.logic

object HabitTitleRules {
    const val MaxLength = 48

    fun normalize(rawTitle: String): String =
        rawTitle.trim().take(MaxLength)
}
