package com.daily.habittracker.domain.logic

object ReminderMessageRules {
    const val MaxLength = 120

    fun normalize(message: String): String =
        message.trim().take(MaxLength)

    fun resolveMessage(customMessage: String?, defaultMessage: String): String {
        val normalized = customMessage.orEmpty().trim()
        return normalized.ifBlank { defaultMessage }.take(MaxLength)
    }
}
