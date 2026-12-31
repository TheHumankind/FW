package com.example.flowerworld.feature.plants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestSpecies
import com.example.flowerworld.domain.model.PlantFilters
import com.example.flowerworld.domain.model.PlantSort
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.components.AppDropdown
import com.example.flowerworld.ui.components.AppFilterChip
import com.example.flowerworld.ui.components.AppFilterControls
import com.example.flowerworld.ui.components.AppFloatingButton
import com.example.flowerworld.ui.components.AppNote
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * What floats over the list of plants: the "Add plant" button and the filters, see [AppFilterControls].
 *
 * @param species the guide entries the user's plants are linked to, to choose one from.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlantControls(
    filters: PlantFilters,
    species: List<PlantSpecies>,
    hasPlants: Boolean,
    isPanelOpen: Boolean,
    onFiltersChange: (PlantFilters) -> Unit,
    onPanelToggle: () -> Unit,
    onAddPlantClick: () -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    // while the user types, only the search field stays, so that the found plants are visible above the keyboard
    val isTyping = WindowInsets.isImeVisible
    AppFilterControls(
        title = stringResource(R.string.filters_show),
        isOpen = isPanelOpen,
        isActive = filters.isNarrowing,
        onToggle = onPanelToggle,
        onReset = { onFiltersChange(filters.reset()) },
        bottomPadding = bottomPadding,
        modifier = modifier,
        isEnabled = hasPlants,
        showHeader = !isTyping,
        mainButton = { AppFloatingButton(Icons.Filled.Add, stringResource(R.string.add_plant), onAddPlantClick) }
    ) {
        AppTextField(
            value = filters.query,
            onValueChange = { onFiltersChange(filters.copy(query = it)) },
            label = stringResource(R.string.search_hint),
            imeAction = ImeAction.Search,
            onImeAction = { focusManager.clearFocus() },
            modifier = Modifier.fillMaxWidth()
        )
        if (!isTyping) {
            Dropdowns(filters, species, onFiltersChange)
            ChoiceChips(
                selected = filters.isWatered,
                yesText = stringResource(R.string.filter_watered),
                noText = stringResource(R.string.filter_not_watered),
                onSelect = { onFiltersChange(filters.copy(isWatered = it)) }
            )
            // above its chips: the panel grows upwards, so the chips stay under the finger
            if (filters.isToxic != null) AppNote(text = stringResource(R.string.filter_toxic_note))
            ChoiceChips(
                selected = filters.isToxic,
                yesText = stringResource(R.string.filter_toxic),
                noText = stringResource(R.string.filter_not_toxic),
                onSelect = { onFiltersChange(filters.copy(isToxic = it)) }
            )
        }
    }
}

@Composable
private fun Dropdowns(filters: PlantFilters, species: List<PlantSpecies>, onFiltersChange: (PlantFilters) -> Unit) {
    val language = appLanguageCode()
    val anySpecies = stringResource(R.string.search_any)
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing)) {
        AppDropdown(
            items = listOf<PlantSpecies?>(null) + species.sortedBy { it.displayName(language) },
            selected = species.firstOrNull { it.id == filters.speciesId },
            onSelect = { onFiltersChange(filters.copy(speciesId = it?.id)) },
            label = stringResource(R.string.filter_species),
            itemLabel = { it?.displayName(language) ?: anySpecies },
            modifier = Modifier.fillMaxWidth()
        )
        AppDropdown(
            items = PlantSort.entries,
            selected = filters.sort,
            onSelect = { onFiltersChange(filters.copy(sort = it)) },
            label = stringResource(R.string.sort_label),
            itemLabel = { stringResource(it.nameRes) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Two opposite chips; a tap on the [selected] one turns the filter off (null). */
@Composable
private fun ChoiceChips(selected: Boolean?, yesText: String, noText: String, onSelect: (Boolean?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing)) {
        listOf(true to yesText, false to noText).forEach { (value, text) ->
            AppFilterChip(
                text = text,
                selected = selected == value,
                onClick = { onSelect(value.takeIf { selected != value }) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlantControlsPreview() {
    FlowerWorldTheme {
        PlantControls(
            filters = PlantFilters(isWatered = false),
            species = listOf(TestSpecies),
            hasPlants = true,
            isPanelOpen = true,
            onFiltersChange = {},
            onPanelToggle = {},
            onAddPlantClick = {},
            bottomPadding = 0.dp
        )
    }
}
