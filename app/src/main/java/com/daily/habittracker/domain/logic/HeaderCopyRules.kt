package com.daily.habittracker.domain.logic

import java.time.LocalDate

enum class GreetingKey {
    Morning,
    Afternoon,
    Evening,
    Night,
}

object HeaderCopyRules {
    fun getGreetingForHour(hour: Int): GreetingKey {
        val normalizedHour = Math.floorMod(hour, 24)
        return when (normalizedHour) {
            in 5..11 -> GreetingKey.Morning
            in 12..17 -> GreetingKey.Afternoon
            in 18..22 -> GreetingKey.Evening
            else -> GreetingKey.Night
        }
    }

    fun getDailyPhraseIndex(date: LocalDate, phraseCount: Int): Int {
        if (phraseCount <= 0) return 0
        return Math.floorMod(date.toEpochDay(), phraseCount.toLong()).toInt()
    }
}
