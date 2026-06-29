package com.daily.habittracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daily.habittracker.R
import com.daily.habittracker.domain.model.CalendarDayUiModel
import com.daily.habittracker.domain.model.HabitDayStatus
import com.daily.habittracker.domain.model.MonthUiModel
import com.daily.habittracker.ui.theme.DailyColors
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MonthCalendar(
    month: MonthUiModel,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenYearOverview: () -> Unit,
    onDayClick: (CalendarDayUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
    val weekdayLabels = stringArrayResource(id = R.array.weekday_labels)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(DailyColors.Surface)
            .border(
                BorderStroke(1.dp, DailyColors.Border.copy(alpha = 0.35f)),
                RoundedCornerShape(28.dp),
            )
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = month.yearMonth.format(monthFormatter),
                color = DailyColors.TextPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenYearOverview)
                    .padding(vertical = 4.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = onOpenYearOverview,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = stringResource(id = R.string.open_year_overview),
                    tint = DailyColors.TextTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(id = R.string.previous_month),
                    tint = DailyColors.TextTertiary,
                )
            }
            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(id = R.string.next_month),
                    tint = DailyColors.TextTertiary,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            weekdayLabels.forEach { label ->
                Text(
                    text = label,
                    color = DailyColors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        month.days.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                week.forEach { day ->
                    DayCell(
                        day = day,
                        onClick = { onDayClick(day) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun DayCell(
    day: CalendarDayUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = day.isInSelectedMonth && !day.isFuture
    val statusLabel = when (day.status) {
        HabitDayStatus.Completed -> stringResource(id = R.string.status_completed)
        HabitDayStatus.Missed -> stringResource(id = R.string.status_missed)
        null -> stringResource(id = R.string.status_unmarked)
    }
    val description = stringResource(
        id = R.string.calendar_day_content_description,
        day.date.toString(),
        statusLabel,
    )

    val background = when {
        day.status == HabitDayStatus.Completed -> DailyColors.Primary
        day.status == HabitDayStatus.Missed -> DailyColors.Missed
        else -> Color.Transparent
    }
    val borderColor = when {
        day.status == HabitDayStatus.Missed -> DailyColors.MissedBorder.copy(alpha = 0.85f)
        day.isToday && day.isInSelectedMonth -> DailyColors.Primary.copy(alpha = 0.95f)
        day.isFuture && day.isInSelectedMonth -> DailyColors.Border.copy(alpha = 0.16f)
        day.status == null && day.isInSelectedMonth -> DailyColors.Border.copy(alpha = 0.48f)
        else -> Color.Transparent
    }
    val textColor = when {
        day.status == HabitDayStatus.Completed -> DailyColors.Background
        day.status == HabitDayStatus.Missed -> DailyColors.MissedText
        day.isFuture -> DailyColors.TextTertiary.copy(alpha = 0.62f)
        else -> DailyColors.TextPrimary
    }
    val contentAlpha = when {
        !day.isInSelectedMonth -> 0.18f
        day.isFuture -> 0.42f
        else -> 1f
    }

    Box(
        modifier = modifier
            .height(34.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .size(34.dp)
                .alpha(contentAlpha)
                .clip(CircleShape)
                .background(background)
                .border(1.dp, borderColor, CircleShape)
                .clickable(
                    enabled = enabled,
                    onClickLabel = description,
                    onClick = onClick,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = day.dayOfMonth.toString(),
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            if (day.status != null) {
                Icon(
                    imageVector = if (day.status == HabitDayStatus.Completed) {
                        Icons.Rounded.Check
                    } else {
                        Icons.Rounded.Close
                    },
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}
