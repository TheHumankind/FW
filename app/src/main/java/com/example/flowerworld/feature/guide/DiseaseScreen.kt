package com.example.flowerworld.feature.guide

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.symptoms
import com.example.flowerworld.ui.components.AppCard
import com.example.flowerworld.ui.components.AppNote
import com.example.flowerworld.ui.components.AppPageScreen
import com.example.flowerworld.ui.components.AppSection
import com.example.flowerworld.ui.labels.capitalized
import com.example.flowerworld.ui.labels.guide
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.FlowerWorldTheme

/**
 * Symptoms, causes and treatment of one [disease], or only its typical symptoms while the guide has no texts about it.
 * The texts are fixed resources, so there is no ViewModel.
 */
@Composable
fun DiseaseScreen(disease: Disease, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    AppPageScreen(title = capitalized(disease.nameRes), onBackClick = onBackClick, modifier = modifier) {
        val guide = disease.guide
        if (guide != null) {
            DiseaseSection(R.string.disease_symptoms, stringResource(guide.symptoms))
            DiseaseSection(R.string.disease_causes, stringResource(guide.causes))
            DiseaseSection(R.string.disease_treatment, stringResource(guide.treatment))
            AppNote(stringResource(R.string.disease_guide_note))
        } else {
            DiseaseSection(R.string.disease_symptoms, disease.symptoms.map { stringResource(it.nameRes) }.joinToString("\n"))
            AppNote(stringResource(R.string.disease_no_guide))
        }
    }
}

@Composable
private fun DiseaseSection(title: Int, text: String) = AppSection(stringResource(title)) {
    AppCard { Text(text, style = MaterialTheme.typography.bodyLarge) }
}

@Preview(showBackground = true)
@Composable
private fun DiseaseScreenPreview() {
    FlowerWorldTheme {
        DiseaseScreen(Disease.RootRot, onBackClick = {})
    }
}
