package com.example.flowerworld.data.repository

import android.content.Context
import android.net.Uri
import com.example.flowerworld.data.backup.BackedUpSettings
import com.example.flowerworld.data.backup.BackupArchive
import com.example.flowerworld.data.backup.BackupData
import com.example.flowerworld.data.backup.BackupFiles
import com.example.flowerworld.data.backup.DocumentFolder
import com.example.flowerworld.data.local.PlantDao
import com.example.flowerworld.data.storage.photosDir
import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.model.BackupFolder
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.repository.BackupRepository
import com.example.flowerworld.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.time.Clock
import java.time.LocalDateTime
import java.time.LocalTime

/** Keeps backups as zip files in a folder on the device that the user chose. */
class LocalBackupRepository(
    private val context: Context,
    private val plantDao: PlantDao,
    private val settings: SettingsRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : BackupRepository {
    /** The daily backup may start while the user makes or restores one. */
    private val mutex = Mutex()

    override suspend fun setFolder(folderUri: String) = withContext(dispatcher) {
        val folder = folderAt(folderUri)
        folder.keepAccess()
        val previous = settings.backup.first().folder
        settings.setBackupFolder(BackupFolder(folderUri, folder.displayName()))
        if (previous != null && previous.uri != folderUri) {
            // the access may be gone already, which is just as good
            runCatching { folderAt(previous.uri).releaseAccess() }
        }
        Unit
    }

    override suspend fun backUp() = backUp(isAutomatic = false)

    override suspend fun backUpAutomatically() {
        if (!settings.backup.first().isAutomatic) return
        // e.g. after a reinstall: backups of an empty app must not push out the good ones
        if (plantDao.allPlants().none { !it.isDeleted }) return
        try {
            backUp(isAutomatic = true)
        } catch (_: IOException) {
            // recorded by backUp, the settings screen shows it
        }
    }

    private suspend fun backUp(isAutomatic: Boolean) = withContext(dispatcher) {
        mutex.withLock {
            try {
                val folder = folderAt(settings.backup.first().folder?.uri ?: throw IOException("No backup folder"))
                // the zip is finished in the cache first, so a failure while packing leaves nothing in the user's folder
                val file = File.createTempFile("backup", ".zip", context.cacheDir)
                try {
                    BackupArchive.write(collectData(), file.outputStream())
                    folder.save(file, BackupFiles.name(isAutomatic, LocalDateTime.now(clock)))
                } finally {
                    file.delete()
                }
                settings.setBackupSucceeded(clock.millis())
                // the new backup is safe already, so a failed clean-up does not matter: the next one repeats it
                if (isAutomatic) runCatching { folder.delete(BackupFiles::outdated) }
            } catch (e: IOException) {
                settings.setBackupFailed()
                throw e
            }
        }
        Unit
    }

    // not cancellable: leaving the screen must not stop it halfway
    override suspend fun restore(sourceUri: String) = withContext(dispatcher + NonCancellable) {
        mutex.withLock {
            val data = BackupArchive.read(open(sourceUri), context.photosDir)
            val oldPhotos = plantDao.allPhotos()
            try {
                plantDao.replaceAll(data.plants, data.photos)
            } catch (e: Exception) {
                data.photos.forEach { File(it.path).delete() }
                throw IOException("Cannot save the restored data", e)
            }
            oldPhotos.forEach { File(it.path).delete() }
            restoreSettings(data.settings)
        }
    }

    private suspend fun collectData(): BackupData {
        val content = plantDao.allRows()
        val time = settings.reminderTime.first()
        return BackupData(
            createdAt = clock.millis(),
            plants = content.plants,
            photos = content.photos,
            settings = BackedUpSettings(
                language = settings.language.value.tag,
                cardTimeUnit = settings.cardTimeUnit.first().name,
                cardHeading = settings.cardHeading.first().name,
                reminderMinutes = time.hour * 60 + time.minute
            )
        )
    }

    /** A value this version of the app does not know is skipped. */
    private suspend fun restoreSettings(saved: BackedUpSettings) {
        AppLanguage.fromTag(saved.language)?.let { settings.setLanguage(it) }
        IntervalUnit.entries.firstOrNull { it.name == saved.cardTimeUnit }?.let { settings.setCardTimeUnit(it) }
        PlantHeading.entries.firstOrNull { it.name == saved.cardHeading }?.let { settings.setCardHeading(it) }
        saved.reminderMinutes?.takeIf { it in 0 until 24 * 60 }
            ?.let { settings.setReminderTime(LocalTime.of(it / 60, it % 60)) }
    }

    private fun folderAt(uri: String) = DocumentFolder(context, Uri.parse(uri))

    private fun open(uri: String) = try {
        context.contentResolver.openInputStream(Uri.parse(uri))
    } catch (e: RuntimeException) {
        throw IOException("Cannot open $uri", e)
    } ?: throw IOException("Cannot open $uri")
}
