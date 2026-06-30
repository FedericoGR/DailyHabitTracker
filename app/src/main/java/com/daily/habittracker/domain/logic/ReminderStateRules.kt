package com.daily.habittracker.domain.logic

enum class ReminderStatus {
    Off,
    Scheduled,
    NotificationPermissionNeeded,
    ExactAlarmPermissionNeeded,
    TimeRequired,
}

object ReminderStateRules {
    fun status(
        enabled: Boolean,
        hour: Int?,
        minute: Int?,
        hasNotificationPermission: Boolean,
        canScheduleExactAlarms: Boolean,
    ): ReminderStatus {
        if (!enabled) return ReminderStatus.Off
        if (hour == null || minute == null) return ReminderStatus.TimeRequired
        if (!hasNotificationPermission) return ReminderStatus.NotificationPermissionNeeded
        if (!canScheduleExactAlarms) return ReminderStatus.ExactAlarmPermissionNeeded
        return ReminderStatus.Scheduled
    }
}
