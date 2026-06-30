package com.daily.habittracker.data.reminders

import com.daily.habittracker.domain.model.Habit

interface HabitReminderScheduler {
    fun scheduleHabitReminder(habit: Habit): ReminderSchedulingResult
    fun cancelHabitReminder(habitId: String)
    suspend fun rescheduleAllEnabledReminders()
}

enum class ReminderSchedulingResult {
    Scheduled,
    Disabled,
    InvalidTime,
    NotificationPermissionNeeded,
    ExactAlarmPermissionNeeded,
}
