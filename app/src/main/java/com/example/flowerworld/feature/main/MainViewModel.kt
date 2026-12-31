package com.example.flowerworld.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowerworld.di.containerViewModelFactory
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.repository.PlantRepository
import com.example.flowerworld.domain.repository.SettingsRepository
import com.example.flowerworld.ui.components.FooterTab
import com.example.flowerworld.ui.stateInViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    // The plants are not read from the database yet, so the lists being empty means nothing
    val isLoading: Boolean = false,
    // Selected footer tab; plants are shown by default
    val selectedTab: FooterTab = FooterTab.Plants,
    // Healthy plants
    val plants: List<Plant> = emptyList(),
    // The hospital: living plants with an illness
    val sickPlants: List<Plant> = emptyList(),
    // The graveyard: plants marked as dead, the most recent first
    val deadPlants: List<Plant> = emptyList(),
    // One-time hint about battery optimization and autostart, shown once the user has plants
    val showReminderHint: Boolean = false,
    // What the time left until watering is counted in on the plant cards
    val cardTimeUnit: IntervalUnit = IntervalUnit.Days,
    // Which name of a plant is the heading of its card
    val cardHeading: PlantHeading = PlantHeading.Title
)

class MainViewModel(
    private val plantRepository: PlantRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val selectedTab = MutableStateFlow(FooterTab.Plants)

    val uiState: StateFlow<MainUiState> = combine(
        selectedTab,
        plantRepository.plants,
        plantRepository.deadPlants,
        settingsRepository.reminderHintShown,
        // combine() takes at most five typed flows, so the two card settings go in as a pair
        combine(settingsRepository.cardTimeUnit, settingsRepository.cardHeading) { unit, heading -> unit to heading }
    ) { tab, plants, deadPlants, hintShown, (cardTimeUnit, cardHeading) ->
        // the plant that needs watering first (overdue ones included) goes to the top
        val (sickPlants, healthyPlants) = plants.sortedBy { it.nextWateringAt }.partition { it.illness != null }
        MainUiState(
            selectedTab = tab,
            plants = healthyPlants,
            sickPlants = sickPlants,
            deadPlants = deadPlants,
            showReminderHint = plants.isNotEmpty() && !hintShown,
            cardTimeUnit = cardTimeUnit,
            cardHeading = cardHeading
        )
    }.stateInViewModel(this, MainUiState(isLoading = true))

    fun onFooterSelect(tab: FooterTab) = selectedTab.update { tab }

    fun onWaterPlant(plant: Plant) {
        viewModelScope.launch { plantRepository.markWatered(plant.id) }
    }

    fun onPlantRecovered(plant: Plant) {
        viewModelScope.launch { plantRepository.markRecovered(plant.id) }
    }

    fun onPlantDied(plant: Plant) {
        viewModelScope.launch { plantRepository.markDead(plant.id) }
    }

    fun onRevivePlant(plant: Plant) {
        viewModelScope.launch { plantRepository.revive(plant.id) }
    }

    fun onReminderHintDismiss() {
        viewModelScope.launch { settingsRepository.markReminderHintShown() }
    }

    companion object {
        val Factory = containerViewModelFactory { MainViewModel(it.plantRepository, it.settingsRepository) }
    }
}
