package com.daily.habittracker.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.habittracker.R
import com.daily.habittracker.domain.logic.ReminderStatus
import com.daily.habittracker.ui.theme.DailyColors

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TodayGoalCard(
    title: String,
    isEditing: Boolean,
    titleDraft: String,
    onStartEditing: () -> Unit,
    onTitleDraftChanged: (String) -> Unit,
    onCommitTitle: () -> Unit,
    onCancelTitle: () -> Unit,
    reminderStatus: ReminderStatus,
    onReminder: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(28.dp)
    val border = if (isEditing) {
        BorderStroke(width = 1.dp, color = DailyColors.Primary.copy(alpha = 0.78f))
    } else {
        BorderStroke(width = 1.dp, color = DailyColors.Border.copy(alpha = 0.45f))
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(DailyColors.Surface)
            .border(border, shape)
            .padding(horizontal = 20.dp, vertical = 22.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GoalGlyph()
            Text(
                text = stringResource(id = R.string.today_goal_label),
                color = DailyColors.TextTertiary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
                modifier = Modifier.padding(start = 12.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = onReminder,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = stringResource(id = R.string.configure_reminder),
                    tint = reminderIconColor(reminderStatus),
                    modifier = Modifier.size(17.dp),
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(id = R.string.delete_current_habit),
                    tint = DailyColors.TextTertiary,
                    modifier = Modifier.size(17.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        AnimatedContent(
            targetState = isEditing,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "TitleEditor",
        ) { editing ->
            if (editing) {
                InlineTitleEditor(
                    value = titleDraft,
                    onValueChange = onTitleDraftChanged,
                    onCommit = onCommitTitle,
                    onCancel = onCancelTitle,
                )
            } else {
                Text(
                    text = title,
                    color = DailyColors.TextPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onStartEditing),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.goal_supporting_text),
                    color = DailyColors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = reminderStatusText(reminderStatus)),
                    color = reminderIconColor(reminderStatus),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (isEditing) {
                Text(
                    text = stringResource(id = R.string.character_count, titleDraft.length),
                    color = DailyColors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

private fun reminderStatusText(status: ReminderStatus): Int =
    when (status) {
        ReminderStatus.Off -> R.string.reminder_off
        ReminderStatus.Scheduled -> R.string.reminder_scheduled
        ReminderStatus.NotificationPermissionNeeded -> R.string.notification_permission_needed
        ReminderStatus.ExactAlarmPermissionNeeded -> R.string.exact_alarm_permission_needed
        ReminderStatus.TimeRequired -> R.string.time_required
    }

private fun reminderIconColor(status: ReminderStatus) =
    when (status) {
        ReminderStatus.Scheduled -> DailyColors.Primary
        ReminderStatus.Off -> DailyColors.TextTertiary
        else -> DailyColors.TextSecondary
    }

@Composable
private fun InlineTitleEditor(
    value: String,
    onValueChange: (String) -> Unit,
    onCommit: () -> Unit,
    onCancel: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var hadFocus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            color = DailyColors.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        cursorBrush = SolidColor(DailyColors.Primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onCommit() }),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                if (hadFocus && !focusState.isFocused) {
                    onCommit()
                }
                hadFocus = focusState.isFocused
            }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyUp) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Enter -> {
                        onCommit()
                        true
                    }
                    Key.Escape -> {
                        onCancel()
                        true
                    }
                    else -> false
                }
            },
    )
}

@Composable
private fun GoalGlyph() {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(DailyColors.Primary.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = DailyColors.Primary,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(DailyColors.Primary),
            )
        }
    }
}

@Composable
fun EmptyGoalCard(
    onCreateHabit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(DailyColors.Surface)
            .border(
                width = 1.dp,
                color = DailyColors.Border.copy(alpha = 0.45f),
                shape = RoundedCornerShape(28.dp),
            )
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(id = R.string.today_goal_label),
            color = DailyColors.TextTertiary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(id = R.string.empty_goal_title),
            color = DailyColors.TextTertiary,
            style = MaterialTheme.typography.titleLarge,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(id = R.string.empty_goal_supporting_text),
            color = DailyColors.TextTertiary,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(18.dp))
        androidx.compose.material3.Button(
            onClick = onCreateHabit,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = CircleShape,
        ) {
            Text(
                text = stringResource(id = R.string.create_habit),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
