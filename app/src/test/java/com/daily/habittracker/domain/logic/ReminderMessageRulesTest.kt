package com.daily.habittracker.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderMessageRulesTest {
    @Test
    fun `empty custom message resolves to default`() {
        assertEquals(
            "Time to check in.",
            ReminderMessageRules.resolveMessage("   ", "Time to check in."),
        )
    }

    @Test
    fun `message is trimmed`() {
        assertEquals("Take a tiny step", ReminderMessageRules.normalize("  Take a tiny step  "))
    }

    @Test
    fun `message is capped at max length`() {
        val longMessage = "a".repeat(ReminderMessageRules.MaxLength + 20)

        assertEquals(ReminderMessageRules.MaxLength, ReminderMessageRules.normalize(longMessage).length)
    }

    @Test
    fun `normal message with spaces is preserved`() {
        assertEquals(
            "Read 20 minutes",
            ReminderMessageRules.normalize("Read 20 minutes"),
        )
    }
}
