package com.daily.habittracker.domain.model

data class Habit(
    val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
)
