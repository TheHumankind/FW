package com.example.flowerworld.feature.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import com.example.flowerworld.ui.components.AppScreen
import com.example.flowerworld.ui.components.AppTopBar
import com.example.flowerworld.ui.theme.Dimens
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
    AppScreen(modifier = modifier.navigationBarsPadding()) {
        when (val current = state) {
            SpeciesDetailUiState.Loading -> AppTopBar(title = "", onBackClick = onBackClick)
            SpeciesDetailUiState.NotFound -> {
                AppTopBar(title = "", onBackClick = onBackClick)
                AppCenteredMessage(text = stringResource(R.string.species_not_found))
            }
            SpeciesDetailUiState.Error -> {
                AppTopBar(title = "", onBackClick = onBackClick)
                AppCenteredMessage(text = stringResource(R.string.guide_error))
            }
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
                }
            )
        }
    }
}

@Composable
private fun ColumnScope.SpeciesDetailContent(
    species: PlantSpecies,
    language: String,
    onBackClick: () -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    onAddClick: (() -> Unit)?
) {
    val title = species.displayName(language)
    AppTopBar(title = title, onBackClick = onBackClick)
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ListPadding, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (title != species.name) {
            Text(text = species.name, style = MaterialTheme.typography.titleMedium)
        }
        SpeciesCareGuide(species, onDiseaseClick)
    }
    if (onAddClick != null) {
        AppButton(
            text = stringResource(R.string.species_add),
            onClick = onAddClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenHorizontalPadding, vertical = 16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SpeciesDetailContentPreview() {
    FlowerWorldTheme {
        AppScreen {
            SpeciesDetailContent(
                species = TestSpecies,
                language = "ru",
                onBackClick = {},
                onDiseaseClick = {},
                onAddClick = {}
            )
        }
    }
}
