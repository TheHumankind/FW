package com.example.flowerworld.feature.guide

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestSpecies
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.DiseaseSearch
import com.example.flowerworld.domain.model.LightLevel
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.SpeciesFilters
import com.example.flowerworld.domain.model.SpeciesGroup
import com.example.flowerworld.domain.model.symptoms
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.components.AppCenteredMessage
import com.example.flowerworld.ui.components.AppDropdown
import com.example.flowerworld.ui.components.AppFilterChip
import com.example.flowerworld.ui.components.AppFilterControls
import com.example.flowerworld.ui.components.AppLoading
import com.example.flowerworld.ui.components.AppNote
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.components.cardSurface
import com.example.flowerworld.ui.labels.capitalized
import com.example.flowerworld.ui.labels.everyDaysText
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private const val SpeciesTitleKey = "speciesTitle"
private const val DiseasesTitleKey = "diseasesTitle"

/** The bundled catalog of plants and diseases: search by name in any language (diseases also by symptom), filter plants. */
@Composable
fun GuideSearch(
    onSpeciesClick: (PlantSpecies) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    viewModel: SpeciesSearchViewModel = viewModel(factory = SpeciesSearchViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GuideSearchContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onScopeSelect = viewModel::onScopeSelect,
        onGroupSelect = viewModel::onGroupSelect,
        onLightSelect = viewModel::onLightSelect,
        onPetSafeToggle = viewModel::onPetSafeToggle,
        onFiltersReset = viewModel::onFiltersReset,
        onFilterPanelToggle = viewModel::onFilterPanelToggle,
        onSpeciesClick = onSpeciesClick,
        onDiseaseClick = onDiseaseClick,
        bottomPadding = bottomPadding,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuideSearchContent(
    state: SpeciesSearchUiState,
    onQueryChange: (String) -> Unit,
    onScopeSelect: (GuideScope) -> Unit,
    onGroupSelect: (SpeciesGroup?) -> Unit,
    onLightSelect: (LightLevel?) -> Unit,
    onPetSafeToggle: () -> Unit,
    onFiltersReset: () -> Unit,
    onFilterPanelToggle: () -> Unit,
    onSpeciesClick: (PlantSpecies) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    // how much of the end of the list the filters and the footer cover
    var coveredHeight by remember { mutableStateOf(bottomPadding) }
    Column(modifier.fillMaxSize()) {
        AppTextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = stringResource(state.scope.hintRes),
            imeAction = ImeAction.Search,
            // results need the room the keyboard takes
            onImeAction = { focusManager.clearFocus() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Dimens.ListPadding, end = Dimens.ListPadding, top = Dimens.CardRowSpacing)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing),
            modifier = Modifier.padding(horizontal = Dimens.ListPadding)
        ) {
            GuideScope.entries.forEach { scope ->
                AppFilterChip(
                    text = stringResource(scope.nameRes),
                    selected = scope == state.scope,
                    onClick = { onScopeSelect(scope) }
                )
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            GuideResults(state, onSpeciesClick, onDiseaseClick, coveredHeight)
            // the filters are about plants; while the user types, their place belongs to the results
            val hasFilters = state.scope != GuideScope.Diseases && !WindowInsets.isImeVisible
            AppFilterControls(
                title = stringResource(R.string.filters_title),
                isOpen = state.isFilterPanelOpen,
                isActive = state.filters.isNarrowing,
                onToggle = onFilterPanelToggle,
                onReset = onFiltersReset,
                bottomPadding = bottomPadding,
                isEnabled = hasFilters,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { coveredHeight = maxOf(bottomPadding, with(density) { it.height.toDp() }) }
            ) {
                GuideFilters(state.filters, onGroupSelect, onLightSelect, onPetSafeToggle)
            }
        }
    }
}

private val GuideScope.nameRes: Int
    get() = when (this) {
        GuideScope.All -> R.string.guide_scope_all
        GuideScope.Plants -> R.string.footer_plants
        GuideScope.Diseases -> R.string.section_diseases
    }

private val GuideScope.hintRes: Int
    get() = when (this) {
        GuideScope.All -> R.string.guide_search_all
        GuideScope.Plants -> R.string.search_hint
        GuideScope.Diseases -> R.string.diagnosis_search
    }

/** The plants and diseases found in the chosen scope, or a message when there is nothing to show. */
@Composable
private fun GuideResults(
    state: SpeciesSearchUiState,
    onSpeciesClick: (PlantSpecies) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    bottomPadding: Dp
) {
    val found = state.results
    val species = if (state.scope != GuideScope.Diseases && found is SpeciesSearchResults.Success) found.species else emptyList()
    val diseases = if (state.scope != GuideScope.Plants) findDiseases(state.query) else emptyList()
    val messageModifier = Modifier.padding(bottom = bottomPadding)
    when {
        state.scope != GuideScope.Diseases && found !is SpeciesSearchResults.Success -> GuideMessage(found, messageModifier)
        species.isEmpty() && diseases.isEmpty() ->
            AppCenteredMessage(stringResource(R.string.search_empty), messageModifier)
        else -> ResultList(state.scope, species, diseases, onSpeciesClick, onDiseaseClick, bottomPadding)
    }
}

/** Diseases whose name or symptoms match [query] in the language of the app. */
@Composable
private fun findDiseases(query: String): List<Disease> {
    val resources = LocalResources.current
    val search = remember(resources) {
        DiseaseSearch(
            diseaseName = { resources.getString(it.nameRes) },
            symptomName = { resources.getString(it.nameRes) }
        )
    }
    // "unknown disease" is an answer for a sick plant and not a page of the catalog
    return remember(search, query) { search.find(query, emptySet()).diseases - Disease.Unknown }
}

/** What is shown instead of the list while there are no species: loading or an error. */
@Composable
private fun GuideMessage(results: SpeciesSearchResults, modifier: Modifier = Modifier) {
    if (results is SpeciesSearchResults.Error) {
        AppCenteredMessage(stringResource(R.string.guide_error), modifier)
    } else {
        AppLoading(modifier)
    }
}

@Composable
private fun GuideFilters(
    filters: SpeciesFilters,
    onGroupSelect: (SpeciesGroup?) -> Unit,
    onLightSelect: (LightLevel?) -> Unit,
    onPetSafeToggle: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.CardRowSpacing)) {
        AppDropdown(
            items = listOf<SpeciesGroup?>(null) + SpeciesGroup.entries,
            selected = filters.group,
            onSelect = onGroupSelect,
            label = stringResource(R.string.guide_kind),
            itemLabel = { group -> stringResource(group?.nameRes ?: R.string.search_any) },
            modifier = Modifier.fillMaxWidth()
        )
        AppDropdown(
            items = listOf<LightLevel?>(null) + LightLevel.entries,
            selected = filters.light,
            onSelect = onLightSelect,
            label = stringResource(R.string.guide_light),
            itemLabel = { light -> stringResource(light?.nameRes ?: R.string.search_any) },
            modifier = Modifier.fillMaxWidth()
        )
        AppFilterChip(
            text = stringResource(R.string.guide_pet_safe),
            selected = filters.petSafeOnly,
            onClick = onPetSafeToggle
        )
        AppNote(stringResource(R.string.guide_attribution))
    }
}

/** The found plants, then the diseases; each kind has a title when both are there. */
@Composable
private fun ResultList(
    scope: GuideScope,
    species: List<PlantSpecies>,
    diseases: List<Disease>,
    onSpeciesClick: (PlantSpecies) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    bottomPadding: Dp
) {
    val language = appLanguageCode()
    val season = Season.current()
    val showTitles = species.isNotEmpty() && diseases.isNotEmpty()
    // another scope is another list and starts from its top
    val listState = rememberSaveable(scope, saver = LazyListState.Saver) { LazyListState() }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = Dimens.ListPadding,
            end = Dimens.ListPadding,
            top = Dimens.CardRowSpacing,
            bottom = Dimens.ListPadding + bottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.ListItemSpacing),
        modifier = Modifier.fillMaxSize()
    ) {
        if (showTitles) item(key = SpeciesTitleKey) { ResultsTitle(R.string.footer_plants) }
        items(species, key = { it.id }) { item ->
            SpeciesCard(item, language, season, onClick = { onSpeciesClick(item) })
        }
        if (showTitles) item(key = DiseasesTitleKey) { ResultsTitle(R.string.section_diseases) }
        items(diseases, key = { it.name }) { disease ->
            DiseaseCard(disease, onClick = { onDiseaseClick(disease) })
        }
    }
}

@Composable
private fun ResultsTitle(text: Int) = Text(
    text = stringResource(text),
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.Bold,
    modifier = Modifier.semantics { heading() }
)

@Composable
private fun SpeciesCard(species: PlantSpecies, language: String, season: Season, onClick: () -> Unit) {
    val title = species.displayName(language)
    ResultCard(
        icon = Icons.Filled.Eco,
        title = title,
        subtitle = species.name.takeIf { it != title },
        details = listOfNotNull(
            stringResource(species.light.nameRes),
            species.watering.days[season]?.let { everyDaysText(it) }
        ).joinToString(" · "),
        onClick = onClick
    )
}

/** The disease with its symptoms, so the user can compare them with the plant. */
@Composable
private fun DiseaseCard(disease: Disease, onClick: () -> Unit) {
    ResultCard(
        icon = Icons.Filled.LocalHospital,
        title = capitalized(disease.nameRes),
        subtitle = null,
        details = disease.symptoms.map { stringResource(it.nameRes) }.joinToString(" · "),
        onClick = onClick
    )
}

@Composable
private fun ResultCard(icon: ImageVector, title: String, subtitle: String?, details: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Dimens.CardPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GuideSearchContentPreview() {
    FlowerWorldTheme {
        GuideSearchContent(
            state = SpeciesSearchUiState(results = SpeciesSearchResults.Success(listOf(TestSpecies))),
            onQueryChange = {},
            onScopeSelect = {},
            onGroupSelect = {},
            onLightSelect = {},
            onPetSafeToggle = {},
            onFiltersReset = {},
            onFilterPanelToggle = {},
            onSpeciesClick = {},
            onDiseaseClick = {},
            bottomPadding = 0.dp
        )
    }
}
