package com.example.flowerworld.feature.plantinfo

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flowerworld.di.appContainer
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantPhoto
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.parseIntervalHours
import com.example.flowerworld.domain.repository.PlantRepository
import com.example.flowerworld.domain.repository.SpeciesCatalogRepository
import com.example.flowerworld.domain.usecase.AddPlantPhotoUseCase
import com.example.flowerworld.domain.usecase.DeletePlantPhotoUseCase
import com.example.flowerworld.ui.FieldError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate

/** The details of a plant the user can edit; the other rows of the screen are system data. */
enum class PlantField { Name, Title, Notes, WateringInterval }

/** An edit dialog that is open: which [field] it edits and why the last "Save" was refused, if it was. */
data class PlantEdit(val field: PlantField, val error: FieldError? = null)

/** What the plant info screen shows. */
sealed interface PlantInfoUiState {
    data object Loading : PlantInfoUiState
    data class Success(
        val plant: Plant,
        val edit: PlantEdit? = null,
        /** The last photo could not be stored. */
        val photoFailed: Boolean = false,
        /** The plant guide entry the plant is linked to, if any. */
        val species: PlantSpecies? = null,
        /** The dialog to link the plant to a guide entry is open. */
        val pickingSpecies: Boolean = false
    ) : PlantInfoUiState

    /** There is no (non-deleted) plant with the requested id. */
    data object Error : PlantInfoUiState
}

/** Observes one plant, chosen by the [PlantIdArg] navigation argument, and edits its details. */
class PlantInfoViewModel(
    private val plantRepository: PlantRepository,
    private val speciesCatalog: SpeciesCatalogRepository,
    private val addPlantPhoto: AddPlantPhotoUseCase,
    private val deletePlantPhoto: DeletePlantPhotoUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val plantId: String = checkNotNull(savedStateHandle[PlantIdArg])
    private val edit = MutableStateFlow<PlantEdit?>(null)
    private val photoFailed = MutableStateFlow(false)
    private val pickingSpecies = MutableStateFlow(false)

    // the plant together with its guide entry, so the screen is one source of truth for both
    private val plantWithSpecies = plantRepository.plant(plantId).map { plant ->
        plant to plant?.speciesId?.let { id ->
            try {
                speciesCatalog.find(id)
            } catch (e: IOException) {
                null
            }
        }
    }

    val uiState: StateFlow<PlantInfoUiState> =
        combine(plantWithSpecies, edit, photoFailed, pickingSpecies) { (plant, species), edit, photoFailed, picking ->
            if (plant != null) {
                PlantInfoUiState.Success(plant, edit, photoFailed, species, picking)
            } else {
                PlantInfoUiState.Error
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), PlantInfoUiState.Loading)

    /** The user picked an image to add to the plant. */
    fun onPhotoPicked(uri: String) {
        photoFailed.value = false
        viewModelScope.launch {
            try {
                addPlantPhoto(plantId, uri)
            } catch (e: IOException) {
                photoFailed.value = true
            }
        }
    }

    fun onPhotoDelete(photo: PlantPhoto) {
        photoFailed.value = false
        viewModelScope.launch { deletePlantPhoto(photo) }
    }

    fun onSpeciesPickRequest() {
        pickingSpecies.value = true
    }

    fun onSpeciesPickDismiss() {
        pickingSpecies.value = false
    }

    /** The user chose the guide entry that describes this plant. */
    fun onSpeciesPicked(species: PlantSpecies) {
        pickingSpecies.value = false
        viewModelScope.launch { plantRepository.setSpecies(plantId, species.id) }
    }

    fun onSpeciesUnlink() {
        viewModelScope.launch { plantRepository.setSpecies(plantId, null) }
    }

    /** Sets the watering interval to what the guide recommends for the current season. */
    fun onUseRecommendedWatering() {
        val state = uiState.value as? PlantInfoUiState.Success ?: return
        val days = state.species?.watering?.suggestedDays(Season.of(LocalDate.now().month)) ?: return
        viewModelScope.launch {
            val plant = state.plant
            plantRepository.updateDetails(plant.id, plant.title, plant.name, plant.notes, days * HoursInDay)
        }
    }

    fun onEditRequest(field: PlantField) {
        edit.value = PlantEdit(field)
    }

    /** The user typed or chose something: the error shown for the previous try no longer applies. */
    fun onEditInput() {
        edit.value = edit.value?.copy(error = null)
    }

    fun onEditDismiss() {
        edit.value = null
    }

    /** Saves the open edit: [text] is the new value; [unit] is what a watering interval in [text] is counted in. */
    fun onEditSave(text: String, unit: IntervalUnit) {
        val field = edit.value?.field ?: return
        val plant = (uiState.value as? PlantInfoUiState.Success)?.plant ?: return
        val value = text.trim()
        var title = plant.title
        var name = plant.name
        var notes = plant.notes
        var hours = plant.wateringIntervalHours
        val error: FieldError? = when (field) {
            PlantField.Name -> FieldError.Required.takeIf { value.isEmpty() }.also { name = value }
            PlantField.Title -> FieldError.Required.takeIf { value.isEmpty() }.also { title = value }
            PlantField.Notes -> null.also { notes = value }
            PlantField.WateringInterval -> {
                val parsed = parseIntervalHours(value, unit)
                when {
                    value.isEmpty() -> FieldError.Required
                    parsed == null -> FieldError.InvalidNumber
                    else -> null.also { hours = parsed }
                }
            }
        }
        if (error != null) {
            edit.value = PlantEdit(field, error)
            return
        }
        viewModelScope.launch {
            plantRepository.updateDetails(plant.id, title, name, notes, hours)
            edit.value = null
        }
    }

    companion object {
        const val PlantIdArg = "plantId"
        private const val StopTimeoutMillis = 5_000L
        private const val HoursInDay = 24

        val Factory = viewModelFactory {
            initializer {
                PlantInfoViewModel(
                    appContainer.plantRepository,
                    appContainer.speciesCatalog,
                    appContainer.addPlantPhotoUseCase,
                    appContainer.deletePlantPhotoUseCase,
                    createSavedStateHandle()
                )
            }
        }
    }
}
