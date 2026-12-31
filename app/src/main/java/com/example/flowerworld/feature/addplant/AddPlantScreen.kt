package com.example.flowerworld.feature.addplant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.feature.guide.SpeciesPickerDialog
import com.example.flowerworld.feature.guide.SpeciesSection
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.FieldError
import com.example.flowerworld.ui.components.AppButton
import com.example.flowerworld.ui.components.AppIntervalField
import com.example.flowerworld.ui.components.AppPageScreen
import com.example.flowerworld.ui.components.AppPhotoPicker
import com.example.flowerworld.ui.components.AppSection
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.components.rememberPhotoPicker
import com.example.flowerworld.ui.message
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * Full screen form that creates a new plant. Calls [onClose] when the user leaves it or the plant is added;
 * [onSpeciesClick] gets the id of the plant guide entry to open.
 */
@Composable
fun AddPlantScreen(
    onClose: () -> Unit,
    onSpeciesClick: (speciesId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddPlantViewModel = viewModel(factory = AddPlantViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pickPhoto = rememberPhotoPicker(viewModel::onPhotoPicked)

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onClose()
    }

    AddPlantContent(
        state = state,
        onTitleChange = viewModel::onTitleChange,
        onNotesChange = viewModel::onNotesChange,
        onNameChange = viewModel::onNameChange,
        onWateringIntervalChange = viewModel::onWateringIntervalChange,
        onIntervalUnitChange = viewModel::onIntervalUnitChange,
        onPhotoClick = pickPhoto,
        onSpeciesClick = onSpeciesClick,
        onSpeciesPickRequest = viewModel::onSpeciesPickRequest,
        onSpeciesPicked = viewModel::onSpeciesPicked,
        onSpeciesPickDismiss = viewModel::onSpeciesPickDismiss,
        onSpeciesUnlink = viewModel::onSpeciesUnlink,
        onAddClick = viewModel::onAddClick,
        onBackClick = onClose,
        modifier = modifier
    )
}

@Composable
private fun AddPlantContent(
    state: AddPlantUiState,
    onTitleChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onWateringIntervalChange: (String) -> Unit,
    onIntervalUnitChange: (IntervalUnit) -> Unit,
    onPhotoClick: () -> Unit,
    onSpeciesClick: (speciesId: String) -> Unit,
    onSpeciesPickRequest: () -> Unit,
    onSpeciesPicked: (species: PlantSpecies, name: String) -> Unit,
    onSpeciesPickDismiss: () -> Unit,
    onSpeciesUnlink: () -> Unit,
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.pickingSpecies) {
        val language = appLanguageCode()
        SpeciesPickerDialog(
            onPicked = { onSpeciesPicked(it, it.displayName(language)) },
            onDismiss = onSpeciesPickDismiss
        )
    }
    AppPageScreen(
        title = stringResource(R.string.add_plant),
        onBackClick = onBackClick,
        modifier = modifier.imePadding(),
        button = { buttonModifier ->
            AppButton(
                text = stringResource(R.string.add),
                onClick = onAddClick,
                enabled = !state.isSaving,
                modifier = buttonModifier
            )
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing)) {
            AppPhotoPicker(photoUri = state.photoUri, onClick = onPhotoClick)
            if (state.saveFailed) {
                Text(
                    text = stringResource(R.string.error_save_failed),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        // first, because the choice fills in the fields below
        SpeciesSection(
            species = state.species,
            onSpeciesClick = onSpeciesClick,
            onPickClick = onSpeciesPickRequest,
            onUnlinkClick = onSpeciesUnlink
        )
        AppSection(title = stringResource(R.string.section_about_plant)) {
            AppTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = stringResource(R.string.field_title),
                errorText = state.titleError?.message(),
                modifier = Modifier.fillMaxWidth()
            )
            AppTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.field_name),
                errorText = state.nameError?.message(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        AppSection(title = stringResource(R.string.species_watering)) {
            AppIntervalField(
                value = state.wateringInterval,
                onValueChange = onWateringIntervalChange,
                unit = state.intervalUnit,
                onUnitChange = onIntervalUnitChange,
                label = stringResource(R.string.field_watering_interval),
                errorText = state.intervalError?.message()
            )
        }
        AppSection(title = stringResource(R.string.field_notes)) {
            AppTextField(
                value = state.notes,
                onValueChange = onNotesChange,
                label = stringResource(R.string.field_notes),
                singleLine = false,
                minLines = 3,
                imeAction = ImeAction.Default,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddPlantContentPreview() {
    FlowerWorldTheme {
        AddPlantContent(
            state = AddPlantUiState(title = "Monstera", intervalError = FieldError.Required),
            onTitleChange = {},
            onNotesChange = {},
            onNameChange = {},
            onWateringIntervalChange = {},
            onIntervalUnitChange = {},
            onPhotoClick = {},
            onSpeciesClick = {},
            onSpeciesPickRequest = {},
            onSpeciesPicked = { _, _ -> },
            onSpeciesPickDismiss = {},
            onSpeciesUnlink = {},
            onAddClick = {},
            onBackClick = {}
        )
    }
}
