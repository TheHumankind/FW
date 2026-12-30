package com.example.flowerworld.feature.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.ui.components.AppScreen
import com.example.flowerworld.ui.components.AppTopBar
import com.example.flowerworld.ui.labels.capitalized
import com.example.flowerworld.ui.labels.guide
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/** Symptoms, causes and treatment of one [disease]. The texts are fixed resources, so there is no ViewModel. */
@Composable
fun DiseaseScreen(disease: Disease, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    AppScreen(modifier = modifier.navigationBarsPadding()) {
        AppTopBar(title = capitalized(disease.nameRes), onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ListPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            disease.guide?.let {
                DiseaseSection(R.string.disease_symptoms, it.symptoms)
                DiseaseSection(R.string.disease_causes, it.causes)
                DiseaseSection(R.string.disease_treatment, it.treatment)
            }
            Text(stringResource(R.string.disease_guide_note), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DiseaseSection(title: Int, text: Int) = GuideSection(title) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyLarge)
}

@Preview(showBackground = true)
@Composable
private fun DiseaseScreenPreview() {
    FlowerWorldTheme {
        DiseaseScreen(Disease.RootRot, onBackClick = {})
    }
}
