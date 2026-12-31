package com.example.flowerworld.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowerworld.di.containerViewModelFactory
import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.model.BackupSettings
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.repository.BackupRepository
import com.example.flowerworld.domain.repository.NewerBackupException
import com.example.flowerworld.domain.repository.SettingsRepository
import com.example.flowerworld.ui.stateInViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalTime

/** What the settings screen shows. */
sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Success(
        val language: AppLanguage,
        val cardTimeUnit: IntervalUnit,
        val cardHeading: PlantHeading,
        val reminderTime: LocalTime,
        val backup: BackupSettings = BackupSettings(),
        // a backup or a restore is running
        val isBackupBusy: Boolean = false,
        // how the restore the user just asked for ended; null before that
        val restoreResult: RestoreResult? = null
    ) : SettingsUiState
}

enum class RestoreResult { Restored, Failed, NewerVersion }

/** What the user wanted when the app had to ask for the backup folder first. */
enum class AfterFolderPick { Nothing, BackUp, TurnOnAutomatic }

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository
) : ViewModel() {
    private data class BackupWork(val isBusy: Boolean = false, val restoreResult: RestoreResult? = null)

    private val backupWork = MutableStateFlow(BackupWork())

    val uiState: StateFlow<SettingsUiState> =
        combine(
            settingsRepository.language,
            settingsRepository.cardTimeUnit,
            settingsRepository.cardHeading,
            settingsRepository.reminderTime,
            settingsRepository.backup
        ) { language, cardTimeUnit, cardHeading, reminderTime, backup ->
            SettingsUiState.Success(language, cardTimeUnit, cardHeading, reminderTime, backup)
        }.combine(backupWork) { state, work ->
            state.copy(isBackupBusy = work.isBusy, restoreResult = work.restoreResult)
        }.stateInViewModel(this, SettingsUiState.Loading)

    fun onLanguageSelect(language: AppLanguage) {
        viewModelScope.launch { settingsRepository.setLanguage(language) }
    }

    fun onCardTimeUnitSelect(unit: IntervalUnit) {
        viewModelScope.launch { settingsRepository.setCardTimeUnit(unit) }
    }

    fun onCardHeadingSelect(heading: PlantHeading) {
        viewModelScope.launch { settingsRepository.setCardHeading(heading) }
    }

    fun onReminderTimeSelect(time: LocalTime) {
        viewModelScope.launch { settingsRepository.setReminderTime(time) }
    }

    fun onAutomaticBackupChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutomaticBackup(enabled) }
    }

    fun onBackupFolderPick(uri: String, next: AfterFolderPick) = launchBackupWork {
        try {
            backupRepository.setFolder(uri)
            when (next) {
                AfterFolderPick.Nothing -> Unit
                AfterFolderPick.BackUp -> backupRepository.backUp()
                AfterFolderPick.TurnOnAutomatic -> settingsRepository.setAutomaticBackup(true)
            }
        } catch (_: IOException) {
            settingsRepository.setBackupFailed()
        }
        null
    }

    fun onBackUpClick() = launchBackupWork {
        try {
            backupRepository.backUp()
        } catch (_: IOException) {
            // the repository records it in the backup settings, which the screen shows
        }
        null
    }

    fun onRestoreConfirm(uri: String) = launchBackupWork {
        try {
            backupRepository.restore(uri)
            RestoreResult.Restored
        } catch (_: NewerBackupException) {
            RestoreResult.NewerVersion
        } catch (_: IOException) {
            RestoreResult.Failed
        }
    }

    /** Runs [work] unless another one is running; its result replaces the previous [RestoreResult]. */
    private fun launchBackupWork(work: suspend () -> RestoreResult?) {
        if (backupWork.value.isBusy) return
        backupWork.value = BackupWork(isBusy = true)
        viewModelScope.launch {
            val result = work()
            backupWork.value = BackupWork(restoreResult = result)
        }
    }

    companion object {
        val Factory = containerViewModelFactory { SettingsViewModel(it.settingsRepository, it.backupRepository) }
    }
}
