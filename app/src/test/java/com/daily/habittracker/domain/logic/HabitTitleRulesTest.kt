package com.daily.habittracker.domain.logic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class HabitTitleRulesTest {
    @Test
    fun normalizeKeepsSpacesAsHumanText() {
        assertEquals("Read 20 minutes", HabitTitleRules.normalize("Read 20 minutes"))
        assertFalse(HabitTitleRules.normalize("Read 20 minutes").contains("%20"))
    }

    @Test
    fun normalizeKeepsSimpleCharacters() {
        assertEquals("No sugar", HabitTitleRules.normalize("No sugar"))
    }

    @Test
    fun normalizeTrimsAndLimitsTo48Characters() {
        val longTitle = "  ${"a".repeat(60)}  "

        assertEquals(48, HabitTitleRules.normalize(longTitle).length)
    }

    @Test
    fun normalizeTrimsLeadingAndTrailingSpaces() {
        assertEquals("Read 20 minutes", HabitTitleRules.normalize("  Read 20 minutes  "))
    }

    @Test
    fun normalizeCanReturnBlankForEmptyValidation() {
        assertEquals("", HabitTitleRules.normalize("   "))
    }

    @Test
    fun normalizePreservesInternalSpaces() {
        assertEquals("Read 20 minutes", HabitTitleRules.normalize("Read 20 minutes"))
    }
}
