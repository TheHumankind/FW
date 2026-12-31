package com.example.flowerworld.domain.model

/**
 * The folder the user chose for backups.
 *
 * @property uri address of the folder, as the system folder picker returned it.
 * @property name what the user knows the folder by.
 */
data class BackupFolder(val uri: String, val name: String)

/**
 * How the user's data is backed up and how the last backup went.
 *
 * @property folder null until the user chooses one; nothing can be backed up before that.
 * @property isAutomatic whether a backup is made once a day, together with the daily reminder.
 * @property lastBackupAt epoch millis of the last successful backup, manual or automatic; null if there was none.
 * @property lastFailed true when the most recent attempt failed.
 */
data class BackupSettings(
    val folder: BackupFolder? = null,
    val isAutomatic: Boolean = false,
    val lastBackupAt: Long? = null,
    val lastFailed: Boolean = false
)
