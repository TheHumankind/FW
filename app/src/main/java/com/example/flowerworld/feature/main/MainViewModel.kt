package com.example.flowerworld.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowerworld.di.containerViewModelFactory
import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantFilters
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.applyFilters
import com.example.flowerworld.domain.repository.PlantRepository
import com.example.flowerworld.domain.repository.SettingsRepository
import com.example.flowerworld.domain.repository.SpeciesCatalogRepository
import com.example.flowerworld.ui.components.FooterTab
import com.example.flowerworld.ui.stateInViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.Collator
import java.util.Locale

data class MainUiState(
    // The plants are not read from the database yet, so the lists being empty means nothing
    val isLoading: Boolean = false,
    // The moment the lists are shown for: the time left until watering is counted from it
    val nowMillis: Long = 0L,
    // Selected footer tab; plants are shown by default
    val selectedTab: FooterTab = FooterTab.Plants,
    // Healthy plants that match the filters
    val plants: List<Plant> = emptyList(),
    // Whether there are healthy plants at all, shown or hidden by the filters
    val hasPlants: Boolean = false,
    val filters: PlantFilters = PlantFilters(),
    val isFilterPanelOpen: Boolean = false,
    // The plant guide entries of the healthy plants, to filter by
    val plantSpecies: List<PlantSpecies> = emptyList(),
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
    private val settingsRepository: SettingsRepository,
    private val speciesCatalog: SpeciesCatalogRepository
) : ViewModel() {
    private data class FilterState(val filters: PlantFilters = PlantFilters(), val isPanelOpen: Boolean = false)

    private data class CardSettings(val timeUnit: IntervalUnit, val heading: PlantHeading, val language: AppLanguage)

    private val selectedTab = MutableStateFlow(FooterTab.Plants)
    private val filterState = MutableStateFlow(FilterState())

    /** The plant guide entries of the living plants by id; the guide is not read until the filters are opened. */
    private val species: StateFlow<Map<String, PlantSpecies>> = flow {
        filterState.first { it.isPanelOpen }
        emitAll(
            plantRepository.plants
                .map { plants -> plants.mapNotNull { it.speciesId }.toSet() }
                .distinctUntilChanged()
                .map(::findSpecies)
        )
    }.stateInViewModel(this, emptyMap())

    private val cardSettings = combine(
        settingsRepository.cardTimeUnit,
        settingsRepository.cardHeading,
        settingsRepository.language,
        ::CardSettings
    )

    /**
     * The current time, again every minute. It starts anew when the user comes back to the app, so the cards do not
     * keep the time left (and the filters the watering state) of the moment the app was opened.
     */
    private val currentTime: Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(TimeRefreshMillis)
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        selectedTab,
        plantRepository.plants,
        plantRepository.deadPlants,
        // combine() takes at most five typed flows, so some go in together
        combine(settingsRepository.reminderHintShown, cardSettings, currentTime, ::Triple),
        combine(filterState, species, ::Pair)
    ) { tab, plants, deadPlants, (hintShown, cards, nowMillis), (filterState, species) ->
        // the plant that needs watering first (overdue ones included) goes to the top
        val (sickPlants, healthyPlants) = plants.sortedBy { it.nextWateringAt }.partition { it.illness != null }
        val plantSpecies = healthyPlants.mapNotNull { species[it.speciesId] }.distinct()
        // the last plant of the chosen species may be gone by now
        val filters = filterState.filters.run { copy(speciesId = speciesId?.takeIf { id -> plantSpecies.any { it.id == id } }) }
        MainUiState(
            selectedTab = tab,
            nowMillis = nowMillis,
            plants = healthyPlants.applyFilters(
                filters = filters,
                species = species,
                heading = cards.heading,
                nowMillis = nowMillis,
                collator = Collator.getInstance(Locale.forLanguageTag(cards.language.tag))
            ),
            hasPlants = healthyPlants.isNotEmpty(),
            filters = filters,
            isFilterPanelOpen = filterState.isPanelOpen,
            plantSpecies = plantSpecies,
            sickPlants = sickPlants,
            deadPlants = deadPlants,
            showReminderHint = plants.isNotEmpty() && !hintShown,
            cardTimeUnit = cards.timeUnit,
            cardHeading = cards.heading
        )
    }.stateInViewModel(this, MainUiState(isLoading = true))

    fun onFooterSelect(tab: FooterTab) = selectedTab.update { tab }

    fun onFiltersChange(filters: PlantFilters) = filterState.update { it.copy(filters = filters) }

    fun onFilterPanelToggle() = filterState.update { it.copy(isPanelOpen = !it.isPanelOpen) }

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

    /** Without the guide the filters by species and toxicity find nothing, the others still work. */
    private suspend fun findSpecies(ids: Set<String>): Map<String, PlantSpecies> = try {
        ids.mapNotNull { speciesCatalog.find(it) }.associateBy { it.id }
    } catch (_: IOException) {
        emptyMap()
    }

    companion object {
        private const val TimeRefreshMillis = 60_000L

        val Factory = containerViewModelFactory {
            MainViewModel(it.plantRepository, it.settingsRepository, it.speciesCatalogRepository)
        }
    }
}
