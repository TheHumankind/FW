package com.example.flowerworld.feature.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestSpecies
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.components.AppIconButton
import com.example.flowerworld.ui.components.AppLinkButton
import com.example.flowerworld.ui.components.AppMenuItem
import com.example.flowerworld.ui.components.AppSection
import com.example.flowerworld.ui.components.appBorder
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * The kind of plant. Its button opens the page in the guide; the pencil
 * offers to change or remove the link. Without a link there is a button to choose the kind.
 */
@Composable
internal fun SpeciesSection(
    species: PlantSpecies?,
    onSpeciesClick: (speciesId: String) -> Unit,
    onPickClick: () -> Unit,
    onUnlinkClick: () -> Unit
) {
    AppSection(title = stringResource(R.string.plant_type)) {
        if (species == null) {
            AppLinkButton(text = stringResource(R.string.guide_link), onClick = onPickClick, icon = Icons.Filled.Search)
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppLinkButton(
                    text = species.displayName(appLanguageCode()),
                    onClick = { onSpeciesClick(species.id) },
                    icon = Icons.Filled.Eco,
                    modifier = Modifier.weight(1f)
                )
                SpeciesMenuButton(onChangeClick = onPickClick, onUnlinkClick = onUnlinkClick)
            }
        }
    }
}

/** A pencil that opens a menu to change or remove the link to the guide. */
@Composable
private fun SpeciesMenuButton(onChangeClick: () -> Unit, onUnlinkClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        AppIconButton(
            icon = Icons.Filled.Edit,
            contentDescription = stringResource(R.string.edit),
            onClick = { expanded = true },
            size = 48.dp,
            iconSize = 20.dp
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = MaterialTheme.shapes.medium,
            border = appBorder()
        ) {
            AppMenuItem(
                text = stringResource(R.string.guide_change),
                onClick = {
                    expanded = false
                    onChangeClick()
                }
            )
            AppMenuItem(
                text = stringResource(R.string.guide_unlink),
                onClick = {
                    expanded = false
                    onUnlinkClick()
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SpeciesSectionPreview() {
    FlowerWorldTheme {
        SpeciesSection(species = TestSpecies, onSpeciesClick = {}, onPickClick = {}, onUnlinkClick = {})
    }
}
