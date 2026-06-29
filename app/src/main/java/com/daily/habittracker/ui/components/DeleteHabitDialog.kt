package com.daily.habittracker.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daily.habittracker.R
import com.daily.habittracker.ui.theme.DailyColors

@Composable
fun DeleteHabitDialog(
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = DailyColors.Surface,
        tonalElevation = 0.dp,
        titleContentColor = DailyColors.TextPrimary,
        textContentColor = DailyColors.TextSecondary,
        title = {
            Text(
                text = stringResource(id = R.string.delete_habit),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.delete_habit_body),
                style = MaterialTheme.typography.bodyLarge,
                color = DailyColors.TextSecondary,
            )
        },
        confirmButton = {
            TextButton(onClick = onDelete) {
                Text(
                    text = stringResource(id = R.string.delete),
                    color = DailyColors.Primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(id = R.string.cancel),
                    color = DailyColors.Primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}
