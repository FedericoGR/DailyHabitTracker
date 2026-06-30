package com.daily.habittracker.ui.home

import java.time.LocalDate

sealed interface HomeEvent {
    data object CreateHabitClicked : HomeEvent
    data object DismissCreateHabit : HomeEvent
    data class CreateHabit(val title: String) : HomeEvent
    data class SelectHabit(val habitId: String) : HomeEvent
    data object PreviousMonth : HomeEvent
    data object NextMonth : HomeEvent
    data class ToggleDay(val date: LocalDate) : HomeEvent
    data object StartTitleEditing : HomeEvent
    data class TitleDraftChanged(val title: String) : HomeEvent
    data object CommitTitleEditing : HomeEvent
    data object CancelTitleEditing : HomeEvent
    data object DeleteHabitClicked : HomeEvent
    data object DismissDeleteHabit : HomeEvent
    data object ConfirmDeleteHabit : HomeEvent
    data object ShowYearOverview : HomeEvent
    data object DismissYearOverview : HomeEvent
    data object PreviousOverviewYear : HomeEvent
    data object NextOverviewYear : HomeEvent
    data object OpenReminderDialog : HomeEvent
    data object DismissReminderDialog : HomeEvent
    data class ReminderEnabledChanged(val enabled: Boolean) : HomeEvent
    data class ReminderTimeChanged(val hour: Int, val minute: Int) : HomeEvent
    data class ReminderMessageChanged(val message: String) : HomeEvent
    data object SaveReminderClicked : HomeEvent
    data object NotificationPermissionRequestShown : HomeEvent
    data class NotificationPermissionResult(val granted: Boolean) : HomeEvent
    data object RefreshReminderPermissions : HomeEvent
    data object ExportBackupClicked : HomeEvent
    data object CreateBackupDocumentLaunched : HomeEvent
    data class ExportBackupFinished(val success: Boolean) : HomeEvent
    data object ImportBackupClicked : HomeEvent
    data object OpenBackupDocumentLaunched : HomeEvent
    data object ImportBackupFileReadFailed : HomeEvent
    data object DismissImportBackupPreview : HomeEvent
    data object ConfirmImportBackup : HomeEvent
    data object BackupResultMessageShown : HomeEvent
}
