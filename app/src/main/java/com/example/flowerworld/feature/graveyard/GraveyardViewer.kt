package com.example.flowerworld.feature.graveyard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestPlants
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.ui.components.AppCenteredMessage
import com.example.flowerworld.ui.components.AppListScreen
import com.example.flowerworld.ui.components.plant.DeadPlantCard
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** The graveyard: the list of plants the user has marked as dead. */
@Composable
fun GraveyardViewer(
    deadPlants: List<Plant>,
    onPlantClick: (Plant) -> Unit,
    onRevivePlant: (Plant) -> Unit,
    heading: PlantHeading,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    AppListScreen(title = stringResource(R.string.graveyard_title), modifier = modifier) {
        if (deadPlants.isEmpty()) {
            AppCenteredMessage(
                text = stringResource(R.string.graveyard_empty),
                modifier = Modifier.padding(bottom = bottomPadding)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = Dimens.ListPadding,
                    end = Dimens.ListPadding,
                    top = Dimens.ListPadding,
                    // the footer floats over the end of the list
                    bottom = Dimens.ListPadding + bottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(Dimens.ListItemSpacing),
                modifier = Modifier.fillMaxSize()
            ) {
                items(deadPlants, key = { it.id }) { plant ->
                    DeadPlantCard(
                        plant = plant,
                        onClick = { onPlantClick(plant) },
                        onReviveClick = { onRevivePlant(plant) },
                        heading = heading
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GraveyardViewerPreview() {
    FlowerWorldTheme {
        GraveyardViewer(
            deadPlants = TestPlants.map { it.copy(diedAt = 1_790_000_000_000L) },
            onPlantClick = {},
            onRevivePlant = {},
            heading = PlantHeading.Title,
            bottomPadding = 0.dp
        )
    }
}
