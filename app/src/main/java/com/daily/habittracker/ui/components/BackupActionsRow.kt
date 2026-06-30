package com.daily.habittracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.daily.habittracker.R
import com.daily.habittracker.ui.theme.DailyColors

@Composable
fun BackupActionsRow(
    onExport: () -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BackupActionButton(
            text = stringResource(id = R.string.export_backup),
            icon = Icons.Rounded.FileDownload,
            onClick = onExport,
            modifier = Modifier.weight(1f),
        )
        BackupActionButton(
            text = stringResource(id = R.string.import_backup),
            icon = Icons.Rounded.FileUpload,
            onClick = onImport,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BackupActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, DailyColors.Border.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = DailyColors.SurfaceHigh.copy(alpha = 0.7f),
            contentColor = DailyColors.TextSecondary,
        ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
