package com.example.flowerworld.feature.hospital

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
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Illness
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.ui.components.AppCenteredMessage
import com.example.flowerworld.ui.components.AppListScreen
import com.example.flowerworld.ui.components.plant.SickPlantCard
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** The hospital: the list of sick plants. They still need watering, and care every day. */
@Composable
fun HospitalViewer(
    sickPlants: List<Plant>,
    nowMillis: Long,
    onPlantClick: (Plant) -> Unit,
    onWaterPlant: (Plant) -> Unit,
    onPlantRecovered: (Plant) -> Unit,
    onChangeDisease: (Plant) -> Unit,
    onPlantDied: (Plant) -> Unit,
    timeUnit: IntervalUnit,
    heading: PlantHeading,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    AppListScreen(title = stringResource(R.string.hospital_title), modifier = modifier) {
        if (sickPlants.isEmpty()) {
            AppCenteredMessage(
                text = stringResource(R.string.hospital_empty),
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
                items(sickPlants, key = { it.id }) { plant ->
                    SickPlantCard(
                        plant = plant,
                        nowMillis = nowMillis,
                        onClick = { onPlantClick(plant) },
                        onWateredClick = { onWaterPlant(plant) },
                        onRecoveredClick = { onPlantRecovered(plant) },
                        onChangeDiseaseClick = { onChangeDisease(plant) },
                        onDeadClick = { onPlantDied(plant) },
                        timeUnit = timeUnit,
                        heading = heading
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HospitalViewerPreview() {
    FlowerWorldTheme {
        HospitalViewer(
            sickPlants = TestPlants.map { it.copy(illness = Illness(Disease.SpiderMites, since = 0L)) },
            nowMillis = System.currentTimeMillis(),
            onPlantClick = {},
            onWaterPlant = {},
            onPlantRecovered = {},
            onChangeDisease = {},
            onPlantDied = {},
            timeUnit = IntervalUnit.Days,
            heading = PlantHeading.Title,
            bottomPadding = 0.dp
        )
    }
}
