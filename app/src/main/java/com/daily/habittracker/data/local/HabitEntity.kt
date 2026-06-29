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
)

fun HabitEntity.toDomain(): Habit =
    Habit(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

fun Habit.toEntity(): HabitEntity =
    HabitEntity(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
