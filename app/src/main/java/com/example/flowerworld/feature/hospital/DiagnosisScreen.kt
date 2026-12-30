package com.example.flowerworld.feature.hospital

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Symptom
import com.example.flowerworld.domain.model.symptoms
import com.example.flowerworld.ui.components.AppScreen
import com.example.flowerworld.ui.components.AppTextField
import com.example.flowerworld.ui.components.AppTopBar
import com.example.flowerworld.ui.labels.capitalized
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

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

    AppScreen(modifier = modifier.navigationBarsPadding().imePadding()) {
        AppTopBar(title = stringResource(R.string.diagnosis_title), onBackClick = onBackClick)
        AppTextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = stringResource(R.string.diagnosis_search),
            imeAction = ImeAction.Search,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ListPadding)
        )
        SymptomChips(
            selected = state.selectedSymptoms,
            suggested = result.symptoms,
            onSelect = onSymptomSelect,
            onRemove = onSymptomRemove
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(result.diseases, key = { it.name }) { disease ->
                DiseaseRow(disease = disease, onClick = { onDiseaseClick(disease) })
                HorizontalDivider(color = MaterialTheme.colorScheme.primaryContainer)
            }
        }
    }
}

/** One scrolling line of symptoms: the selected ones first (tap removes), then the suggestions (tap adds). */
@Composable
private fun SymptomChips(
    selected: Set<Symptom>,
    suggested: List<Symptom>,
    onSelect: (Symptom) -> Unit,
    onRemove: (Symptom) -> Unit
) {
    val listState = rememberLazyListState()
    // show what was just picked and the best suggestions, both are at the start
    LaunchedEffect(selected, suggested) { listState.scrollToItem(0) }
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = Dimens.ListPadding, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(selected.toList(), key = { it.name }) { symptom ->
            SymptomChip(symptom = symptom, selected = true, onClick = { onRemove(symptom) })
        }
        items(suggested, key = { it.name }) { symptom ->
            SymptomChip(symptom = symptom, selected = false, onClick = { onSelect(symptom) })
        }
    }
}

@Composable
private fun SymptomChip(symptom: Symptom, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(stringResource(symptom.nameRes)) },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        } else {
            null
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/** Name of the disease with its symptoms underneath, so the user can compare them with the plant. */
@Composable
private fun DiseaseRow(disease: Disease, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.ListPadding, vertical = 12.dp)
    ) {
        Text(
            text = capitalized(disease.nameRes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (disease.symptoms.isNotEmpty()) {
            Text(
                text = disease.symptoms.map { stringResource(it.nameRes) }.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium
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
