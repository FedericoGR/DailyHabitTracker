package com.daily.habittracker.domain.logic

import java.time.ZonedDateTime

object ReminderScheduleRules {
    fun nextTriggerAt(
        now: ZonedDateTime,
        hour: Int,
        minute: Int,
    ): ZonedDateTime {
        val todayAtTime = now
            .withHour(hour)
            .withMinute(minute)
            .withSecond(0)
            .withNano(0)

        return if (todayAtTime.isAfter(now)) {
            todayAtTime
        } else {
            todayAtTime.plusDays(1)
        }
    }
}
