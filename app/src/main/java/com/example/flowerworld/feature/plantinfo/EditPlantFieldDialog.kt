package com.example.flowerworld.feature.plantinfo

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestPlants
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.ui.components.AppButton
import com.example.flowerworld.ui.components.AppIntervalField
import com.example.flowerworld.ui.components.AppOutlinedButton
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.message
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * Dialog that edits one detail of [plant] (see [PlantEdit.field]). The text lives here while the user types;
 * [onSave] gets it (and the unit of a watering interval) and the view model decides if it is valid.
 */
@Composable
fun EditPlantFieldDialog(
    plant: Plant,
    edit: PlantEdit,
    onSave: (text: String, unit: IntervalUnit) -> Unit,
    onInput: () -> Unit,
    onDismiss: () -> Unit
) {
    val field = edit.field
    val initialUnit = IntervalUnit.of(plant.wateringIntervalHours)
    var text by rememberSaveable(field) {
        mutableStateOf(
            when (field) {
                PlantField.Name -> plant.name
                PlantField.Title -> plant.title
                PlantField.Notes -> plant.notes
                PlantField.WateringInterval -> (plant.wateringIntervalHours / initialUnit.hours).toString()
            }
        )
    }
    var unit by rememberSaveable(field) { mutableStateOf(initialUnit) }
    val label = stringResource(
        when (field) {
            PlantField.Name -> R.string.field_name_optional
            PlantField.Title -> R.string.field_title
            PlantField.Notes -> R.string.field_notes
            PlantField.WateringInterval -> R.string.field_watering_interval
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label) },
        text = {
            if (field == PlantField.WateringInterval) {
                AppIntervalField(
                    value = text,
                    onValueChange = {
                        text = it
                        onInput()
                    },
                    unit = unit,
                    onUnitChange = {
                        unit = it
                        onInput()
                    },
                    label = label,
                    imeAction = ImeAction.Done,
                    errorText = edit.error?.message()
                )
            } else {
                val isNotes = field == PlantField.Notes
                AppTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        onInput()
                    },
                    label = label,
                    singleLine = !isNotes,
                    minLines = if (isNotes) 3 else 1,
                    imeAction = if (isNotes) ImeAction.Default else ImeAction.Done,
                    errorText = edit.error?.message(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { AppButton(text = stringResource(R.string.save), onClick = { onSave(text, unit) }) },
        dismissButton = { AppOutlinedButton(text = stringResource(R.string.cancel), onClick = onDismiss) }
    )
}

@Preview(showBackground = true)
@Composable
private fun EditPlantFieldDialogPreview() {
    FlowerWorldTheme {
        EditPlantFieldDialog(
            plant = TestPlants.first(),
            edit = PlantEdit(PlantField.WateringInterval),
            onSave = { _, _ -> },
            onInput = {},
            onDismiss = {}
        )
    }
}
