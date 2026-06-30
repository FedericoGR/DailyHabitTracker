package com.daily.habittracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.daily.habittracker.data.backup.BackupRepository
import com.daily.habittracker.data.backup.BackupValidationError
import com.daily.habittracker.data.backup.BackupValidationResult
import com.daily.habittracker.data.backup.DailyBackup
import com.daily.habittracker.data.reminders.ReminderPermissionChecker
import com.daily.habittracker.data.repository.HabitRepository
import com.daily.habittracker.domain.logic.CalendarBuilder
import com.daily.habittracker.domain.logic.HabitCalculations
import com.daily.habittracker.domain.logic.HabitStatsRules
import com.daily.habittracker.domain.logic.HabitTitleRules
import com.daily.habittracker.domain.logic.ReminderMessageRules
import com.daily.habittracker.domain.logic.ReminderStateRules
import com.daily.habittracker.domain.logic.ReminderStatus
import com.daily.habittracker.domain.model.Habit
import com.daily.habittracker.domain.model.HabitDayMark
import com.daily.habittracker.domain.model.HabitStatsUiModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: HabitRepository,
    private val reminderPermissionChecker: ReminderPermissionChecker,
    private val backupRepository: BackupRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {
    private val selectedMonth = kotlinx.coroutines.flow.MutableStateFlow(YearMonth.now(clock))
    private val isEditingTitle = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val titleDraft = kotlinx.coroutines.flow.MutableStateFlow("")
    private val showCreateHabitDialog = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val showDeleteHabitDialog = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val showYearOverview = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val overviewYear = kotlinx.coroutines.flow.MutableStateFlow(YearMonth.now(clock).year)
    private val showReminderDialog = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val reminderDraftEnabled = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val reminderDraftHour = kotlinx.coroutines.flow.MutableStateFlow<Int?>(null)
    private val reminderDraftMinute = kotlinx.coroutines.flow.MutableStateFlow<Int?>(null)
    private val reminderDraftMessage = kotlinx.coroutines.flow.MutableStateFlow("")
    private val reminderPermissionRefresh = kotlinx.coroutines.flow.MutableStateFlow(0)
    private val shouldRequestNotificationPermission = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val shouldCreateBackupDocument = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val shouldOpenBackupDocument = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val importBackupPreview = kotlinx.coroutines.flow.MutableStateFlow<ImportBackupPreviewUiState?>(null)
    private val backupResultMessage = kotlinx.coroutines.flow.MutableStateFlow<BackupResultMessage?>(null)
    private var pendingReminderSave: ReminderDraft? = null
    private var pendingBackupImport: DailyBackup? = null

    private val habits = repository.habits.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val storedActiveHabitId = repository.activeHabitId.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    private val resolvedActiveHabitId = combine(habits, storedActiveHabitId) { habitList, activeId ->
        habitList.firstOrNull { it.id == activeId }?.id ?: habitList.firstOrNull()?.id
    }.distinctUntilChanged()

    private val activeMarks = resolvedActiveHabitId
        .flatMapLatest { habitId ->
            if (habitId == null) {
                flowOf(emptyList())
            } else {
                repository.observeMarksForHabit(habitId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val coreState = combine(
        habits,
        resolvedActiveHabitId,
        selectedMonth,
        activeMarks,
        reminderPermissionRefresh,
    ) { habitList, activeId, month, marks, _ ->
        val today = today()
        val marksByDate = marks.associateBy { it.date }
        val activeHabit = habitList.firstOrNull { it.id == activeId }
        CoreState(
            isLoading = false,
            habits = habitList,
            activeHabitId = activeId,
            activeHabit = activeHabit,
            selectedMonth = month,
            month = CalendarBuilder.buildMonth(
                yearMonth = month,
                marksByDate = marksByDate,
                today = today,
            ),
            marksByDate = marksByDate,
            weeklyCompletedCount = if (activeHabit == null) {
                0
            } else {
                HabitCalculations.weeklyCompletedCount(marksByDate, today)
            },
            streakCount = if (activeHabit == null) {
                0
            } else {
                HabitCalculations.streakCount(marksByDate, today)
            },
            habitStats = if (activeHabit == null) {
                HabitStatsUiModel()
            } else {
                HabitStatsRules.calculateStats(marksByDate, today)
            },
            reminderStatus = reminderStatusFor(activeHabit),
        )
    }

    private val reminderDraftState = combine(
        showReminderDialog,
        reminderDraftEnabled,
        reminderDraftHour,
        reminderDraftMinute,
        reminderDraftMessage,
    ) { visible, enabled, hour, minute, message ->
        ReminderDraftState(
            visible = visible,
            enabled = enabled,
            hour = hour,
            minute = minute,
            message = message,
        )
    }

    private val reminderDialogState = combine(
        reminderDraftState,
        reminderPermissionRefresh,
    ) { draft, _ ->
        if (!draft.visible) {
            null
        } else {
            ReminderDialogUiState(
                enabled = draft.enabled,
                hour = draft.hour,
                minute = draft.minute,
                message = draft.message,
                status = ReminderStateRules.status(
                    enabled = draft.enabled,
                    hour = draft.hour,
                    minute = draft.minute,
                    hasNotificationPermission = reminderPermissionChecker.hasNotificationPermission(),
                    canScheduleExactAlarms = reminderPermissionChecker.canScheduleExactAlarms(),
                ),
            )
        }
    }

    private val yearOverviewChromeState = combine(
        showYearOverview,
        overviewYear,
    ) { visible, year ->
        YearOverviewChromeState(
            visible = visible,
            year = year,
        )
    }

    private val chromeWithoutReminderState = combine(
        isEditingTitle,
        titleDraft,
        showCreateHabitDialog,
        showDeleteHabitDialog,
        yearOverviewChromeState,
    ) { editing, draft, createDialog, deleteDialog, yearOverview ->
        ChromeWithoutReminderState(
            isEditingTitle = editing,
            titleDraft = draft,
            showCreateHabitDialog = createDialog,
            showDeleteHabitDialog = deleteDialog,
            showYearOverview = yearOverview.visible,
            overviewYear = yearOverview.year,
        )
    }

    private val chromeState = combine(
        chromeWithoutReminderState,
        reminderDialogState,
        shouldRequestNotificationPermission,
        backupChromeState(),
    ) { chrome, reminderDialog, requestNotificationPermission, backupChrome ->
        ChromeState(
            isEditingTitle = chrome.isEditingTitle,
            titleDraft = chrome.titleDraft,
            showCreateHabitDialog = chrome.showCreateHabitDialog,
            showDeleteHabitDialog = chrome.showDeleteHabitDialog,
            showYearOverview = chrome.showYearOverview,
            overviewYear = chrome.overviewYear,
            reminderDialog = reminderDialog,
            shouldRequestNotificationPermission = requestNotificationPermission,
            shouldCreateBackupDocument = backupChrome.shouldCreateBackupDocument,
            shouldOpenBackupDocument = backupChrome.shouldOpenBackupDocument,
            suggestedBackupFileName = backupChrome.suggestedBackupFileName,
            importBackupPreview = backupChrome.importBackupPreview,
            backupResultMessage = backupChrome.backupResultMessage,
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(coreState, chromeState) { core, chrome ->
        HomeUiState(
            isLoading = core.isLoading,
            habits = core.habits,
            activeHabitId = core.activeHabitId,
            activeHabit = core.activeHabit,
            selectedMonth = core.selectedMonth,
            month = core.month,
            weeklyCompletedCount = core.weeklyCompletedCount,
            streakCount = core.streakCount,
            habitStats = core.habitStats,
            isEditingTitle = chrome.isEditingTitle,
            titleDraft = chrome.titleDraft,
            showCreateHabitDialog = chrome.showCreateHabitDialog,
            showDeleteHabitDialog = chrome.showDeleteHabitDialog,
            showYearOverview = chrome.showYearOverview,
            overviewYear = chrome.overviewYear,
            yearOverview = if (chrome.showYearOverview && core.activeHabit != null) {
                CalendarBuilder.buildYear(
                    year = chrome.overviewYear,
                    marksByDate = core.marksByDate,
                    today = today(),
                )
            } else {
                null
            },
            reminderStatus = core.reminderStatus,
            reminderDialog = chrome.reminderDialog,
            shouldRequestNotificationPermission = chrome.shouldRequestNotificationPermission,
            shouldCreateBackupDocument = chrome.shouldCreateBackupDocument,
            shouldOpenBackupDocument = chrome.shouldOpenBackupDocument,
            suggestedBackupFileName = chrome.suggestedBackupFileName,
            importBackupPreview = chrome.importBackupPreview,
            backupResultMessage = chrome.backupResultMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            selectedMonth = YearMonth.now(clock),
            month = CalendarBuilder.buildMonth(
                yearMonth = YearMonth.now(clock),
                marksByDate = emptyMap(),
                today = today(),
            ),
        ),
    )

    init {
        viewModelScope.launch {
            combine(habits, storedActiveHabitId) { habitList, storedId ->
                val resolvedId = habitList.firstOrNull { it.id == storedId }?.id
                    ?: habitList.firstOrNull()?.id
                ActiveSelectionResolution(
                    hasHabits = habitList.isNotEmpty(),
                    storedId = storedId,
                    resolvedId = resolvedId,
                )
            }.distinctUntilChanged().collect { resolution ->
                if (!resolution.hasHabits) return@collect
                val storedId = resolution.storedId
                val resolvedId = resolution.resolvedId
                if (storedId != resolvedId) {
                    repository.setActiveHabitId(resolvedId)
                }
            }
        }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.CreateHabitClicked -> showCreateHabitDialog.value = true
            HomeEvent.DismissCreateHabit -> showCreateHabitDialog.value = false
            is HomeEvent.CreateHabit -> createHabit(event.title)
            is HomeEvent.SelectHabit -> selectHabit(event.habitId)
            HomeEvent.PreviousMonth -> selectedMonth.value = selectedMonth.value.minusMonths(1)
            HomeEvent.NextMonth -> selectedMonth.value = selectedMonth.value.plusMonths(1)
            is HomeEvent.ToggleDay -> toggleDay(event.date)
            HomeEvent.StartTitleEditing -> startTitleEditing()
            is HomeEvent.TitleDraftChanged -> titleDraft.value = event.title.take(HabitTitleRules.MaxLength)
            HomeEvent.CommitTitleEditing -> commitTitleEditing()
            HomeEvent.CancelTitleEditing -> cancelTitleEditing()
            HomeEvent.DeleteHabitClicked -> showDeleteHabitDialog.value = true
            HomeEvent.DismissDeleteHabit -> showDeleteHabitDialog.value = false
            HomeEvent.ConfirmDeleteHabit -> deleteActiveHabit()
            HomeEvent.ShowYearOverview -> showYearOverview()
            HomeEvent.DismissYearOverview -> showYearOverview.value = false
            HomeEvent.PreviousOverviewYear -> overviewYear.value -= 1
            HomeEvent.NextOverviewYear -> overviewYear.value += 1
            HomeEvent.OpenReminderDialog -> openReminderDialog()
            HomeEvent.DismissReminderDialog -> showReminderDialog.value = false
            is HomeEvent.ReminderEnabledChanged -> reminderDraftEnabled.value = event.enabled
            is HomeEvent.ReminderTimeChanged -> {
                reminderDraftHour.value = event.hour
                reminderDraftMinute.value = event.minute
            }
            is HomeEvent.ReminderMessageChanged -> {
                reminderDraftMessage.value = event.message.take(ReminderMessageRules.MaxLength)
            }
            HomeEvent.SaveReminderClicked -> saveReminderClicked()
            HomeEvent.NotificationPermissionRequestShown -> shouldRequestNotificationPermission.value = false
            is HomeEvent.NotificationPermissionResult -> notificationPermissionResult()
            HomeEvent.RefreshReminderPermissions -> refreshReminderPermissions()
            HomeEvent.ExportBackupClicked -> shouldCreateBackupDocument.value = true
            HomeEvent.CreateBackupDocumentLaunched -> shouldCreateBackupDocument.value = false
            is HomeEvent.ExportBackupFinished -> {
                backupResultMessage.value = if (event.success) {
                    BackupResultMessage.Exported
                } else {
                    BackupResultMessage.ExportFailed
                }
            }
            HomeEvent.ImportBackupClicked -> shouldOpenBackupDocument.value = true
            HomeEvent.OpenBackupDocumentLaunched -> shouldOpenBackupDocument.value = false
            HomeEvent.ImportBackupFileReadFailed -> backupResultMessage.value = BackupResultMessage.ImportFailed
            HomeEvent.DismissImportBackupPreview -> dismissImportBackupPreview()
            HomeEvent.ConfirmImportBackup -> importPendingBackup()
            HomeEvent.BackupResultMessageShown -> backupResultMessage.value = null
        }
    }

    suspend fun exportBackupJson(): String =
        backupRepository.exportBackupJson()

    fun previewImportBackupJson(json: String) {
        when (val result = backupRepository.validateBackupJson(json)) {
            is BackupValidationResult.Valid -> {
                pendingBackupImport = result.backup
                importBackupPreview.value = ImportBackupPreviewUiState(
                    exportedAt = result.preview.exportedAt,
                    schemaVersion = result.preview.schemaVersion,
                    habitCount = result.preview.habitCount,
                    markCount = result.preview.markCount,
                    enabledReminderCount = result.preview.enabledReminderCount,
                )
            }
            is BackupValidationResult.Invalid -> {
                pendingBackupImport = null
                importBackupPreview.value = null
                backupResultMessage.value = when (result.error) {
                    BackupValidationError.UnsupportedSchemaVersion -> BackupResultMessage.UnsupportedVersion
                    else -> BackupResultMessage.InvalidBackup
                }
            }
        }
    }

    private fun createHabit(rawTitle: String) {
        val title = HabitTitleRules.normalize(rawTitle)
        if (title.isBlank()) return

        viewModelScope.launch {
            val habit = repository.createHabit(title)
            repository.setActiveHabitId(habit.id)
            selectedMonth.value = YearMonth.now(clock)
            showCreateHabitDialog.value = false
        }
    }

    private fun selectHabit(habitId: String) {
        viewModelScope.launch {
            cancelTitleEditing()
            repository.setActiveHabitId(habitId)
        }
    }

    private fun toggleDay(date: LocalDate) {
        if (!HabitCalculations.isToggleAllowed(date, today())) return

        val habitId = uiState.value.activeHabitId ?: return
        val currentStatus = uiState.value.month.days.firstOrNull { it.date == date }?.status
        val nextStatus = HabitCalculations.nextStatus(currentStatus)

        viewModelScope.launch {
            repository.setDayMark(
                habitId = habitId,
                date = date,
                status = nextStatus,
            )
        }
    }

    private fun startTitleEditing() {
        val currentTitle = uiState.value.activeHabit?.title.orEmpty()
        if (currentTitle.isBlank()) return
        titleDraft.value = currentTitle.take(HabitTitleRules.MaxLength)
        isEditingTitle.value = true
    }

    private fun commitTitleEditing() {
        val habit = uiState.value.activeHabit ?: return
        val title = HabitTitleRules.normalize(titleDraft.value)
        if (title.isNotBlank() && title != habit.title) {
            viewModelScope.launch {
                repository.updateHabitTitle(
                    habitId = habit.id,
                    title = title,
                )
            }
        } else {
            titleDraft.value = habit.title
        }
        isEditingTitle.value = false
    }

    private fun cancelTitleEditing() {
        titleDraft.value = uiState.value.activeHabit?.title.orEmpty()
        isEditingTitle.value = false
    }

    private fun deleteActiveHabit() {
        val habitId = uiState.value.activeHabitId ?: return
        viewModelScope.launch {
            repository.deleteHabit(habitId)
            repository.setActiveHabitId(null)
            showDeleteHabitDialog.value = false
            isEditingTitle.value = false
        }
    }

    private fun showYearOverview() {
        overviewYear.value = YearMonth.now(clock).year
        showYearOverview.value = true
    }

    private fun openReminderDialog() {
        val habit = uiState.value.activeHabit ?: return
        reminderDraftEnabled.value = habit.reminderEnabled
        reminderDraftHour.value = habit.reminderHour
        reminderDraftMinute.value = habit.reminderMinute
        reminderDraftMessage.value = habit.reminderMessage.orEmpty()
        showReminderDialog.value = true
    }

    private fun saveReminderClicked() {
        val draft = ReminderDraft(
            enabled = reminderDraftEnabled.value,
            hour = reminderDraftHour.value,
            minute = reminderDraftMinute.value,
            message = ReminderMessageRules.normalize(reminderDraftMessage.value),
        )
        if (draft.enabled && (draft.hour == null || draft.minute == null)) return

        if (draft.enabled && !reminderPermissionChecker.hasNotificationPermission()) {
            pendingReminderSave = draft
            shouldRequestNotificationPermission.value = true
            return
        }

        saveReminder(draft)
    }

    private fun notificationPermissionResult() {
        reminderPermissionRefresh.value += 1
        val draft = pendingReminderSave ?: return
        pendingReminderSave = null
        saveReminder(draft)
    }

    private fun saveReminder(draft: ReminderDraft) {
        val habitId = uiState.value.activeHabitId ?: return
        viewModelScope.launch {
            repository.updateHabitReminder(
                habitId = habitId,
                enabled = draft.enabled,
                hour = if (draft.enabled) draft.hour else null,
                minute = if (draft.enabled) draft.minute else null,
                message = draft.message.ifBlank { null },
            )
            showReminderDialog.value = false
            reminderPermissionRefresh.value += 1
        }
    }

    private fun refreshReminderPermissions() {
        reminderPermissionRefresh.value += 1
        viewModelScope.launch {
            repository.rescheduleAllEnabledReminders()
        }
    }

    private fun importPendingBackup() {
        val backup = pendingBackupImport ?: return
        viewModelScope.launch {
            runCatching { backupRepository.importBackupReplace(backup) }
                .onSuccess {
                    pendingBackupImport = null
                    importBackupPreview.value = null
                    backupResultMessage.value = BackupResultMessage.Imported
                    selectedMonth.value = YearMonth.now(clock)
                    reminderPermissionRefresh.value += 1
                }
                .onFailure {
                    backupResultMessage.value = BackupResultMessage.ImportFailed
                }
        }
    }

    private fun dismissImportBackupPreview() {
        pendingBackupImport = null
        importBackupPreview.value = null
    }

    private fun backupChromeState(): kotlinx.coroutines.flow.Flow<BackupChromeState> =
        combine(
            shouldCreateBackupDocument,
            shouldOpenBackupDocument,
            importBackupPreview,
            backupResultMessage,
        ) { createDocument, openDocument, preview, message ->
            BackupChromeState(
                shouldCreateBackupDocument = createDocument,
                shouldOpenBackupDocument = openDocument,
                suggestedBackupFileName = suggestedBackupFileName(),
                importBackupPreview = preview,
                backupResultMessage = message,
            )
        }

    private fun reminderStatusFor(habit: Habit?): ReminderStatus {
        if (habit == null) return ReminderStatus.Off
        return ReminderStateRules.status(
            enabled = habit.reminderEnabled,
            hour = habit.reminderHour,
            minute = habit.reminderMinute,
            hasNotificationPermission = reminderPermissionChecker.hasNotificationPermission(),
            canScheduleExactAlarms = reminderPermissionChecker.canScheduleExactAlarms(),
        )
    }

    private fun today(): LocalDate = LocalDate.now(clock)

    private data class CoreState(
        val isLoading: Boolean,
        val habits: List<Habit>,
        val activeHabitId: String?,
        val activeHabit: Habit?,
        val selectedMonth: YearMonth,
        val month: com.daily.habittracker.domain.model.MonthUiModel,
        val marksByDate: Map<LocalDate, HabitDayMark>,
        val weeklyCompletedCount: Int,
        val streakCount: Int,
        val habitStats: HabitStatsUiModel,
        val reminderStatus: ReminderStatus,
    )

    private data class YearOverviewChromeState(
        val visible: Boolean,
        val year: Int,
    )

    private data class ChromeWithoutReminderState(
        val isEditingTitle: Boolean,
        val titleDraft: String,
        val showCreateHabitDialog: Boolean,
        val showDeleteHabitDialog: Boolean,
        val showYearOverview: Boolean,
        val overviewYear: Int,
    )

    private data class ChromeState(
        val isEditingTitle: Boolean,
        val titleDraft: String,
        val showCreateHabitDialog: Boolean,
        val showDeleteHabitDialog: Boolean,
        val showYearOverview: Boolean,
        val overviewYear: Int,
        val reminderDialog: ReminderDialogUiState?,
        val shouldRequestNotificationPermission: Boolean,
        val shouldCreateBackupDocument: Boolean,
        val shouldOpenBackupDocument: Boolean,
        val suggestedBackupFileName: String,
        val importBackupPreview: ImportBackupPreviewUiState?,
        val backupResultMessage: BackupResultMessage?,
    )

    private data class BackupChromeState(
        val shouldCreateBackupDocument: Boolean,
        val shouldOpenBackupDocument: Boolean,
        val suggestedBackupFileName: String,
        val importBackupPreview: ImportBackupPreviewUiState?,
        val backupResultMessage: BackupResultMessage?,
    )

    private data class ActiveSelectionResolution(
        val hasHabits: Boolean,
        val storedId: String?,
        val resolvedId: String?,
    )

    class Factory(
        private val repository: HabitRepository,
        private val reminderPermissionChecker: ReminderPermissionChecker,
        private val backupRepository: BackupRepository,
        private val clock: Clock = Clock.systemDefaultZone(),
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(repository, reminderPermissionChecker, backupRepository, clock) as T
            }
            error("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    private data class ReminderDraft(
        val enabled: Boolean,
        val hour: Int?,
        val minute: Int?,
        val message: String,
    )

    private data class ReminderDraftState(
        val visible: Boolean,
        val enabled: Boolean,
        val hour: Int?,
        val minute: Int?,
        val message: String,
    )

    private fun suggestedBackupFileName(): String {
        val date = LocalDate.now(clock).format(DateTimeFormatter.ISO_LOCAL_DATE)
        return "daily-backup-$date.json"
    }
}
