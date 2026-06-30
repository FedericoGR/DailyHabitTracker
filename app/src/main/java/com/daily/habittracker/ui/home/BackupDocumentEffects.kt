package com.daily.habittracker.ui.home

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupDocumentEffects(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    exportBackupJson: suspend () -> String,
    previewImportBackupJson: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val createBackupDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val success = runCatching {
                val json = exportBackupJson()
                writeTextToUri(context.contentResolver, uri, json)
            }.isSuccess
            onEvent(HomeEvent.ExportBackupFinished(success))
        }
    }
    val openBackupDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching { readTextFromUri(context.contentResolver, uri) }
                .onSuccess(previewImportBackupJson)
                .onFailure { onEvent(HomeEvent.ImportBackupFileReadFailed) }
        }
    }

    LaunchedEffect(uiState.shouldCreateBackupDocument, uiState.suggestedBackupFileName) {
        if (uiState.shouldCreateBackupDocument) {
            onEvent(HomeEvent.CreateBackupDocumentLaunched)
            createBackupDocumentLauncher.launch(uiState.suggestedBackupFileName)
        }
    }

    LaunchedEffect(uiState.shouldOpenBackupDocument) {
        if (uiState.shouldOpenBackupDocument) {
            onEvent(HomeEvent.OpenBackupDocumentLaunched)
            openBackupDocumentLauncher.launch(arrayOf("application/json", "text/json", "*/*"))
        }
    }
}

private suspend fun writeTextToUri(
    contentResolver: ContentResolver,
    uri: Uri,
    text: String,
) {
    withContext(Dispatchers.IO) {
        contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
            writer.write(text)
        } ?: error("Unable to open output stream")
    }
}

private suspend fun readTextFromUri(
    contentResolver: ContentResolver,
    uri: Uri,
): String =
    withContext(Dispatchers.IO) {
        contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
            reader.readText()
        } ?: error("Unable to open input stream")
    }
