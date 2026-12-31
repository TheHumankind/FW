package com.example.flowerworld.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private val UnitFieldWidth = 116.dp

/** An interval of time: the number as [value] and the [unit] it is counted in. */
@Composable
fun AppIntervalField(
    value: String,
    onValueChange: (String) -> Unit,
    unit: IntervalUnit,
    onUnitChange: (IntervalUnit) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
    errorText: String? = null
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            keyboardType = KeyboardType.Number,
            imeAction = imeAction,
            errorText = errorText,
            modifier = Modifier.weight(1f)
        )
        AppDropdown(
            items = IntervalUnit.entries,
            selected = unit,
            onSelect = onUnitChange,
            label = null,
            itemLabel = { stringResource(it.nameRes) },
            // the text field starts half a label lower than a field without one
            modifier = Modifier.padding(top = 8.dp).width(UnitFieldWidth)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppIntervalFieldPreview() {
    FlowerWorldTheme {
        AppIntervalField(value = "7", onValueChange = {}, unit = IntervalUnit.Days, onUnitChange = {}, label = "Interval")
    }
}
