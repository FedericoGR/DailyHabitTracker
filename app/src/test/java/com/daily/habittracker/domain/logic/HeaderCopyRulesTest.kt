package com.daily.habittracker.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HeaderCopyRulesTest {
    @Test
    fun `greeting follows expected hour ranges`() {
        assertEquals(GreetingKey.Morning, HeaderCopyRules.getGreetingForHour(5))
        assertEquals(GreetingKey.Morning, HeaderCopyRules.getGreetingForHour(11))
        assertEquals(GreetingKey.Afternoon, HeaderCopyRules.getGreetingForHour(12))
        assertEquals(GreetingKey.Afternoon, HeaderCopyRules.getGreetingForHour(17))
        assertEquals(GreetingKey.Evening, HeaderCopyRules.getGreetingForHour(18))
        assertEquals(GreetingKey.Evening, HeaderCopyRules.getGreetingForHour(22))
        assertEquals(GreetingKey.Night, HeaderCopyRules.getGreetingForHour(23))
        assertEquals(GreetingKey.Night, HeaderCopyRules.getGreetingForHour(4))
    }

    @Test
    fun `daily phrase index is deterministic for the same date`() {
        val date = LocalDate.of(2026, 6, 29)

        assertEquals(
            HeaderCopyRules.getDailyPhraseIndex(date, phraseCount = 10),
            HeaderCopyRules.getDailyPhraseIndex(date, phraseCount = 10),
        )
    }

    @Test
    fun `daily phrase index can change across dates`() {
        val first = HeaderCopyRules.getDailyPhraseIndex(LocalDate.of(2026, 6, 29), phraseCount = 10)
        val second = HeaderCopyRules.getDailyPhraseIndex(LocalDate.of(2026, 6, 30), phraseCount = 10)

        assertNotEquals(first, second)
    }

    @Test
    fun `daily phrase index stays within phrase count`() {
        val index = HeaderCopyRules.getDailyPhraseIndex(LocalDate.of(2026, 6, 29), phraseCount = 10)

        assertTrue(index in 0 until 10)
    }

    @Test
    fun `daily phrase index handles invalid phrase count safely`() {
        assertEquals(0, HeaderCopyRules.getDailyPhraseIndex(LocalDate.of(2026, 6, 29), phraseCount = 0))
        assertEquals(0, HeaderCopyRules.getDailyPhraseIndex(LocalDate.of(2026, 6, 29), phraseCount = -1))
    }
}
