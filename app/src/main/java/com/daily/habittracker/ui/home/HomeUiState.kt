package com.daily.habittracker.ui.home

import com.daily.habittracker.domain.logic.CalendarBuilder
import com.daily.habittracker.domain.logic.ReminderStatus
import com.daily.habittracker.domain.model.Habit
import com.daily.habittracker.domain.model.HabitStatsUiModel
import com.daily.habittracker.domain.model.MonthUiModel
import com.daily.habittracker.domain.model.YearOverviewUiModel
import java.time.LocalDate
import java.time.YearMonth

data class HomeUiState(
    val isLoading: Boolean = true,
    val habits: List<Habit> = emptyList(),
    val activeHabitId: String? = null,
    val activeHabit: Habit? = null,
    val selectedMonth: YearMonth = YearMonth.now(),
    val month: MonthUiModel = CalendarBuilder.buildMonth(
        yearMonth = YearMonth.now(),
        marksByDate = emptyMap(),
        today = LocalDate.now(),
    ),
    val weeklyCompletedCount: Int = 0,
    val streakCount: Int = 0,
    val habitStats: HabitStatsUiModel = HabitStatsUiModel(),
    val isEditingTitle: Boolean = false,
    val titleDraft: String = "",
    val showCreateHabitDialog: Boolean = false,
    val showDeleteHabitDialog: Boolean = false,
    val showYearOverview: Boolean = false,
    val overviewYear: Int = YearMonth.now().year,
    val yearOverview: YearOverviewUiModel? = null,
    val reminderStatus: ReminderStatus = ReminderStatus.Off,
    val reminderDialog: ReminderDialogUiState? = null,
    val shouldRequestNotificationPermission: Boolean = false,
    val shouldCreateBackupDocument: Boolean = false,
    val shouldOpenBackupDocument: Boolean = false,
    val suggestedBackupFileName: String = "",
    val importBackupPreview: ImportBackupPreviewUiState? = null,
    val backupResultMessage: BackupResultMessage? = null,
)

data class ReminderDialogUiState(
    val enabled: Boolean,
    val hour: Int?,
    val minute: Int?,
    val message: String,
    val status: ReminderStatus,
)

data class ImportBackupPreviewUiState(
    val exportedAt: String?,
    val schemaVersion: Int,
    val habitCount: Int,
    val markCount: Int,
    val enabledReminderCount: Int,
)

enum class BackupResultMessage {
    Exported,
    ExportFailed,
    Imported,
    ImportFailed,
    InvalidBackup,
    UnsupportedVersion,
}
