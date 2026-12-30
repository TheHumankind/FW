package com.example.flowerworld.feature.hospital

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flowerworld.di.appContainer
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Symptom
import com.example.flowerworld.domain.repository.PlantRepository
import com.example.flowerworld.ui.UiStateViewModel
import kotlinx.coroutines.launch

data class DiagnosisUiState(
    val query: String = "",
    // Only diseases that have all of these are shown
    val selectedSymptoms: Set<Symptom> = emptySet(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)

/** Choice of a disease for one plant, given by the [PlantIdArg] navigation argument. */
class DiagnosisViewModel(
    private val plantRepository: PlantRepository,
    savedStateHandle: SavedStateHandle
) : UiStateViewModel<DiagnosisUiState>(DiagnosisUiState()) {
    private val plantId: String = checkNotNull(savedStateHandle[PlantIdArg])

    fun onQueryChange(value: String) = updateState { copy(query = value) }

    /** The picked symptom replaces the text that was typed to find it. */
    fun onSymptomSelect(symptom: Symptom) =
        updateState { copy(selectedSymptoms = selectedSymptoms + symptom, query = "") }

    fun onSymptomRemove(symptom: Symptom) =
        updateState { copy(selectedSymptoms = selectedSymptoms - symptom) }

    fun onDiseaseClick(disease: Disease) {
        if (currentState.isSaving) return
        updateState { copy(isSaving = true) }
        viewModelScope.launch {
            plantRepository.markSick(plantId, disease)
            updateState { copy(isSaved = true) }
        }
    }

    companion object {
        const val PlantIdArg = "plantId"

        val Factory = viewModelFactory {
            initializer { DiagnosisViewModel(appContainer.plantRepository, createSavedStateHandle()) }
        }
    }
}
