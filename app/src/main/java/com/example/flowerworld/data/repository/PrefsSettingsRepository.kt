package com.example.flowerworld.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.model.BackupFolder
import com.example.flowerworld.domain.model.BackupSettings
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import java.time.LocalTime

/**
 * Keeps settings in SharedPreferences. Good enough for a couple of flags; move to DataStore
 * when more settings (theme) arrive.
 */
class PrefsSettingsRepository(context: Context) : SettingsRepository {
    private val prefs = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)

    private val reminderHintShownState = MutableStateFlow(prefs.getBoolean(KeyReminderHintShown, false))
    private val languageState = MutableStateFlow(
        AppLanguage.fromTag(prefs.getString(KeyLanguage, null)) ?: AppLanguage.systemDefault()
    )
    private val cardTimeUnitState = MutableStateFlow(
        IntervalUnit.entries.firstOrNull { it.name == prefs.getString(KeyCardTimeUnit, null) } ?: IntervalUnit.Days
    )
    private val cardHeadingState = MutableStateFlow(
        PlantHeading.entries.firstOrNull { it.name == prefs.getString(KeyCardHeading, null) } ?: PlantHeading.Title
    )
    private val reminderTimeState = MutableStateFlow(
        LocalTime.ofSecondOfDay(prefs.getInt(KeyReminderMinutes, DefaultReminderMinutes) * 60L)
    )
    private val backupState = MutableStateFlow(readBackup())

    override val reminderHintShown: Flow<Boolean> = reminderHintShownState.asStateFlow()
    override val language: StateFlow<AppLanguage> = languageState.asStateFlow()
    override val cardTimeUnit: Flow<IntervalUnit> = cardTimeUnitState.asStateFlow()
    override val cardHeading: Flow<PlantHeading> = cardHeadingState.asStateFlow()
    override val reminderTime: Flow<LocalTime> = reminderTimeState.asStateFlow()
    override val backup: Flow<BackupSettings> = backupState.asStateFlow()

    override suspend fun markReminderHintShown() {
        prefs.edit { putBoolean(KeyReminderHintShown, true) }
        reminderHintShownState.value = true
    }

    override suspend fun setLanguage(language: AppLanguage) {
        prefs.edit { putString(KeyLanguage, language.tag) }
        languageState.value = language
    }

    override suspend fun setCardTimeUnit(unit: IntervalUnit) {
        prefs.edit { putString(KeyCardTimeUnit, unit.name) }
        cardTimeUnitState.value = unit
    }

    override suspend fun setCardHeading(heading: PlantHeading) {
        prefs.edit { putString(KeyCardHeading, heading.name) }
        cardHeadingState.value = heading
    }

    override suspend fun setReminderTime(time: LocalTime) {
        val minutes = time.hour * 60 + time.minute
        prefs.edit { putInt(KeyReminderMinutes, minutes) }
        reminderTimeState.value = LocalTime.of(time.hour, time.minute)
    }

    override suspend fun setBackupFolder(folder: BackupFolder) =
        updateBackup { copy(folder = folder, lastFailed = false) }

    override suspend fun setAutomaticBackup(enabled: Boolean) = updateBackup { copy(isAutomatic = enabled) }

    override suspend fun setBackupSucceeded(atMillis: Long) =
        updateBackup { copy(lastBackupAt = atMillis, lastFailed = false) }

    override suspend fun setBackupFailed() = updateBackup { copy(lastFailed = true) }

    private fun readBackup(): BackupSettings {
        val folderUri = prefs.getString(KeyBackupFolderUri, null)
        return BackupSettings(
            folder = folderUri?.let { BackupFolder(it, prefs.getString(KeyBackupFolderName, null).orEmpty()) },
            isAutomatic = prefs.getBoolean(KeyBackupAutomatic, false),
            lastBackupAt = prefs.getLong(KeyBackupLastAt, 0L).takeIf { it > 0L },
            lastFailed = prefs.getBoolean(KeyBackupLastFailed, false)
        )
    }

    private fun updateBackup(transform: BackupSettings.() -> BackupSettings) {
        val backup = backupState.updateAndGet { it.transform() }
        prefs.edit {
            putString(KeyBackupFolderUri, backup.folder?.uri)
            putString(KeyBackupFolderName, backup.folder?.name)
            putBoolean(KeyBackupAutomatic, backup.isAutomatic)
            putLong(KeyBackupLastAt, backup.lastBackupAt ?: 0L)
            putBoolean(KeyBackupLastFailed, backup.lastFailed)
        }
    }

    private companion object {
        const val PrefsName = "settings"
        const val KeyReminderHintShown = "reminderHintShown"
        const val KeyLanguage = "language"
        const val KeyCardTimeUnit = "cardTimeUnit"
        const val KeyCardHeading = "cardHeading"
        const val KeyReminderMinutes = "reminderMinutes"
        const val KeyBackupFolderUri = "backupFolderUri"
        const val KeyBackupFolderName = "backupFolderName"
        const val KeyBackupAutomatic = "backupAutomatic"
        const val KeyBackupLastAt = "backupLastAt"
        const val KeyBackupLastFailed = "backupLastFailed"

        /** The daily notification is shown at 09:00 until the user chooses another time. */
        const val DefaultReminderMinutes = 9 * 60
    }
}
