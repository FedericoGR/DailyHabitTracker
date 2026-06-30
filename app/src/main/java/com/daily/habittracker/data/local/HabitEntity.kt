package com.daily.habittracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.daily.habittracker.domain.model.Habit

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val reminderMessage: String? = null,
    val reminderUpdatedAt: Long? = null,
)

fun HabitEntity.toDomain(): Habit =
    Habit(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
        reminderEnabled = reminderEnabled,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        reminderMessage = reminderMessage,
        reminderUpdatedAt = reminderUpdatedAt,
    )

fun Habit.toEntity(): HabitEntity =
    HabitEntity(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
        reminderEnabled = reminderEnabled,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        reminderMessage = reminderMessage,
        reminderUpdatedAt = reminderUpdatedAt,
    )
