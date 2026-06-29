package com.daily.habittracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_day_marks WHERE habitId = :habitId ORDER BY date ASC")
    fun observeMarksForHabit(habitId: String): Flow<List<HabitDayMarkEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("UPDATE habits SET title = :title, updatedAt = :updatedAt WHERE id = :habitId")
    suspend fun updateHabitTitle(
        habitId: String,
        title: String,
        updatedAt: Long,
    )

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: String)

    @Upsert
    suspend fun upsertDayMark(mark: HabitDayMarkEntity)

    @Query("DELETE FROM habit_day_marks WHERE habitId = :habitId AND date = :date")
    suspend fun deleteDayMark(habitId: String, date: String)
}
