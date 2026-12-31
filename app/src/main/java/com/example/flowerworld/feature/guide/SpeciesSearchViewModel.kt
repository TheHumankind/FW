package com.example.flowerworld.feature.guide

import androidx.lifecycle.viewModelScope
import com.example.flowerworld.di.containerViewModelFactory
import com.example.flowerworld.domain.model.LightLevel
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.SpeciesFilters
import com.example.flowerworld.domain.model.SpeciesGroup
import com.example.flowerworld.domain.repository.SpeciesCatalogRepository
import com.example.flowerworld.ui.UiStateViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

/** What the plant guide shows below the filters. */
sealed interface SpeciesSearchResults {
    data object Loading : SpeciesSearchResults
    data class Success(val species: List<PlantSpecies>) : SpeciesSearchResults
    data object Error : SpeciesSearchResults
}

/** What the catalog looks through. */
enum class GuideScope { All, Plants, Diseases }

data class SpeciesSearchUiState(
    val query: String = "",
    // Diseases are searched by their translated names, so the screen does it itself
    val scope: GuideScope = GuideScope.All,
    val filters: SpeciesFilters = SpeciesFilters(),
    val isFilterPanelOpen: Boolean = false,
    val results: SpeciesSearchResults = SpeciesSearchResults.Loading
)

/** Searches the bundled plant catalog; the list is shown right away and narrows as the user types. */
class SpeciesSearchViewModel(
    private val catalog: SpeciesCatalogRepository
) : UiStateViewModel<SpeciesSearchUiState>(SpeciesSearchUiState()) {
    private var searchJob: Job? = null

    init {
        refresh()
    }

    fun onQueryChange(value: String) {
        updateState { copy(query = value) }
        refresh()
    }

    fun onGroupSelect(group: SpeciesGroup?) {
        updateState { copy(filters = filters.copy(group = group)) }
        refresh()
    }

    fun onLightSelect(light: LightLevel?) {
        updateState { copy(filters = filters.copy(light = light)) }
        refresh()
    }

    fun onPetSafeToggle() {
        updateState { copy(filters = filters.copy(petSafeOnly = !filters.petSafeOnly)) }
        refresh()
    }

    fun onFiltersReset() {
        updateState { copy(filters = SpeciesFilters()) }
        refresh()
    }

    fun onScopeSelect(scope: GuideScope) = updateState { copy(scope = scope, isFilterPanelOpen = false) }

    fun onFilterPanelToggle() = updateState { copy(isFilterPanelOpen = !isFilterPanelOpen) }

    private fun refresh() {
        searchJob?.cancel()
        val state = currentState
        searchJob = viewModelScope.launch {
            val results = try {
                SpeciesSearchResults.Success(catalog.search(state.query, state.filters))
            } catch (e: IOException) {
                SpeciesSearchResults.Error
            }
            updateState { copy(results = results) }
        }
    }

    companion object {
        val Factory = containerViewModelFactory { SpeciesSearchViewModel(it.speciesCatalogRepository) }
    }
}
