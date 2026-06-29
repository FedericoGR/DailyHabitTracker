package com.daily.habittracker.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dailyDataStore by preferencesDataStore(name = "daily_preferences")

class PreferencesDataSource(
    private val context: Context,
) {
    val activeHabitId: Flow<String?> =
        context.dailyDataStore.data.map { preferences ->
            preferences[ActiveHabitIdKey]
        }

    suspend fun setActiveHabitId(activeHabitId: String?) {
        context.dailyDataStore.edit { preferences ->
            if (activeHabitId == null) {
                preferences.remove(ActiveHabitIdKey)
            } else {
                preferences[ActiveHabitIdKey] = activeHabitId
            }
        }
    }

    private companion object {
        val ActiveHabitIdKey = stringPreferencesKey("active_habit_id")
    }
}
