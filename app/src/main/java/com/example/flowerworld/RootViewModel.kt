package com.example.flowerworld

import androidx.lifecycle.ViewModel
import com.example.flowerworld.di.containerViewModelFactory
import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

/** Settings that apply to the whole app and are passed down from the top. */
class RootViewModel(settingsRepository: SettingsRepository) : ViewModel() {
    val language: StateFlow<AppLanguage> = settingsRepository.language

    companion object {
        val Factory = containerViewModelFactory { RootViewModel(it.settingsRepository) }
    }
}
