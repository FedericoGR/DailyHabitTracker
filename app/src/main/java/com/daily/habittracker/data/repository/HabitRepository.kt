package com.daily.habittracker.data.repository

import com.daily.habittracker.domain.model.Habit
import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    val habits: Flow<List<Habit>>
    val activeHabitId: Flow<String?>

    fun observeMarksForHabit(habitId: String): Flow<List<HabitDayMark>>

    suspend fun createHabit(title: String): Habit

    suspend fun updateHabitTitle(
        habitId: String,
        title: String,
    )

    suspend fun updateHabitReminder(
        habitId: String,
        enabled: Boolean,
        hour: Int?,
        minute: Int?,
        message: String?,
    )

    suspend fun deleteHabit(habitId: String)

    suspend fun rescheduleAllEnabledReminders()

    suspend fun setDayMark(
        habitId: String,
        date: LocalDate,
        status: HabitDayStatus?,
    )

    suspend fun setActiveHabitId(activeHabitId: String?)
}
