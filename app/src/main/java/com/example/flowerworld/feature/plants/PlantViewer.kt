package com.example.flowerworld.feature.plants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestPlants
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantFilters
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.ui.components.AppCenteredMessage
import com.example.flowerworld.ui.components.AppListScreen
import com.example.flowerworld.ui.components.plant.PlantCard
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * Shows the user's plants as a vertical list of cards. An empty list means that the filters hide all plants, or that
 * there are none yet when [hasPlants] is false. [PlantControls] float over it.
 */
@Composable
fun PlantViewer(
    plants: List<Plant>,
    nowMillis: Long,
    hasPlants: Boolean,
    filters: PlantFilters,
    species: List<PlantSpecies>,
    isFilterPanelOpen: Boolean,
    onFiltersChange: (PlantFilters) -> Unit,
    onFilterPanelToggle: () -> Unit,
    onAddPlantClick: () -> Unit,
    onPlantClick: (Plant) -> Unit,
    onWaterPlant: (Plant) -> Unit,
    onPlantSick: (Plant) -> Unit,
    onPlantDied: (Plant) -> Unit,
    timeUnit: IntervalUnit,
    heading: PlantHeading,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    // how much of the end of the list the controls and the footer cover
    var coveredHeight by remember { mutableStateOf(bottomPadding) }
    AppListScreen(title = stringResource(R.string.plants_header), modifier = modifier) {
        if (plants.isEmpty()) {
            AppCenteredMessage(
                text = stringResource(if (hasPlants) R.string.search_empty else R.string.plant_viewer_placeholder),
                modifier = Modifier.padding(bottom = coveredHeight)
            )
        } else {
            PlantList(
                plants, nowMillis, timeUnit, heading, coveredHeight, onPlantClick, onWaterPlant, onPlantSick, onPlantDied
            )
        }
        PlantControls(
            filters = filters,
            species = species,
            hasPlants = hasPlants,
            isPanelOpen = isFilterPanelOpen,
            onFiltersChange = onFiltersChange,
            onPanelToggle = onFilterPanelToggle,
            onAddPlantClick = onAddPlantClick,
            bottomPadding = bottomPadding,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { coveredHeight = with(density) { it.height.toDp() } }
        )
    }
}

@Composable
private fun PlantList(
    plants: List<Plant>,
    nowMillis: Long,
    timeUnit: IntervalUnit,
    heading: PlantHeading,
    bottomPadding: Dp,
    onPlantClick: (Plant) -> Unit,
    onWaterPlant: (Plant) -> Unit,
    onPlantSick: (Plant) -> Unit,
    onPlantDied: (Plant) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = Dimens.ListPadding,
            end = Dimens.ListPadding,
            top = Dimens.ListPadding,
            bottom = Dimens.ListPadding + bottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.ListItemSpacing),
        modifier = Modifier.fillMaxSize()
    ) {
        items(plants, key = { it.id }) { plant ->
            PlantCard(
                plant = plant,
                nowMillis = nowMillis,
                onClick = { onPlantClick(plant) },
                onWateredClick = { onWaterPlant(plant) },
                onSickClick = { onPlantSick(plant) },
                onDeadClick = { onPlantDied(plant) },
                timeUnit = timeUnit,
                heading = heading
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlantViewerPreview() {
    FlowerWorldTheme {
        PlantViewer(
            plants = TestPlants,
            nowMillis = System.currentTimeMillis(),
            hasPlants = true,
            filters = PlantFilters(),
            species = emptyList(),
            isFilterPanelOpen = false,
            onFiltersChange = {},
            onFilterPanelToggle = {},
            onAddPlantClick = {},
            onPlantClick = {},
            onWaterPlant = {},
            onPlantSick = {},
            onPlantDied = {},
            timeUnit = IntervalUnit.Days,
            heading = PlantHeading.Title,
            bottomPadding = 0.dp
        )
    }
}
