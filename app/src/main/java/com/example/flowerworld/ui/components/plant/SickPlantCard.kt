package com.example.flowerworld.ui.components.plant

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestPlants
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Illness
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.ui.components.AppMenuCard
import com.example.flowerworld.ui.components.AppMenuItem
import com.example.flowerworld.ui.labels.capitalized
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * Card of a plant in the hospital: like [PlantCard], plus the disease under the name.
 * Long press opens a menu with "Watered", "Recovered", "Change disease" and "Dead".
 */
@Composable
fun SickPlantCard(
    plant: Plant,
    nowMillis: Long,
    onClick: () -> Unit,
    onWateredClick: () -> Unit,
    onRecoveredClick: () -> Unit,
    onChangeDiseaseClick: () -> Unit,
    onDeadClick: () -> Unit,
    modifier: Modifier = Modifier,
    timeUnit: IntervalUnit = IntervalUnit.Days,
    heading: PlantHeading = PlantHeading.Title
) {
    AppMenuCard(
        onClick = onClick,
        modifier = modifier,
        menu = { dismiss ->
            AppMenuItem(
                text = stringResource(R.string.action_watered),
                onClick = {
                    dismiss()
                    onWateredClick()
                }
            )
            AppMenuItem(
                text = stringResource(R.string.action_recovered),
                onClick = {
                    dismiss()
                    onRecoveredClick()
                }
            )
            AppMenuItem(
                text = stringResource(R.string.change_disease),
                onClick = {
                    dismiss()
                    onChangeDiseaseClick()
                }
            )
            AppMenuItem(
                text = stringResource(R.string.mark_dead),
                color = MaterialTheme.colorScheme.error,
                onClick = {
                    dismiss()
                    onDeadClick()
                }
            )
        }
    ) {
        PlantCardBody(
            plant = plant,
            heading = heading,
            middleText = plant.illness?.let { capitalized(it.disease.nameRes) },
            bottomText = wateringText(plant, nowMillis, timeUnit),
            nowMillis = nowMillis,
            onWateredClick = onWateredClick
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SickPlantCardPreview() {
    FlowerWorldTheme {
        SickPlantCard(
            plant = TestPlants.first().copy(illness = Illness(Disease.SpiderMites, since = 0L)),
            nowMillis = System.currentTimeMillis(),
            onClick = {},
            onWateredClick = {},
            onRecoveredClick = {},
            onChangeDiseaseClick = {},
            onDeadClick = {}
        )
    }
}
