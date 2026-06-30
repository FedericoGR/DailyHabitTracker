package com.daily.habittracker.domain.model

data class Habit(
    val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val reminderMessage: String? = null,
    val reminderUpdatedAt: Long? = null,
)
