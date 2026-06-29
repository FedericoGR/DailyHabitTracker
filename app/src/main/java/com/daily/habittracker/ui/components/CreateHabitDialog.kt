package com.daily.habittracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.daily.habittracker.R
import com.daily.habittracker.domain.logic.HabitTitleRules
import com.daily.habittracker.ui.theme.DailyColors

@Composable
fun CreateHabitDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    val normalizedTitle = HabitTitleRules.normalize(title)
    val canCreate = normalizedTitle.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = DailyColors.Surface,
        tonalElevation = 0.dp,
        titleContentColor = DailyColors.TextPrimary,
        textContentColor = DailyColors.TextSecondary,
        title = {
            Text(
                text = stringResource(id = R.string.create_habit_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { value -> title = value.take(HabitTitleRules.MaxLength) },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(text = stringResource(id = R.string.habit_title_label))
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = DailyColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DailyColors.Primary,
                        unfocusedBorderColor = DailyColors.Border,
                        focusedLabelColor = DailyColors.Primary,
                        unfocusedLabelColor = DailyColors.TextSecondary,
                        cursorColor = DailyColors.Primary,
                        focusedTextColor = DailyColors.TextPrimary,
                        unfocusedTextColor = DailyColors.TextPrimary,
                        focusedContainerColor = DailyColors.Surface,
                        unfocusedContainerColor = DailyColors.Surface,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (canCreate) onCreate(normalizedTitle)
                        },
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = R.string.character_count, title.length),
                    color = DailyColors.TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(normalizedTitle) },
                enabled = canCreate,
                shape = CircleShape,
                border = if (canCreate) null else BorderStroke(1.dp, DailyColors.Border),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DailyColors.Primary,
                    contentColor = DailyColors.Background,
                    disabledContainerColor = DailyColors.SurfaceMuted,
                    disabledContentColor = DailyColors.TextSecondary,
                ),
            ) {
                Text(
                    text = stringResource(id = R.string.create),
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
