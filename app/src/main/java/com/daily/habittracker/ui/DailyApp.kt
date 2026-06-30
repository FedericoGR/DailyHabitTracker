package com.daily.habittracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.daily.habittracker.data.backup.BackupRepositoryImpl
import com.daily.habittracker.data.local.DailyDatabase
import com.daily.habittracker.data.local.PreferencesDataSource
import com.daily.habittracker.data.reminders.AndroidHabitReminderScheduler
import com.daily.habittracker.data.reminders.ReminderPermissionChecker
import com.daily.habittracker.data.repository.HabitRepositoryImpl
import com.daily.habittracker.ui.home.HomeScreen
import com.daily.habittracker.ui.home.HomeViewModel

@Composable
fun DailyApp() {
    val context = LocalContext.current.applicationContext
    val appDependencies = remember {
        val database = DailyDatabase.create(context)
        val preferencesDataSource = PreferencesDataSource(context)
        val permissionChecker = ReminderPermissionChecker(context)
        val reminderScheduler = AndroidHabitReminderScheduler(
            context = context,
            habitDao = database.habitDao(),
            permissionChecker = permissionChecker,
        )
        DailyAppDependencies(
            repository = HabitRepositoryImpl(
                habitDao = database.habitDao(),
                preferencesDataSource = preferencesDataSource,
                reminderScheduler = reminderScheduler,
            ),
            reminderPermissionChecker = permissionChecker,
            backupRepository = BackupRepositoryImpl(
                habitDao = database.habitDao(),
                preferencesDataSource = preferencesDataSource,
                reminderScheduler = reminderScheduler,
            ),
        )
    }
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(
            repository = appDependencies.repository,
            reminderPermissionChecker = appDependencies.reminderPermissionChecker,
            backupRepository = appDependencies.backupRepository,
        ),
    )

    HomeScreen(viewModel = viewModel)
}

private data class DailyAppDependencies(
    val repository: HabitRepositoryImpl,
    val reminderPermissionChecker: ReminderPermissionChecker,
    val backupRepository: BackupRepositoryImpl,
)
