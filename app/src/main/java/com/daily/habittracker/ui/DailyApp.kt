package com.daily.habittracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.daily.habittracker.data.local.DailyDatabase
import com.daily.habittracker.data.local.PreferencesDataSource
import com.daily.habittracker.data.repository.HabitRepositoryImpl
import com.daily.habittracker.ui.home.HomeScreen
import com.daily.habittracker.ui.home.HomeViewModel

@Composable
fun DailyApp() {
    val context = LocalContext.current.applicationContext
    val repository = remember {
        val database = DailyDatabase.create(context)
        HabitRepositoryImpl(
            habitDao = database.habitDao(),
            preferencesDataSource = PreferencesDataSource(context),
        )
    }
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(repository),
    )

    HomeScreen(viewModel = viewModel)
}
