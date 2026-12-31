package com.example.flowerworld.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.BackupFolder
import com.example.flowerworld.domain.model.BackupSettings
import com.example.flowerworld.ui.components.AppButton
import com.example.flowerworld.ui.components.AppCard
import com.example.flowerworld.ui.components.AppInfoRow
import com.example.flowerworld.ui.components.AppNote
import com.example.flowerworld.ui.components.AppOutlinedButton
import com.example.flowerworld.ui.components.AppRowDivider
import com.example.flowerworld.ui.components.AppSection
import com.example.flowerworld.ui.components.AppSwitchRow
import com.example.flowerworld.ui.formatDateTime
import com.example.flowerworld.ui.formatTime
import com.example.flowerworld.ui.theme.FlowerWorldTheme
import java.time.LocalTime

/** Zip files as different file managers and storage providers name them. */
private val BackupMimeTypes = arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")

/**
 * Backup settings: the automatic backup, a backup right now and restoring one. The folder is asked for when it is
 * needed for the first time, and [onFolderPick] then also gets what the user wanted to do.
 */
@Composable
fun BackupSection(
    backup: BackupSettings,
    reminderTime: LocalTime,
    isBusy: Boolean,
    restoreResult: RestoreResult?,
    onFolderPick: (uri: String, next: AfterFolderPick) -> Unit,
    onAutomaticChange: (Boolean) -> Unit,
    onBackUpClick: () -> Unit,
    onRestoreConfirm: (uri: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var afterFolderPick by rememberSaveable { mutableStateOf(AfterFolderPick.Nothing) }
    var restoreUri by rememberSaveable { mutableStateOf<String?>(null) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) onFolderPick(uri.toString(), afterFolderPick)
    }
    val backupPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        restoreUri = uri?.toString()
    }
    val pickFolder = { next: AfterFolderPick ->
        afterFolderPick = next
        folderPicker.launch(null)
    }

    AppSection(title = stringResource(R.string.backup_section), modifier = modifier) {
        AppNote(text = stringResource(R.string.backup_description))
        AppCard(contentPadding = PaddingValues(), spacing = 0.dp) {
            AppSwitchRow(
                text = stringResource(R.string.backup_auto),
                hint = stringResource(R.string.backup_auto_hint, formatTime(reminderTime)),
                checked = backup.isAutomatic,
                onCheckedChange = { enabled ->
                    if (enabled && backup.folder == null) {
                        pickFolder(AfterFolderPick.TurnOnAutomatic)
                    } else {
                        onAutomaticChange(enabled)
                    }
                },
                enabled = !isBusy
            )
            AppRowDivider()
            backup.folder?.let { folder ->
                AppInfoRow(
                    label = stringResource(R.string.backup_folder),
                    value = folder.name,
                    onEditClick = { if (!isBusy) pickFolder(AfterFolderPick.Nothing) }
                )
                AppRowDivider()
            }
            AppInfoRow(
                label = stringResource(R.string.backup_last),
                value = backup.lastBackupAt?.let { formatDateTime(it) } ?: stringResource(R.string.backup_never)
            )
        }
        if (backup.lastFailed) ResultText(text = stringResource(R.string.backup_failed), isError = true)
        // above the buttons: below them it would be hidden by the footer
        restoreResult?.let {
            ResultText(text = stringResource(it.textRes), isError = it != RestoreResult.Restored)
        }
        AppButton(
            text = stringResource(R.string.backup_now),
            onClick = { if (backup.folder == null) pickFolder(AfterFolderPick.BackUp) else onBackUpClick() },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth()
        )
        AppOutlinedButton(
            text = stringResource(R.string.backup_restore),
            onClick = { backupPicker.launch(BackupMimeTypes) },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth()
        )
    }

    restoreUri?.let { uri ->
        RestoreDialog(
            onConfirm = {
                restoreUri = null
                onRestoreConfirm(uri)
            },
            onDismiss = { restoreUri = null }
        )
    }
}

private val RestoreResult.textRes: Int
    get() = when (this) {
        RestoreResult.Restored -> R.string.backup_restored
        RestoreResult.Failed -> R.string.backup_restore_failed
        RestoreResult.NewerVersion -> R.string.backup_restore_newer
    }

@Composable
private fun ResultText(text: String, isError: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun RestoreDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_restore_confirm_title)) },
        text = { Text(stringResource(R.string.backup_restore_confirm_text)) },
        confirmButton = {
            AppButton(text = stringResource(R.string.backup_restore_confirm), onClick = onConfirm)
        },
        dismissButton = { AppOutlinedButton(text = stringResource(R.string.cancel), onClick = onDismiss) }
    )
}

@Preview(showBackground = true)
@Composable
private fun BackupSectionPreview() {
    FlowerWorldTheme {
        BackupSection(
            backup = BackupSettings(
                folder = BackupFolder(uri = "", name = "Documents"),
                isAutomatic = true,
                lastBackupAt = 1_795_000_000_000L,
                lastFailed = true
            ),
            reminderTime = LocalTime.of(9, 0),
            isBusy = false,
            restoreResult = RestoreResult.Restored,
            onFolderPick = { _, _ -> },
            onAutomaticChange = {},
            onBackUpClick = {},
            onRestoreConfirm = {}
        )
    }
}
