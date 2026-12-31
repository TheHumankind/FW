package com.example.flowerworld.feature.guide

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestSpecies
import com.example.flowerworld.domain.model.LightLevel
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.SpeciesFilters
import com.example.flowerworld.domain.model.SpeciesGroup
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.components.AppCenteredMessage
import com.example.flowerworld.ui.components.AppDropdown
import com.example.flowerworld.ui.components.AppFilterChip
import com.example.flowerworld.ui.components.AppLoading
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.labels.everyDaysText
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private val FilterSpacing = 8.dp
private const val FiltersKey = "filters"

/** The bundled plant guide: search by name in any language, narrow by kind, light and pet safety. */
@Composable
fun GuideSearch(
    onSpeciesClick: (PlantSpecies) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpeciesSearchViewModel = viewModel(factory = SpeciesSearchViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    GuideSearchContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onSearch = {
            // results need the room the keyboard takes
            focusManager.clearFocus()
            keyboard?.hide()
        },
        onGroupSelect = viewModel::onGroupSelect,
        onLightSelect = viewModel::onLightSelect,
        onPetSafeToggle = viewModel::onPetSafeToggle,
        onSpeciesClick = onSpeciesClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuideSearchContent(
    state: SpeciesSearchUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onGroupSelect: (SpeciesGroup?) -> Unit,
    onLightSelect: (LightLevel?) -> Unit,
    onPetSafeToggle: () -> Unit,
    onSpeciesClick: (PlantSpecies) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters: @Composable (Modifier) -> Unit = { filtersModifier ->
        GuideFilters(
            filters = state.filters,
            onGroupSelect = onGroupSelect,
            onLightSelect = onLightSelect,
            onPetSafeToggle = onPetSafeToggle,
            modifier = filtersModifier
        )
    }
    Column(modifier.fillMaxSize()) {
        AppTextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = stringResource(R.string.search_hint),
            imeAction = ImeAction.Search,
            onImeAction = onSearch,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.ListPadding)
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val results = state.results
            if (results is SpeciesSearchResults.Success && results.species.isNotEmpty()) {
                SpeciesList(results.species, onSpeciesClick, filters)
            } else {
                Column(Modifier.fillMaxSize()) {
                    filters(
                        Modifier.padding(
                            start = Dimens.ListPadding,
                            end = Dimens.ListPadding,
                            top = FilterSpacing
                        )
                    )
                    GuideMessage(results, Modifier.weight(1f))
                }
            }
        }
        // hidden while the user types: the results need the space above the keyboard
        if (!WindowInsets.isImeVisible) {
            Text(
                text = stringResource(R.string.guide_attribution),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            )
        }
    }
}

/** What is shown instead of the list: loading, an error or "nothing found". */
@Composable
private fun GuideMessage(results: SpeciesSearchResults, modifier: Modifier = Modifier) {
    when (results) {
        SpeciesSearchResults.Loading -> AppLoading(modifier)
        SpeciesSearchResults.Error -> AppCenteredMessage(stringResource(R.string.guide_error), modifier)
        is SpeciesSearchResults.Success -> AppCenteredMessage(stringResource(R.string.search_empty), modifier)
    }
}

@Composable
private fun GuideFilters(
    filters: SpeciesFilters,
    onGroupSelect: (SpeciesGroup?) -> Unit,
    onLightSelect: (LightLevel?) -> Unit,
    onPetSafeToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(FilterSpacing)) {
        Row(horizontalArrangement = Arrangement.spacedBy(FilterSpacing)) {
            AppDropdown(
                items = listOf<SpeciesGroup?>(null) + SpeciesGroup.entries,
                selected = filters.group,
                onSelect = onGroupSelect,
                label = stringResource(R.string.guide_kind),
                itemLabel = { group -> stringResource(group?.nameRes ?: R.string.search_any) },
                modifier = Modifier.weight(1f)
            )
            AppDropdown(
                items = listOf<LightLevel?>(null) + LightLevel.entries,
                selected = filters.light,
                onSelect = onLightSelect,
                label = stringResource(R.string.guide_light),
                itemLabel = { light -> stringResource(light?.nameRes ?: R.string.search_any) },
                modifier = Modifier.weight(1f)
            )
        }
        AppFilterChip(
            text = stringResource(R.string.guide_pet_safe),
            selected = filters.petSafeOnly,
            onClick = onPetSafeToggle
        )
    }
}

/** The found species; [filters] are the first item, so they scroll away and leave room for results. */
@Composable
private fun SpeciesList(
    species: List<PlantSpecies>,
    onSpeciesClick: (PlantSpecies) -> Unit,
    filters: @Composable (Modifier) -> Unit
) {
    val language = appLanguageCode()
    val season = Season.current()
    LazyColumn(
        contentPadding = PaddingValues(
            start = Dimens.ListPadding,
            end = Dimens.ListPadding,
            top = FilterSpacing,
            bottom = Dimens.ListPadding
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.ListItemSpacing),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = FiltersKey) {
            // together with the item spacing this makes the usual list padding above the first card
            filters(Modifier.padding(bottom = Dimens.ListPadding - Dimens.ListItemSpacing))
        }
        items(species, key = { it.id }) { item ->
            SpeciesCard(item, language, season, onClick = { onSpeciesClick(item) })
        }
    }
}

@Composable
private fun SpeciesCard(species: PlantSpecies, language: String, season: Season, onClick: () -> Unit) {
    val title = species.displayName(language)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Eco,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (title != species.name) {
                Text(
                    text = species.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = listOfNotNull(
                    stringResource(species.light.nameRes),
                    species.watering.days[season]?.let { everyDaysText(it) }
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GuideSearchContentPreview() {
    FlowerWorldTheme {
        GuideSearchContent(
            state = SpeciesSearchUiState(results = SpeciesSearchResults.Success(listOf(TestSpecies))),
            onQueryChange = {},
            onSearch = {},
            onGroupSelect = {},
            onLightSelect = {},
            onPetSafeToggle = {},
            onSpeciesClick = {}
        )
    }
}
