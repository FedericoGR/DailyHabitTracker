package com.daily.habittracker.ui.home

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.daily.habittracker.R
import com.daily.habittracker.domain.logic.GreetingKey
import com.daily.habittracker.domain.logic.HeaderCopyRules
import com.daily.habittracker.ui.components.CreateHabitDialog
import com.daily.habittracker.ui.components.DeleteHabitDialog
import com.daily.habittracker.ui.components.EmptyGoalCard
import com.daily.habittracker.ui.components.HabitChipRow
import com.daily.habittracker.ui.components.MonthCalendar
import com.daily.habittracker.ui.components.ReminderDialog
import com.daily.habittracker.ui.components.TodayGoalCard
import com.daily.habittracker.ui.components.WeeklyProgressCard
import com.daily.habittracker.ui.components.YearOverviewBottomSheet
import com.daily.habittracker.ui.theme.DailyColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.isEditingTitle) {
        viewModel.onEvent(HomeEvent.CancelTitleEditing)
    }

    HomeContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onEvent(HomeEvent.NotificationPermissionResult(granted))
    }

    LaunchedEffect(uiState.shouldRequestNotificationPermission) {
        if (uiState.shouldRequestNotificationPermission) {
            onEvent(HomeEvent.NotificationPermissionRequestShown)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onEvent(HomeEvent.NotificationPermissionResult(true))
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onEvent(HomeEvent.RefreshReminderPermissions)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DailyColors.Background),
    ) {
        if (uiState.habits.isEmpty()) {
            EmptyState(
                onCreateHabit = { onEvent(HomeEvent.CreateHabitClicked) },
            )
        } else {
            HabitHome(
                uiState = uiState,
                onEvent = onEvent,
            )
        }

        if (uiState.showCreateHabitDialog) {
            CreateHabitDialog(
                onDismiss = { onEvent(HomeEvent.DismissCreateHabit) },
                onCreate = { title -> onEvent(HomeEvent.CreateHabit(title)) },
            )
        }

        if (uiState.showDeleteHabitDialog) {
            DeleteHabitDialog(
                onDismiss = { onEvent(HomeEvent.DismissDeleteHabit) },
                onDelete = { onEvent(HomeEvent.ConfirmDeleteHabit) },
            )
        }

        val reminderDialog = uiState.reminderDialog
        if (reminderDialog != null) {
            ReminderDialog(
                state = reminderDialog,
                onDismiss = { onEvent(HomeEvent.DismissReminderDialog) },
                onEnabledChanged = { enabled -> onEvent(HomeEvent.ReminderEnabledChanged(enabled)) },
                onTimeChanged = { hour, minute -> onEvent(HomeEvent.ReminderTimeChanged(hour, minute)) },
                onMessageChanged = { message -> onEvent(HomeEvent.ReminderMessageChanged(message)) },
                onOpenExactAlarmSettings = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:${context.packageName}"),
                        )
                        runCatching { context.startActivity(intent) }
                    }
                },
                onSave = { onEvent(HomeEvent.SaveReminderClicked) },
            )
        }

        val yearOverview = uiState.yearOverview
        if (uiState.showYearOverview && yearOverview != null) {
            YearOverviewBottomSheet(
                yearOverview = yearOverview,
                stats = uiState.habitStats,
                onPreviousYear = { onEvent(HomeEvent.PreviousOverviewYear) },
                onNextYear = { onEvent(HomeEvent.NextOverviewYear) },
                onDismiss = { onEvent(HomeEvent.DismissYearOverview) },
            )
        }
    }
}

@Composable
private fun HabitHome(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Header(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
        item {
            HabitChipRow(
                habits = uiState.habits,
                activeHabitId = uiState.activeHabitId,
                onHabitSelected = { habitId -> onEvent(HomeEvent.SelectHabit(habitId)) },
                onCreateHabit = { onEvent(HomeEvent.CreateHabitClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
        item {
            TodayGoalCard(
                title = uiState.activeHabit?.title.orEmpty(),
                isEditing = uiState.isEditingTitle,
                titleDraft = uiState.titleDraft,
                onStartEditing = { onEvent(HomeEvent.StartTitleEditing) },
                onTitleDraftChanged = { title -> onEvent(HomeEvent.TitleDraftChanged(title)) },
                onCommitTitle = { onEvent(HomeEvent.CommitTitleEditing) },
                onCancelTitle = { onEvent(HomeEvent.CancelTitleEditing) },
                reminderStatus = uiState.reminderStatus,
                onReminder = { onEvent(HomeEvent.OpenReminderDialog) },
                onDelete = { onEvent(HomeEvent.DeleteHabitClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
        item {
            WeeklyProgressCard(
                completedCount = uiState.weeklyCompletedCount,
                streakCount = uiState.streakCount,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
        item {
            MonthCalendar(
                month = uiState.month,
                onPreviousMonth = { onEvent(HomeEvent.PreviousMonth) },
                onNextMonth = { onEvent(HomeEvent.NextMonth) },
                onOpenYearOverview = { onEvent(HomeEvent.ShowYearOverview) },
                onDayClick = { day -> onEvent(HomeEvent.ToggleDay(day.date)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
    }
}

@Composable
private fun EmptyState(
    onCreateHabit: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Header(
                headlineMode = HeaderMode.Empty,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
        item {
            EmptyGoalCard(
                onCreateHabit = onCreateHabit,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
        item {
            PlaceholderCalendarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
            )
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    headlineMode: HeaderMode = HeaderMode.Home,
) {
    val today = LocalDate.now()
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
    val greetingResId = when (HeaderCopyRules.getGreetingForHour(LocalTime.now().hour)) {
        GreetingKey.Morning -> R.string.greeting_morning
        GreetingKey.Afternoon -> R.string.greeting_afternoon
        GreetingKey.Evening -> R.string.greeting_evening
        GreetingKey.Night -> R.string.greeting_night
    }
    val dailyPhrases = stringArrayResource(id = R.array.daily_phrases)
    val dailyPhraseIndex = HeaderCopyRules.getDailyPhraseIndex(
        date = today,
        phraseCount = dailyPhrases.size,
    )
    val dailyPhrase = dailyPhrases.getOrElse(dailyPhraseIndex) { "" }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.today_label),
                color = DailyColors.Primary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.sp,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = today.format(dateFormatter),
                color = DailyColors.TextSecondary,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        when (headlineMode) {
            HeaderMode.Home -> {
                Text(
                    text = stringResource(id = greetingResId),
                    color = DailyColors.TextPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 28.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = dailyPhrase,
                    color = DailyColors.TextTertiary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 28.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HeaderMode.Empty -> {
                Text(
                    text = stringResource(id = R.string.empty_headline),
                    color = DailyColors.TextPrimary,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 32.sp,
                )
            }
        }
    }
}

@Composable
private fun PlaceholderCalendarCard(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(DailyColors.Surface.copy(alpha = 0.58f))
            .border(
                width = 1.dp,
                color = DailyColors.Border.copy(alpha = 0.38f),
                shape = RoundedCornerShape(28.dp),
            )
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .height(12.dp)
                .fillMaxWidth(0.28f)
                .clip(CircleShape)
                .background(DailyColors.SurfaceMuted),
        )
        Spacer(modifier = Modifier.height(18.dp))
        repeat(5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(7) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(DailyColors.SurfaceHigh.copy(alpha = 0.72f)),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

private enum class HeaderMode {
    Home,
    Empty,
}
