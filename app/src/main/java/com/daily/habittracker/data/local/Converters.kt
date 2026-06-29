package com.daily.habittracker.data.local

import androidx.room.TypeConverter
import com.daily.habittracker.domain.model.HabitDayStatus

class Converters {
    @TypeConverter
    fun fromHabitDayStatus(status: HabitDayStatus): String = status.name

    @TypeConverter
    fun toHabitDayStatus(value: String): HabitDayStatus = HabitDayStatus.valueOf(value)
}
