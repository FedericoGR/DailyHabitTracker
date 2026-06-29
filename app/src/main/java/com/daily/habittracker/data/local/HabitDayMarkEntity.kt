package com.daily.habittracker.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitDayStatus
import java.time.LocalDate

@Entity(
    tableName = "habit_day_marks",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("habitId")],
)
data class HabitDayMarkEntity(
    val habitId: String,
    val date: String,
    val status: HabitDayStatus,
    val createdAt: Long,
    val updatedAt: Long,
)

fun HabitDayMarkEntity.toDomain(): HabitDayMark =
    HabitDayMark(
        habitId = habitId,
        date = LocalDate.parse(date),
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

fun HabitDayMark.toEntity(): HabitDayMarkEntity =
    HabitDayMarkEntity(
        habitId = habitId,
        date = date.toString(),
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
