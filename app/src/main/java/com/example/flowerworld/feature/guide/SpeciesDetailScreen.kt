package com.example.flowerworld.feature.guide

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestSpecies
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.components.AppButton
import com.example.flowerworld.ui.components.AppCenteredMessage
import com.example.flowerworld.ui.components.AppPageScreen
import com.example.flowerworld.ui.components.AppScreen
import com.example.flowerworld.ui.components.AppTopBar
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * The care guide of one catalog species. "Add to my plants" calls [onAddClick] with the name to show, the
 * watering interval in days for the current season (null when the catalog has none) and the species id,
 * so the add-plant form can be filled in and the new plant linked to this guide. A null [onAddClick] hides the
 * button: the page was opened from a plant the user already has. [onDiseaseClick] opens the page of a disease.
 */
@Composable
fun SpeciesDetailScreen(
    onBackClick: () -> Unit,
    onAddClick: ((title: String, intervalDays: Int?, speciesId: String) -> Unit)?,
    onDiseaseClick: (Disease) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpeciesDetailViewModel = viewModel(factory = SpeciesDetailViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val language = appLanguageCode()
    when (val current = state) {
        SpeciesDetailUiState.Loading -> AppPageScreen(title = "", onBackClick = onBackClick, modifier = modifier) {}
        SpeciesDetailUiState.NotFound -> SpeciesMessage(R.string.species_not_found, onBackClick, modifier)
        SpeciesDetailUiState.Error -> SpeciesMessage(R.string.guide_error, onBackClick, modifier)
        is SpeciesDetailUiState.Success -> SpeciesDetailContent(
            species = current.species,
            language = language,
            onBackClick = onBackClick,
            onDiseaseClick = onDiseaseClick,
            onAddClick = onAddClick?.let { add ->
                {
                    val days = current.species.watering.suggestedDays(Season.current())
                    add(current.species.displayName(language), days, current.species.id)
                }
            },
            modifier = modifier
        )
    }
}

/** The page without a species: only a back button and the reason. */
@Composable
private fun SpeciesMessage(text: Int, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    AppScreen(modifier = modifier) {
        AppTopBar(title = "", onBackClick = onBackClick)
        AppCenteredMessage(text = stringResource(text))
    }
}

@Composable
private fun SpeciesDetailContent(
    species: PlantSpecies,
    language: String,
    onBackClick: () -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    onAddClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    AppPageScreen(
        title = species.displayName(language),
        onBackClick = onBackClick,
        modifier = modifier,
        button = onAddClick?.let { add ->
            { buttonModifier ->
                AppButton(text = stringResource(R.string.species_add), onClick = add, modifier = buttonModifier)
            }
        }
    ) {
        SpeciesCareGuide(species, onDiseaseClick)
    }
}

@Preview(showBackground = true)
@Composable
private fun SpeciesDetailContentPreview() {
    FlowerWorldTheme {
        SpeciesDetailContent(
            species = TestSpecies,
            language = "ru",
            onBackClick = {},
            onDiseaseClick = {},
            onAddClick = {}
        )
    }
}
