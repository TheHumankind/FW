package com.example.flowerworld.feature.guide

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.ui.components.AppListScreen

/**
 * Footer tab with the bundled catalog of plants and their diseases (works offline).
 * [onSpeciesClick] and [onDiseaseClick] get the entry the user picked; the last [bottomPadding] of the space is under the footer.
 *
 * The online catalog search ([OnlineSearch], Trefle) is built and kept, but not shown for now: the
 * guide fits the app better. To bring it back, show [OnlineSearch] again next to [GuideSearch].
 */
@Composable
fun GuideViewer(
    onSpeciesClick: (PlantSpecies) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    AppListScreen(title = stringResource(R.string.search_title), modifier = modifier) {
        GuideSearch(onSpeciesClick = onSpeciesClick, onDiseaseClick = onDiseaseClick, bottomPadding = bottomPadding)
    }
}
