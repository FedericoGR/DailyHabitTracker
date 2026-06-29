package com.daily.habittracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daily.habittracker.R
import com.daily.habittracker.ui.theme.DailyColors

@Composable
fun WeeklyProgressCard(
    completedCount: Int,
    streakCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(DailyColors.SurfaceHigh)
            .padding(start = 18.dp, top = 13.dp, end = 14.dp, bottom = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(id = R.string.weekly_progress, completedCount),
                color = DailyColors.TextPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(DailyColors.SurfaceMuted),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((completedCount.coerceIn(0, 7) / 7f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(DailyColors.Primary),
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        StreakPill(streakCount = streakCount)
    }
}
