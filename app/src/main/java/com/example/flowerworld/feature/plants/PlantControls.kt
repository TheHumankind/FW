package com.example.flowerworld.feature.plants

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.flowerworld.ui.components.AppIconButton
import com.example.flowerworld.ui.components.AppNote
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.components.FooterMargin
import com.example.flowerworld.ui.components.floatingSurface
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private val ButtonSize = 52.dp
private val ButtonIconSize = 24.dp

/** How far the panel reaches behind the footer, so that its rounded corners leave no gaps. */
private val FooterOverlap = 12.dp

/**
 * What floats over the list of plants: the "Add plant" button between the buttons that reset and open the filters (when
 * there is something to reset or to filter), and the panel with the filters. The panel slides out of the footer and
 * covers the buttons.
 *
 * @param species the guide entries the user's plants are linked to, to choose one from.
 * @param bottomPadding the space the footer takes.
 */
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
    val isOpen = isPanelOpen && hasPlants
    val panel = updateTransition(isOpen, label = "filterPanel")
    // once the panel covers the side buttons they are taken away, or their shadows would stick out at its edges
    val showSideButtons = hasPlants && !(panel.currentState && panel.targetState)
    BackHandler(enabled = isOpen, onBack = onPanelToggle)
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = Dimens.ListPadding),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(top = Dimens.ListItemSpacing, bottom = bottomPadding + Dimens.ListItemSpacing)) {
            if (showSideButtons && filters.isNarrowing) {
                SurfaceButton(
                    icon = Icons.Filled.FilterListOff,
                    contentDescription = stringResource(R.string.filters_reset),
                    onClick = { onFiltersChange(filters.reset()) },
                    modifier = Modifier.align(Alignment.CenterStart)
                )
            }
            FilledButton(
                icon = Icons.Filled.Add,
                contentDescription = stringResource(R.string.add_plant),
                onClick = onAddPlantClick,
                modifier = Modifier.align(Alignment.Center)
            )
            if (showSideButtons) {
                FilterButton(
                    isActive = filters.isNarrowing,
                    onClick = onPanelToggle,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
        panel.AnimatedVisibility(
            visible = { it },
            // the lower edge stays behind the footer, so the panel seems to come out of it
            enter = expandVertically(expandFrom = Alignment.Top),
            exit = shrinkVertically(shrinkTowards = Alignment.Top),
            // no footer while the keyboard is open
            modifier = Modifier.padding(bottom = (bottomPadding - FooterMargin - FooterOverlap).coerceAtLeast(0.dp))
        ) {
            FilterPanel(filters, species, onFiltersChange, onHideClick = onPanelToggle)
        }
    }
}

/** Opens the filters; filled while some filter is on, so a shortened list is not a surprise. */
@Composable
private fun FilterButton(isActive: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.filters_show)
    if (isActive) {
        FilledButton(Icons.Filled.FilterList, description, onClick, modifier)
    } else {
        SurfaceButton(Icons.Filled.FilterList, description, onClick, modifier)
    }
}

@Composable
private fun SurfaceButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        size = ButtonSize,
        iconSize = ButtonIconSize,
        modifier = modifier.floatingSurface(MaterialTheme.shapes.large)
    )
}

@Composable
private fun FilledButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledIconButton(onClick = onClick, shape = MaterialTheme.shapes.large, modifier = modifier.size(ButtonSize)) {
        Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(ButtonIconSize))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterPanel(
    filters: PlantFilters,
    species: List<PlantSpecies>,
    onFiltersChange: (PlantFilters) -> Unit,
    onHideClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    // while the user types, only the search field stays, so that the found plants are visible above the keyboard
    val isTyping = WindowInsets.isImeVisible
    val square = CornerSize(0.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .floatingSurface(MaterialTheme.shapes.large.copy(bottomStart = square, bottomEnd = square))
            // a tap between the filters must not reach what is behind the panel
            .pointerInput(Unit) { detectTapGestures {} }
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ListPadding)
            .padding(bottom = if (isTyping) 0.dp else FooterOverlap),
        verticalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing)
    ) {
        if (!isTyping) PanelHeader(filters, onFiltersChange, onHideClick)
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
private fun PanelHeader(filters: PlantFilters, onFiltersChange: (PlantFilters) -> Unit, onHideClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.filters_show),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (filters.isNarrowing) {
            AppIconButton(
                icon = Icons.Filled.FilterListOff,
                contentDescription = stringResource(R.string.filters_reset),
                onClick = { onFiltersChange(filters.reset()) },
                iconSize = ButtonIconSize
            )
        }
        AppIconButton(
            icon = Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(R.string.filters_hide),
            onClick = onHideClick,
            iconSize = ButtonIconSize
        )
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
