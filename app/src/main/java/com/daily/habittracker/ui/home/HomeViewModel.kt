package com.daily.habittracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.daily.habittracker.data.repository.HabitRepository
import com.daily.habittracker.domain.logic.CalendarBuilder
import com.daily.habittracker.domain.logic.HabitCalculations
import com.daily.habittracker.domain.logic.HabitTitleRules
import com.daily.habittracker.domain.model.Habit
import com.daily.habittracker.domain.model.HabitDayMark
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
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
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {
    private val selectedMonth = kotlinx.coroutines.flow.MutableStateFlow(YearMonth.now(clock))
    private val isEditingTitle = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val titleDraft = kotlinx.coroutines.flow.MutableStateFlow("")
    private val showCreateHabitDialog = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val showDeleteHabitDialog = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val showYearOverview = kotlinx.coroutines.flow.MutableStateFlow(false)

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
    ) { habitList, activeId, month, marks ->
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
        )
    }

    private val chromeState = combine(
        isEditingTitle,
        titleDraft,
        showCreateHabitDialog,
        showDeleteHabitDialog,
        showYearOverview,
    ) { editing, draft, createDialog, deleteDialog, yearOverview ->
        ChromeState(
            isEditingTitle = editing,
            titleDraft = draft,
            showCreateHabitDialog = createDialog,
            showDeleteHabitDialog = deleteDialog,
            showYearOverview = yearOverview,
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
            isEditingTitle = chrome.isEditingTitle,
            titleDraft = chrome.titleDraft,
            showCreateHabitDialog = chrome.showCreateHabitDialog,
            showDeleteHabitDialog = chrome.showDeleteHabitDialog,
            showYearOverview = chrome.showYearOverview,
            yearOverview = if (chrome.showYearOverview && core.activeHabit != null) {
                CalendarBuilder.buildYear(
                    year = core.selectedMonth.year,
                    marksByDate = core.marksByDate,
                    today = today(),
                )
            } else {
                null
            },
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
            HomeEvent.ShowYearOverview -> showYearOverview.value = true
            HomeEvent.DismissYearOverview -> showYearOverview.value = false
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
    )

    private data class ChromeState(
        val isEditingTitle: Boolean,
        val titleDraft: String,
        val showCreateHabitDialog: Boolean,
        val showDeleteHabitDialog: Boolean,
        val showYearOverview: Boolean,
    )

    private data class ActiveSelectionResolution(
        val hasHabits: Boolean,
        val storedId: String?,
        val resolvedId: String?,
    )

    class Factory(
        private val repository: HabitRepository,
        private val clock: Clock = Clock.systemDefaultZone(),
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(repository, clock) as T
            }
            error("Unknown ViewModel class: ${modelClass.name}")
        }
    }

}
