package com.daily.habittracker.data.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.daily.habittracker.domain.logic.ReminderScheduleRules
import java.time.ZoneId
import java.time.ZonedDateTime

class HabitReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ActionShowReminder) return

        val habitId = intent.getStringExtra(ExtraHabitId) ?: return
        val title = intent.getStringExtra(ExtraHabitTitle) ?: return
        val body = intent.getStringExtra(ExtraReminderBody) ?: return
        val hour = intent.getIntExtra(ExtraReminderHour, -1)
        val minute = intent.getIntExtra(ExtraReminderMinute, -1)

        NotificationHelper.showHabitReminder(
            context = context,
            habitId = habitId,
            title = title,
            body = body,
        )

        if (hour !in 0..23 || minute !in 0..59) return
        val permissionChecker = ReminderPermissionChecker(context)
        if (!permissionChecker.hasNotificationPermission() || !permissionChecker.canScheduleExactAlarms()) {
            return
        }

        val nextTrigger = ReminderScheduleRules.nextTriggerAt(
            now = ZonedDateTime.now(ZoneId.systemDefault()),
            hour = hour,
            minute = minute,
        )
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTrigger.toInstant().toEpochMilli(),
                PendingIntent.getBroadcast(
                    context,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
        } catch (exception: SecurityException) {
            return
        }
    }

    companion object {
        const val ActionShowReminder = "com.daily.habittracker.action.SHOW_REMINDER"
        const val ExtraHabitId = "extra_habit_id"
        const val ExtraHabitTitle = "extra_habit_title"
        const val ExtraReminderBody = "extra_reminder_body"
        const val ExtraReminderHour = "extra_reminder_hour"
        const val ExtraReminderMinute = "extra_reminder_minute"
    }
}
