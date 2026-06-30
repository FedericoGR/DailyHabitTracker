package com.daily.habittracker.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderStateRulesTest {
    @Test
    fun `disabled reminder is off`() {
        assertEquals(
            ReminderStatus.Off,
            ReminderStateRules.status(
                enabled = false,
                hour = null,
                minute = null,
                hasNotificationPermission = true,
                canScheduleExactAlarms = true,
            ),
        )
    }

    @Test
    fun `enabled reminder without time requires time`() {
        assertEquals(
            ReminderStatus.TimeRequired,
            ReminderStateRules.status(
                enabled = true,
                hour = null,
                minute = null,
                hasNotificationPermission = true,
                canScheduleExactAlarms = true,
            ),
        )
    }

    @Test
    fun `enabled reminder without notification permission needs permission`() {
        assertEquals(
            ReminderStatus.NotificationPermissionNeeded,
            ReminderStateRules.status(
                enabled = true,
                hour = 17,
                minute = 15,
                hasNotificationPermission = false,
                canScheduleExactAlarms = true,
            ),
        )
    }

    @Test
    fun `enabled reminder without exact alarm permission needs exact alarm permission`() {
        assertEquals(
            ReminderStatus.ExactAlarmPermissionNeeded,
            ReminderStateRules.status(
                enabled = true,
                hour = 17,
                minute = 15,
                hasNotificationPermission = true,
                canScheduleExactAlarms = false,
            ),
        )
    }

    @Test
    fun `enabled reminder with valid time and permissions is scheduled`() {
        assertEquals(
            ReminderStatus.Scheduled,
            ReminderStateRules.status(
                enabled = true,
                hour = 17,
                minute = 15,
                hasNotificationPermission = true,
                canScheduleExactAlarms = true,
            ),
        )
    }
}
