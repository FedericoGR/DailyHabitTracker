package com.daily.habittracker.domain.logic

import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalendarBuilderTest {
    @Test
    fun monthMarksFutureDaysAsDisabled() {
        val today = LocalDate.of(2025, 6, 28)
        val month = CalendarBuilder.buildMonth(
            yearMonth = YearMonth.of(2025, 6),
            marksByDate = emptyMap(),
            today = today,
        )

        assertFalse(month.days.first { it.date == today }.isFuture)
        assertTrue(month.days.first { it.date == today.plusDays(1) }.isFuture)
    }
}
