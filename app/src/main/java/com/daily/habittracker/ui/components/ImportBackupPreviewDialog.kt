package com.daily.habittracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.daily.habittracker.R
import com.daily.habittracker.ui.home.ImportBackupPreviewUiState
import com.daily.habittracker.ui.theme.DailyColors

@Composable
fun ImportBackupPreviewDialog(
    preview: ImportBackupPreviewUiState,
    onDismiss: () -> Unit,
    onImport: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(28.dp))
                .background(DailyColors.Surface)
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(id = R.string.backup_preview),
                color = DailyColors.TextPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.backup_replace_warning),
                color = DailyColors.TextSecondary,
            )
            Spacer(modifier = Modifier.height(16.dp))
            PreviewRow(
                label = stringResource(id = R.string.backup_exported_at),
                value = preview.exportedAt ?: "-",
            )
            PreviewRow(
                label = stringResource(id = R.string.backup_schema_version),
                value = preview.schemaVersion.toString(),
            )
            PreviewRow(
                label = stringResource(id = R.string.backup_habits),
                value = preview.habitCount.toString(),
            )
            PreviewRow(
                label = stringResource(id = R.string.backup_marks),
                value = preview.markCount.toString(),
            )
            PreviewRow(
                label = stringResource(id = R.string.backup_reminders),
                value = preview.enabledReminderCount.toString(),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(id = R.string.cancel),
                        color = DailyColors.TextSecondary,
                    )
                }
                Button(
                    onClick = onImport,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DailyColors.Primary,
                        contentColor = androidx.compose.ui.graphics.Color(0xFF06130D),
                    ),
                ) {
                    Text(text = stringResource(id = R.string.import_backup_action))
                }
            }
        }
    }
}

@Composable
private fun PreviewRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = DailyColors.TextSecondary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = DailyColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.35f),
        )
    }
}
