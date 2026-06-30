package com.daily.habittracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :habitId LIMIT 1")
    suspend fun getHabitById(habitId: String): HabitEntity?

    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    suspend fun getAllHabits(): List<HabitEntity>

    @Query("SELECT * FROM habit_day_marks WHERE habitId = :habitId ORDER BY date ASC")
    fun observeMarksForHabit(habitId: String): Flow<List<HabitDayMarkEntity>>

    @Query("SELECT * FROM habit_day_marks ORDER BY habitId ASC, date ASC")
    suspend fun getAllMarks(): List<HabitDayMarkEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("UPDATE habits SET title = :title, updatedAt = :updatedAt WHERE id = :habitId")
    suspend fun updateHabitTitle(
        habitId: String,
        title: String,
        updatedAt: Long,
    )

    @Query(
        """
        UPDATE habits
        SET reminderEnabled = :enabled,
            reminderHour = :hour,
            reminderMinute = :minute,
            reminderMessage = :message,
            reminderUpdatedAt = :updatedAt,
            updatedAt = :updatedAt
        WHERE id = :habitId
        """,
    )
    suspend fun updateHabitReminder(
        habitId: String,
        enabled: Boolean,
        hour: Int?,
        minute: Int?,
        message: String?,
        updatedAt: Long,
    )

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: String)

    @Query("SELECT * FROM habits WHERE reminderEnabled = 1 AND reminderHour IS NOT NULL AND reminderMinute IS NOT NULL")
    suspend fun getEnabledReminderHabits(): List<HabitEntity>

    @Upsert
    suspend fun upsertDayMark(mark: HabitDayMarkEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDayMarks(marks: List<HabitDayMarkEntity>)

    @Query("DELETE FROM habit_day_marks WHERE habitId = :habitId AND date = :date")
    suspend fun deleteDayMark(habitId: String, date: String)

    @Query("DELETE FROM habit_day_marks")
    suspend fun deleteAllDayMarks()

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()

    @Transaction
    suspend fun replaceAllData(
        habits: List<HabitEntity>,
        marks: List<HabitDayMarkEntity>,
    ) {
        deleteAllDayMarks()
        deleteAllHabits()
        if (habits.isNotEmpty()) {
            insertHabits(habits)
        }
        if (marks.isNotEmpty()) {
            insertDayMarks(marks)
        }
    }
}
