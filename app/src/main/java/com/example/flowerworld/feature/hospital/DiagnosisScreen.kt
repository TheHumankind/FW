package com.example.flowerworld.feature.hospital

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.DiseaseSearch
import com.example.flowerworld.domain.model.Symptom
import com.example.flowerworld.domain.model.symptoms
import com.example.flowerworld.ui.components.AppCard
import com.example.flowerworld.ui.components.AppFilterChip
import com.example.flowerworld.ui.components.AppGlassScreen
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.components.AppTopBar
import com.example.flowerworld.ui.labels.capitalized
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

private const val SearchKey = "search"

/** Invisible touch area above and below a chip; it is a part of the gaps around the row of chips. */
private val ChipTouchPadding = 8.dp

/**
 * Full screen search for the disease of a plant, by its name or by symptoms. A tap on a disease
 * marks the plant as sick. Calls [onClose] when that is done or the user leaves.
 */
@Composable
fun DiagnosisScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiagnosisViewModel = viewModel(factory = DiagnosisViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onClose()
    }

    DiagnosisContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onSymptomSelect = viewModel::onSymptomSelect,
        onSymptomRemove = viewModel::onSymptomRemove,
        onDiseaseClick = viewModel::onDiseaseClick,
        onBackClick = onClose,
        modifier = modifier
    )
}

@Composable
private fun DiagnosisContent(
    state: DiagnosisUiState,
    onQueryChange: (String) -> Unit,
    onSymptomSelect: (Symptom) -> Unit,
    onSymptomRemove: (Symptom) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // the search works on translated names, so it lives here and not in the ViewModel
    val resources = LocalResources.current
    val search = remember(resources) {
        DiseaseSearch(
            diseaseName = { resources.getString(it.nameRes) },
            symptomName = { resources.getString(it.nameRes) }
        )
    }
    val result = remember(search, state.query, state.selectedSymptoms) {
        search.find(state.query, state.selectedSymptoms)
    }

    AppGlassScreen(
        modifier = modifier.imePadding(),
        topBar = { AppTopBar(title = stringResource(R.string.diagnosis_title), onBackClick = onBackClick) }
    ) { bars ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = bars.calculateTopPadding() + Dimens.ListPadding,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + Dimens.ListPadding
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.ListItemSpacing),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = SearchKey) {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)) {
                    AppTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        label = stringResource(R.string.diagnosis_search),
                        imeAction = ImeAction.Search,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.ListPadding)
                    )
                    if (state.selectedSymptoms.isNotEmpty() || result.symptoms.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SectionTitleSpacing - ChipTouchPadding)) {
                            SectionTitle(R.string.disease_symptoms)
                            SymptomChips(
                                selected = state.selectedSymptoms,
                                suggested = result.symptoms,
                                onSelect = onSymptomSelect,
                                onRemove = onSymptomRemove,
                                modifier = Modifier.cutBottom(ChipTouchPadding)
                            )
                        }
                    }
                    if (result.diseases.isNotEmpty()) SectionTitle(R.string.section_diseases)
                }
            }
            items(result.diseases, key = { it.name }) { disease ->
                DiseaseCard(disease = disease, onClick = { onDiseaseClick(disease) })
            }
        }
    }
}

/** Reports a height smaller by [size], so what follows moves up over the empty bottom of this element. */
private fun Modifier.cutBottom(size: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, placeable.height - size.roundToPx()) { placeable.place(0, 0) }
}

@Composable
private fun SectionTitle(text: Int) = Text(
    text = stringResource(text),
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.Bold,
    modifier = Modifier.padding(horizontal = Dimens.ListPadding)
)

/** One scrolling line of symptoms: the selected ones first (tap removes), then the suggestions (tap adds). */
@Composable
private fun SymptomChips(
    selected: Set<Symptom>,
    suggested: List<Symptom>,
    onSelect: (Symptom) -> Unit,
    onRemove: (Symptom) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    // show what was just picked and the best suggestions, both are at the start
    LaunchedEffect(selected, suggested) { listState.scrollToItem(0) }
    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Dimens.ListPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(selected.toList(), key = { it.name }) { symptom ->
            AppFilterChip(
                text = stringResource(symptom.nameRes),
                selected = true,
                onClick = { onRemove(symptom) },
                trailingIcon = Icons.Filled.Close
            )
        }
        items(suggested, key = { it.name }) { symptom ->
            AppFilterChip(text = stringResource(symptom.nameRes), selected = false, onClick = { onSelect(symptom) })
        }
    }
}

/** Name of the disease with its symptoms underneath, so the user can compare them with the plant. */
@Composable
private fun DiseaseCard(disease: Disease, onClick: () -> Unit) {
    AppCard(onClick = onClick, modifier = Modifier.padding(horizontal = Dimens.ListPadding), spacing = 4.dp) {
        Text(
            text = capitalized(disease.nameRes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (disease.symptoms.isNotEmpty()) {
            Text(
                text = disease.symptoms.map { stringResource(it.nameRes) }.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DiagnosisContentPreview() {
    FlowerWorldTheme {
        DiagnosisContent(
            state = DiagnosisUiState(selectedSymptoms = setOf(Symptom.StickyLeaves)),
            onQueryChange = {},
            onSymptomSelect = {},
            onSymptomRemove = {},
            onDiseaseClick = {},
            onBackClick = {}
        )
    }
}
