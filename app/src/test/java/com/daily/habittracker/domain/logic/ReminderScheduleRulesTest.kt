package com.daily.habittracker.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderScheduleRulesTest {
    private val zone = ZoneId.of("America/Buenos_Aires")

    @Test
    fun `next trigger is today when selected time has not passed`() {
        val now = ZonedDateTime.of(2026, 6, 30, 16, 0, 0, 0, zone)

        val next = ReminderScheduleRules.nextTriggerAt(now, hour = 17, minute = 15)

        assertEquals(ZonedDateTime.of(2026, 6, 30, 17, 15, 0, 0, zone), next)
    }

    @Test
    fun `next trigger is tomorrow when selected time already passed`() {
        val now = ZonedDateTime.of(2026, 6, 30, 18, 0, 0, 0, zone)

        val next = ReminderScheduleRules.nextTriggerAt(now, hour = 17, minute = 15)

        assertEquals(ZonedDateTime.of(2026, 7, 1, 17, 15, 0, 0, zone), next)
    }

    @Test
    fun `next trigger is tomorrow when selected time equals now`() {
        val now = ZonedDateTime.of(2026, 6, 30, 17, 15, 0, 0, zone)

        val next = ReminderScheduleRules.nextTriggerAt(now, hour = 17, minute = 15)

        assertEquals(ZonedDateTime.of(2026, 7, 1, 17, 15, 0, 0, zone), next)
    }

    @Test
    fun `next trigger keeps selected hour and minute across day change`() {
        val now = ZonedDateTime.of(2026, 6, 30, 23, 58, 0, 0, zone)

        val next = ReminderScheduleRules.nextTriggerAt(now, hour = 0, minute = 5)

        assertEquals(ZonedDateTime.of(2026, 7, 1, 0, 5, 0, 0, zone), next)
    }
}
