package com.example.flowerworld.feature.addplant

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.flowerworld.di.containerViewModelFactory
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantDraft
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.parseIntervalHours
import com.example.flowerworld.domain.repository.SpeciesCatalogRepository
import com.example.flowerworld.domain.usecase.AddPlantUseCase
import com.example.flowerworld.ui.FieldError
import com.example.flowerworld.ui.UiStateViewModel
import kotlinx.coroutines.launch
import java.io.IOException

data class AddPlantUiState(
    val title: String = "",
    val notes: String = "",
    val name: String = "",
    // Kept as text while typing; parsed on "Add"
    val wateringInterval: String = "",
    val intervalUnit: IntervalUnit = IntervalUnit.Days,
    val photoUri: String? = null,
    /** The plant guide entry the new plant will be linked to, if any. */
    val speciesId: String? = null,
    /** The entry with [speciesId]; null also while it is being read. */
    val species: PlantSpecies? = null,
    /** The dialog to choose a guide entry is open. */
    val pickingSpecies: Boolean = false,
    /** What the guide put into the title and the interval; a field that still has it was not edited by the user. */
    val filledTitle: String = "",
    val filledInterval: String = "",
    val titleError: FieldError? = null,
    val nameError: FieldError? = null,
    val intervalError: FieldError? = null,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
    val isSaved: Boolean = false
) {
    /**
     * Links the form to [species] and fills in what the guide knows: [name] as the title and [days] between
     * waterings (null when the guide has none). What the user typed is kept.
     */
    fun withSpecies(species: PlantSpecies, name: String, days: Int?): AddPlantUiState {
        val interval = days?.toString().orEmpty()
        val fillTitle = title.isBlank() || title == filledTitle
        val fillInterval = wateringInterval.isBlank() ||
            (wateringInterval == filledInterval && intervalUnit == IntervalUnit.Days)
        return copy(
            speciesId = species.id,
            species = species,
            pickingSpecies = false,
            title = if (fillTitle) name else title,
            titleError = titleError.takeUnless { fillTitle },
            filledTitle = name,
            wateringInterval = if (fillInterval) interval else wateringInterval,
            intervalUnit = if (fillInterval) IntervalUnit.Days else intervalUnit,
            intervalError = intervalError.takeUnless { fillInterval },
            filledInterval = interval
        )
    }
}

class AddPlantViewModel(
    private val addPlant: AddPlantUseCase,
    private val speciesCatalog: SpeciesCatalogRepository,
    savedStateHandle: SavedStateHandle
) : UiStateViewModel<AddPlantUiState>(
    // a plant picked in a catalog arrives as the prefilled species and watering interval (days)
    savedStateHandle.prefilledForm()
) {
    init {
        currentState.speciesId?.let { id ->
            viewModelScope.launch {
                val species = try {
                    speciesCatalog.find(id)
                } catch (e: IOException) {
                    null
                }
                // the user may have chosen another one in the meantime
                updateState { if (speciesId == id) copy(species = species) else this }
            }
        }
    }

    fun onTitleChange(value: String) = updateState { copy(title = value, titleError = null) }

    fun onNotesChange(value: String) = updateState { copy(notes = value) }

    fun onNameChange(value: String) = updateState { copy(name = value, nameError = null) }

    fun onWateringIntervalChange(value: String) =
        updateState { copy(wateringInterval = value, intervalError = null) }

    fun onIntervalUnitChange(unit: IntervalUnit) = updateState { copy(intervalUnit = unit, intervalError = null) }

    fun onPhotoPicked(uri: String) = updateState { copy(photoUri = uri, saveFailed = false) }

    fun onSpeciesPickRequest() = updateState { copy(pickingSpecies = true) }

    fun onSpeciesPickDismiss() = updateState { copy(pickingSpecies = false) }

    /** The user chose a guide entry; [name] is how it is called in the language of the app. */
    fun onSpeciesPicked(species: PlantSpecies, name: String) =
        updateState { withSpecies(species, name, species.watering.suggestedDays(Season.current())) }

    fun onSpeciesUnlink() = updateState { copy(speciesId = null, species = null) }

    fun onAddClick() {
        val state = currentState
        if (state.isSaving) return

        val title = state.title.trim()
        val name = state.name.trim()
        val titleError = FieldError.Required.takeIf { title.isEmpty() }
        val nameError = FieldError.Required.takeIf { name.isEmpty() }
        val interval = parseIntervalHours(state.wateringInterval, state.intervalUnit)
        val intervalError = when {
            state.wateringInterval.isBlank() -> FieldError.Required
            interval == null -> FieldError.InvalidNumber
            else -> null
        }
        if (titleError != null || nameError != null || intervalError != null || interval == null) {
            updateState { copy(titleError = titleError, nameError = nameError, intervalError = intervalError) }
            return
        }

        val draft = PlantDraft(
            title = title,
            notes = state.notes.trim(),
            name = name,
            wateringIntervalHours = interval,
            photoSourceUri = state.photoUri,
            speciesId = state.speciesId
        )
        viewModelScope.launch {
            updateState { copy(isSaving = true, saveFailed = false) }
            try {
                addPlant(draft)
                updateState { copy(isSaving = false, isSaved = true) }
            } catch (e: IOException) {
                updateState { copy(isSaving = false, saveFailed = true) }
            }
        }
    }

    companion object {
        const val TitleArg = "title"
        const val IntervalArg = "interval"
        const val SpeciesArg = "species"

        val Factory = containerViewModelFactory {
            AddPlantViewModel(it.addPlantUseCase, it.speciesCatalogRepository, createSavedStateHandle())
        }

        private fun SavedStateHandle.prefilledForm(): AddPlantUiState {
            val title = get<String>(TitleArg).orEmpty()
            val interval = get<Int>(IntervalArg)?.takeIf { it > 0 }?.toString().orEmpty()
            return AddPlantUiState(
                title = title,
                wateringInterval = interval,
                speciesId = get<String>(SpeciesArg)?.takeIf { it.isNotEmpty() },
                filledTitle = title,
                filledInterval = interval
            )
        }
    }
}
