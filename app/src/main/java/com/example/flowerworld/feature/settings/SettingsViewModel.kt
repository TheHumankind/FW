package com.example.flowerworld.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowerworld.di.containerViewModelFactory
import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.repository.SettingsRepository
import com.example.flowerworld.ui.stateInViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalTime

/** What the settings screen shows. */
sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Success(
        val language: AppLanguage,
        val cardTimeUnit: IntervalUnit,
        val cardHeading: PlantHeading,
        val reminderTime: LocalTime
    ) : SettingsUiState
}

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> =
        combine(
            settingsRepository.language,
            settingsRepository.cardTimeUnit,
            settingsRepository.cardHeading,
            settingsRepository.reminderTime
        ) { language, cardTimeUnit, cardHeading, reminderTime ->
            SettingsUiState.Success(language, cardTimeUnit, cardHeading, reminderTime)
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

    companion object {
        val Factory = containerViewModelFactory { SettingsViewModel(it.settingsRepository) }
    }
}
