package com.daily.habittracker.data.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.daily.habittracker.R
import com.daily.habittracker.data.local.HabitDao
import com.daily.habittracker.data.local.toDomain
import com.daily.habittracker.domain.logic.ReminderMessageRules
import com.daily.habittracker.domain.logic.ReminderScheduleRules
import com.daily.habittracker.domain.model.Habit
import java.time.ZoneId
import java.time.ZonedDateTime

class AndroidHabitReminderScheduler(
    private val context: Context,
    private val habitDao: HabitDao,
    private val permissionChecker: ReminderPermissionChecker = ReminderPermissionChecker(context),
    private val now: () -> ZonedDateTime = { ZonedDateTime.now(ZoneId.systemDefault()) },
) : HabitReminderScheduler {
    private val alarmManager: AlarmManager =
        context.getSystemService(AlarmManager::class.java)

    override fun scheduleHabitReminder(habit: Habit): ReminderSchedulingResult {
        cancelHabitReminder(habit.id)

        if (!habit.reminderEnabled) return ReminderSchedulingResult.Disabled
        val hour = habit.reminderHour ?: return ReminderSchedulingResult.InvalidTime
        val minute = habit.reminderMinute ?: return ReminderSchedulingResult.InvalidTime

        if (!permissionChecker.hasNotificationPermission()) {
            return ReminderSchedulingResult.NotificationPermissionNeeded
        }
        if (!permissionChecker.canScheduleExactAlarms()) {
            return ReminderSchedulingResult.ExactAlarmPermissionNeeded
        }

        NotificationHelper.ensureChannel(context)

        val triggerAt = ReminderScheduleRules.nextTriggerAt(
            now = now(),
            hour = hour,
            minute = minute,
        )
        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt.toInstant().toEpochMilli(),
                pendingIntentFor(habit),
            )
        } catch (exception: SecurityException) {
            return ReminderSchedulingResult.ExactAlarmPermissionNeeded
        }

        return ReminderSchedulingResult.Scheduled
    }

    override fun cancelHabitReminder(habitId: String) {
        existingPendingIntentFor(habitId)?.let { pendingIntent ->
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    override suspend fun rescheduleAllEnabledReminders() {
        habitDao.getEnabledReminderHabits()
            .map { it.toDomain() }
            .forEach { habit -> scheduleHabitReminder(habit) }
    }

    private fun pendingIntentFor(habit: Habit): PendingIntent {
        val defaultBody = context.getString(R.string.default_notification_body)
        return pendingIntentFor(
            intent = Intent(context, HabitReminderReceiver::class.java).apply {
                action = HabitReminderReceiver.ActionShowReminder
                data = reminderUri(habit.id)
                putExtra(HabitReminderReceiver.ExtraHabitId, habit.id)
                putExtra(HabitReminderReceiver.ExtraHabitTitle, habit.title)
                putExtra(
                    HabitReminderReceiver.ExtraReminderBody,
                    ReminderMessageRules.resolveMessage(habit.reminderMessage, defaultBody),
                )
                putExtra(HabitReminderReceiver.ExtraReminderHour, habit.reminderHour)
                putExtra(HabitReminderReceiver.ExtraReminderMinute, habit.reminderMinute)
            },
        )
    }

    private fun existingPendingIntentFor(habitId: String): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, HabitReminderReceiver::class.java).apply {
                action = HabitReminderReceiver.ActionShowReminder
                data = reminderUri(habitId)
            },
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun pendingIntentFor(intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun reminderUri(habitId: String): Uri =
        Uri.parse("daily://habit-reminder/$habitId")
}
