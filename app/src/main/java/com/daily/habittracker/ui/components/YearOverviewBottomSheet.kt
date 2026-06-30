package com.daily.habittracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daily.habittracker.R
import com.daily.habittracker.domain.model.CalendarDayUiModel
import com.daily.habittracker.domain.model.HabitDayStatus
import com.daily.habittracker.domain.model.HabitStatsUiModel
import com.daily.habittracker.domain.model.MonthUiModel
import com.daily.habittracker.domain.model.YearOverviewUiModel
import com.daily.habittracker.ui.theme.DailyColors
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearOverviewBottomSheet(
    yearOverview: YearOverviewUiModel,
    stats: HabitStatsUiModel,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DailyColors.Surface,
        contentColor = DailyColors.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(DailyColors.SurfaceMuted),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onPreviousYear,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = stringResource(id = R.string.previous_year),
                                tint = DailyColors.TextSecondary,
                            )
                        }
                        Text(
                            text = stringResource(id = R.string.year_overview_title, yearOverview.year),
                            color = DailyColors.TextPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        IconButton(
                            onClick = onNextYear,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(id = R.string.next_year),
                                tint = DailyColors.TextSecondary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.year_overview_subtitle),
                        color = DailyColors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(DailyColors.SurfaceHigh),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(id = R.string.close),
                        tint = DailyColors.TextSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            YearStats(stats = stats)

            Spacer(modifier = Modifier.height(18.dp))

            yearOverview.months.chunked(3).forEach { rowMonths ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowMonths.forEach { month ->
                        MiniMonthOverview(
                            month = month,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
private fun YearStats(
    stats: HabitStatsUiModel,
) {
    val statItems = listOf(
        StatItem(
            label = stringResource(id = R.string.stat_current_streak),
            value = stringResource(id = R.string.stat_days_value, stats.currentStreak),
        ),
        StatItem(
            label = stringResource(id = R.string.stat_best_streak),
            value = stringResource(id = R.string.stat_days_value, stats.bestStreak),
        ),
        StatItem(
            label = stringResource(id = R.string.stat_this_month),
            value = stringResource(id = R.string.stat_count_value, stats.completedThisMonth),
        ),
        StatItem(
            label = stringResource(id = R.string.stat_completion),
            value = stringResource(id = R.string.stat_percent_value, stats.completionRateThisMonth),
        ),
        StatItem(
            label = stringResource(id = R.string.stat_total_completed),
            value = stringResource(id = R.string.stat_count_value, stats.totalCompleted),
        ),
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        statItems.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { item ->
                    StatCard(
                        item = item,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    item: StatItem,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DailyColors.Background.copy(alpha = 0.58f))
            .border(
                width = 1.dp,
                color = DailyColors.Border.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Text(
            text = item.label,
            color = DailyColors.TextTertiary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.value,
            color = DailyColors.TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}

private data class StatItem(
    val label: String,
    val value: String,
)

@Composable
private fun MiniMonthOverview(
    month: MonthUiModel,
    modifier: Modifier = Modifier,
) {
    val locale = Locale.getDefault()
    val monthFormatter = DateTimeFormatter.ofPattern("MMM", locale)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(DailyColors.Background.copy(alpha = 0.68f))
            .border(
                width = 1.dp,
                color = DailyColors.Border.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp),
            )
            .padding(8.dp),
    ) {
        Text(
            text = month.yearMonth.format(monthFormatter).uppercase(locale),
            color = DailyColors.TextSecondary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Start,
        )
        Spacer(modifier = Modifier.height(8.dp))
        month.days.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                week.forEach { day ->
                    MiniDay(day = day, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
private fun MiniDay(
    day: CalendarDayUiModel,
    modifier: Modifier = Modifier,
) {
    val color = when (day.status) {
        HabitDayStatus.Completed -> DailyColors.Primary
        HabitDayStatus.Missed -> DailyColors.MissedBorder
        null -> DailyColors.SurfaceMuted
    }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (day.isInSelectedMonth) color else Color.Transparent),
        )
    }
}
