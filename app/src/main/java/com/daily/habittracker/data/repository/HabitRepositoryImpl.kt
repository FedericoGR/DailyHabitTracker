package com.daily.habittracker.data.repository

import com.daily.habittracker.data.local.HabitDao
import com.daily.habittracker.data.local.HabitDayMarkEntity
import com.daily.habittracker.data.local.HabitEntity
import com.daily.habittracker.data.local.PreferencesDataSource
import com.daily.habittracker.data.local.toDomain
import com.daily.habittracker.data.reminders.HabitReminderScheduler
import com.daily.habittracker.data.reminders.ReminderSchedulingResult
import com.daily.habittracker.domain.model.Habit
import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepositoryImpl(
    private val habitDao: HabitDao,
    private val preferencesDataSource: PreferencesDataSource,
    private val reminderScheduler: HabitReminderScheduler? = null,
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
) : HabitRepository {
    override val habits: Flow<List<Habit>> =
        habitDao.observeHabits().map { entities -> entities.map { it.toDomain() } }

    override val activeHabitId: Flow<String?> = preferencesDataSource.activeHabitId

    override fun observeMarksForHabit(habitId: String): Flow<List<HabitDayMark>> =
        habitDao.observeMarksForHabit(habitId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun createHabit(title: String): Habit {
        val now = nowMillis()
        val habit = HabitEntity(
            id = UUID.randomUUID().toString(),
            title = title,
            createdAt = now,
            updatedAt = now,
        )
        habitDao.insertHabit(habit)
        return habit.toDomain()
    }

    override suspend fun updateHabitTitle(
        habitId: String,
        title: String,
    ) {
        habitDao.updateHabitTitle(
            habitId = habitId,
            title = title,
            updatedAt = nowMillis(),
        )
        val habit = habitDao.getHabitById(habitId)?.toDomain()
        if (habit?.reminderEnabled == true) {
            reminderScheduler?.scheduleHabitReminder(habit)
        }
    }

    override suspend fun updateHabitReminder(
        habitId: String,
        enabled: Boolean,
        hour: Int?,
        minute: Int?,
        message: String?,
    ) {
        val now = nowMillis()
        habitDao.updateHabitReminder(
            habitId = habitId,
            enabled = enabled,
            hour = hour,
            minute = minute,
            message = message,
            updatedAt = now,
        )

        if (!enabled) {
            reminderScheduler?.cancelHabitReminder(habitId)
        } else {
            val habit = habitDao.getHabitById(habitId)?.toDomain()
            if (habit == null) {
                reminderScheduler?.cancelHabitReminder(habitId)
                return
            }
            val result = reminderScheduler?.scheduleHabitReminder(habit)
            if (result == ReminderSchedulingResult.InvalidTime) {
                reminderScheduler?.cancelHabitReminder(habitId)
            }
        }
    }

    override suspend fun deleteHabit(habitId: String) {
        reminderScheduler?.cancelHabitReminder(habitId)
        habitDao.deleteHabitById(habitId)
    }

    override suspend fun rescheduleAllEnabledReminders() {
        reminderScheduler?.rescheduleAllEnabledReminders()
    }

    override suspend fun setDayMark(
        habitId: String,
        date: LocalDate,
        status: HabitDayStatus?,
    ) {
        if (status == null) {
            habitDao.deleteDayMark(habitId, date.toString())
            return
        }

        val now = nowMillis()
        habitDao.upsertDayMark(
            HabitDayMarkEntity(
                habitId = habitId,
                date = date.toString(),
                status = status,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    override suspend fun setActiveHabitId(activeHabitId: String?) {
        preferencesDataSource.setActiveHabitId(activeHabitId)
    }
}
