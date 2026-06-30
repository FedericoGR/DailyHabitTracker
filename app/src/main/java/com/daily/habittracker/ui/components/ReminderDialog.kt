package com.daily.habittracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.daily.habittracker.R
import com.daily.habittracker.domain.logic.ReminderMessageRules
import com.daily.habittracker.domain.logic.ReminderStatus
import com.daily.habittracker.ui.home.ReminderDialogUiState
import com.daily.habittracker.ui.theme.DailyColors
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDialog(
    state: ReminderDialogUiState,
    onDismiss: () -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onTimeChanged: (Int, Int) -> Unit,
    onMessageChanged: (String) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onSave: () -> Unit,
) {
    var showTimePicker by remember { mutableStateOf(false) }
    val canSave = !state.enabled || (state.hour != null && state.minute != null)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            shape = RoundedCornerShape(28.dp),
            color = DailyColors.Surface,
            border = BorderStroke(1.dp, DailyColors.Border.copy(alpha = 0.55f)),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = DailyColors.Primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.reminder),
                        color = DailyColors.TextPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(id = R.string.daily_reminder),
                        color = DailyColors.TextPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = state.enabled,
                        onCheckedChange = onEnabledChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DailyColors.Background,
                            checkedTrackColor = DailyColors.Primary,
                            uncheckedThumbColor = DailyColors.TextSecondary,
                            uncheckedTrackColor = DailyColors.SurfaceHigh,
                        ),
                    )
                }

                AnimatedVisibility(visible = state.enabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        TimeSelector(
                            hour = state.hour,
                            minute = state.minute,
                            onClick = { showTimePicker = true },
                        )

                        OutlinedTextField(
                            value = state.message,
                            onValueChange = { onMessageChanged(it.take(ReminderMessageRules.MaxLength)) },
                            label = { Text(text = stringResource(id = R.string.notification_message)) },
                            singleLine = false,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DailyColors.TextPrimary,
                                unfocusedTextColor = DailyColors.TextPrimary,
                                focusedLabelColor = DailyColors.Primary,
                                unfocusedLabelColor = DailyColors.TextSecondary,
                                cursorColor = DailyColors.Primary,
                                focusedBorderColor = DailyColors.Primary,
                                unfocusedBorderColor = DailyColors.Border,
                                focusedContainerColor = DailyColors.SurfaceHigh.copy(alpha = 0.45f),
                                unfocusedContainerColor = DailyColors.SurfaceHigh.copy(alpha = 0.35f),
                            ),
                            supportingText = {
                                Text(
                                    text = stringResource(
                                        id = R.string.reminder_message_count,
                                        state.message.length,
                                    ),
                                    color = DailyColors.TextTertiary,
                                )
                            },
                        )
                    }
                }

                ReminderStatusText(
                    status = state.status,
                    onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = stringResource(id = R.string.cancel))
                    }
                    Button(
                        onClick = onSave,
                        enabled = canSave,
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        Text(text = stringResource(id = R.string.save))
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        ReminderTimePickerDialog(
            initialHour = state.hour ?: LocalTime.now().hour,
            initialMinute = state.minute ?: LocalTime.now().minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                onTimeChanged(hour, minute)
                showTimePicker = false
            },
        )
    }
}

@Composable
private fun TimeSelector(
    hour: Int?,
    minute: Int?,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(id = R.string.time),
            color = DailyColors.TextSecondary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(DailyColors.SurfaceHigh.copy(alpha = 0.55f))
                .border(1.dp, DailyColors.Border.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = null,
                tint = DailyColors.Primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = if (hour == null || minute == null) {
                    stringResource(id = R.string.time_required)
                } else {
                    "%02d:%02d".format(hour, minute)
                },
                color = if (hour == null || minute == null) {
                    DailyColors.TextSecondary
                } else {
                    DailyColors.TextPrimary
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
    }
}

@Composable
private fun ReminderStatusText(
    status: ReminderStatus,
    onOpenExactAlarmSettings: () -> Unit,
) {
    val textRes = when (status) {
        ReminderStatus.Off -> R.string.reminder_off
        ReminderStatus.Scheduled -> R.string.reminder_scheduled
        ReminderStatus.NotificationPermissionNeeded -> R.string.notification_permission_needed
        ReminderStatus.ExactAlarmPermissionNeeded -> R.string.exact_alarm_permission_needed
        ReminderStatus.TimeRequired -> R.string.time_required
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(id = textRes),
            color = when (status) {
                ReminderStatus.Scheduled -> DailyColors.Primary
                ReminderStatus.Off -> DailyColors.TextSecondary
                else -> DailyColors.TextPrimary
            },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
        )
        if (status == ReminderStatus.ExactAlarmPermissionNeeded) {
            TextButton(
                onClick = onOpenExactAlarmSettings,
                modifier = Modifier
                    .clip(CircleShape)
                    .border(1.dp, DailyColors.Primary.copy(alpha = 0.45f), CircleShape),
            ) {
                Text(text = stringResource(id = R.string.open_settings))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DailyColors.Surface,
        titleContentColor = DailyColors.TextPrimary,
        textContentColor = DailyColors.TextPrimary,
        title = { Text(text = stringResource(id = R.string.time)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TimePicker(state = timePickerState)
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(timePickerState.hour, timePickerState.minute)
                },
            ) {
                Text(text = stringResource(id = R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.cancel))
            }
        },
    )
}
