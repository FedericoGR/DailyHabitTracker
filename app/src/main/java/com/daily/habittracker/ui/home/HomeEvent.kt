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
}
