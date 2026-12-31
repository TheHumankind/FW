package com.example.flowerworld.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.ui.icons.Tombstone
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** Sections the footer switches between, in display order. */
enum class FooterTab(val icon: ImageVector, @param:StringRes val label: Int) {
    Graveyard(Icons.Filled.Tombstone, R.string.graveyard_title),
    Hospital(Icons.Filled.LocalHospital, R.string.hospital_title),
    Plants(Icons.Filled.Eco, R.string.footer_plants),
    Search(Icons.Filled.Search, R.string.search_title),
    Settings(Icons.Filled.Settings, R.string.footer_settings)
}

/** Free space above and below the footer; it is a part of the height of the footer. */
val FooterMargin = 8.dp

private val ButtonSize = 48.dp
private val IconSize = 26.dp
private val SelectedIconSize = 34.dp

/**
 * Glass bottom bar that floats over the content, above the system navigation.
 * The icon buttons switch the tabs; the selected one is larger and has the accent color.
 */
@Composable
fun AppFooter(
    selectedTab: FooterTab,
    onSelect: (FooterTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = Dimens.ListPadding, vertical = FooterMargin)
            .fillMaxWidth()
            .floatingGlass(MaterialTheme.shapes.large)
            .padding(horizontal = Dimens.CardPadding, vertical = 4.dp)
            .height(ButtonSize),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FooterTab.entries.forEach { tab ->
            val iconSize by animateDpAsState(
                targetValue = if (tab == selectedTab) SelectedIconSize else IconSize,
                label = "footerIconSize"
            )
            AppIconButton(
                icon = tab.icon,
                contentDescription = stringResource(tab.label),
                tint = if (tab == selectedTab) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                size = ButtonSize,
                iconSize = iconSize,
                onClick = { onSelect(tab) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppFooterPreview() {
    FlowerWorldTheme {
        AppFooter(selectedTab = FooterTab.Plants, onSelect = {})
    }
}
