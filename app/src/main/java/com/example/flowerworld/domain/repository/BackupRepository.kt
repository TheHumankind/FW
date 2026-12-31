package com.example.flowerworld.domain.repository

import java.io.IOException

/** The backup was made by a newer version of the app, so this one cannot read it. */
class NewerBackupException : IOException("The backup format is newer than this app supports")

/**
 * Saves all data of the user (plants, photos, settings) to a file and brings it back.
 * The state of backups is in [SettingsRepository.backup].
 */
interface BackupRepository {
    /**
     * Makes the folder behind [folderUri] (from the system folder picker) the place for backups.
     *
     * @throws IOException if the app cannot keep access to the folder.
     */
    suspend fun setFolder(folderUri: String)

    /**
     * Saves a backup to the chosen folder. Backups made this way are never deleted by the app.
     *
     * @throws IOException if there is no folder or the backup cannot be written.
     */
    suspend fun backUp()

    /**
     * The daily backup: does nothing when it is turned off or there are no plants yet, and deletes old automatic
     * backups. A failure is only recorded in the settings, because no one is there to see it.
     */
    suspend fun backUpAutomatically()

    /**
     * Replaces all data of the app with the backup behind [sourceUri]. If it fails, the current data stays.
     *
     * @throws NewerBackupException if the backup needs a newer version of the app.
     * @throws IOException if the file is not a backup or cannot be read.
     */
    suspend fun restore(sourceUri: String)
}
