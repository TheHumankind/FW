package com.example.flowerworld.feature.main

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.data.fake.TestPlants
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantFilters
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.feature.graveyard.GraveyardViewer
import com.example.flowerworld.feature.guide.GuideViewer
import com.example.flowerworld.feature.hospital.HospitalViewer
import com.example.flowerworld.feature.plants.PlantViewer
import com.example.flowerworld.feature.settings.SettingsViewer
import com.example.flowerworld.reminder.ReminderSettings
import com.example.flowerworld.ui.components.AppFooter
import com.example.flowerworld.ui.components.AppGlassScreen
import com.example.flowerworld.ui.components.FooterTab
import com.example.flowerworld.ui.theme.FlowerWorldTheme

@Composable
fun MainScreen(
    onAddPlantClick: () -> Unit,
    onPlantClick: (Plant) -> Unit,
    onSpeciesClick: (PlantSpecies) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    onDiagnosePlant: (Plant) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    if (state.showReminderHint) {
        ReminderHintDialog(
            onBatteryClick = { ReminderSettings.openBatterySettings(context) },
            onAutostartClick = if (ReminderSettings.hasAutostartScreen) {
                { ReminderSettings.openAutostartSettings(context) }
            } else {
                null
            },
            onDismiss = viewModel::onReminderHintDismiss
        )
    }
    MainContent(
        state = state,
        onFooterSelect = viewModel::onFooterSelect,
        onFiltersChange = viewModel::onFiltersChange,
        onFilterPanelToggle = viewModel::onFilterPanelToggle,
        onAddPlantClick = onAddPlantClick,
        onPlantClick = onPlantClick,
        onSpeciesClick = onSpeciesClick,
        onDiseaseClick = onDiseaseClick,
        onDiagnosePlant = onDiagnosePlant,
        onWaterPlant = viewModel::onWaterPlant,
        onPlantRecovered = viewModel::onPlantRecovered,
        onPlantDied = viewModel::onPlantDied,
        onRevivePlant = viewModel::onRevivePlant,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainContent(
    state: MainUiState,
    onFooterSelect: (FooterTab) -> Unit,
    onFiltersChange: (PlantFilters) -> Unit,
    onFilterPanelToggle: () -> Unit,
    onAddPlantClick: () -> Unit,
    onPlantClick: (Plant) -> Unit,
    onSpeciesClick: (PlantSpecies) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    onDiagnosePlant: (Plant) -> Unit,
    onWaterPlant: (Plant) -> Unit,
    onPlantRecovered: (Plant) -> Unit,
    onPlantDied: (Plant) -> Unit,
    onRevivePlant: (Plant) -> Unit,
    modifier: Modifier = Modifier
) {
    AppGlassScreen(
        modifier = modifier.imePadding(),
        bottomBar = {
            // while the user types, the space above the keyboard belongs to the search results
            if (!WindowInsets.isImeVisible) AppFooter(selectedTab = state.selectedTab, onSelect = onFooterSelect)
        }
    ) { bars ->
        val bottomPadding = bars.calculateBottomPadding()
        // a local read takes a moment: an empty space flickers less than a spinner or an "empty list" text
        if (!state.isLoading) when (state.selectedTab) {
            FooterTab.Plants -> PlantViewer(
                plants = state.plants,
                nowMillis = state.nowMillis,
                hasPlants = state.hasPlants,
                filters = state.filters,
                species = state.plantSpecies,
                isFilterPanelOpen = state.isFilterPanelOpen,
                onFiltersChange = onFiltersChange,
                onFilterPanelToggle = onFilterPanelToggle,
                onAddPlantClick = onAddPlantClick,
                onPlantClick = onPlantClick,
                onWaterPlant = onWaterPlant,
                onPlantSick = onDiagnosePlant,
                onPlantDied = onPlantDied,
                timeUnit = state.cardTimeUnit,
                heading = state.cardHeading,
                bottomPadding = bottomPadding,
                modifier = Modifier.statusBarsPadding()
            )
            FooterTab.Hospital -> HospitalViewer(
                sickPlants = state.sickPlants,
                nowMillis = state.nowMillis,
                onPlantClick = onPlantClick,
                onWaterPlant = onWaterPlant,
                onPlantRecovered = onPlantRecovered,
                onChangeDisease = onDiagnosePlant,
                onPlantDied = onPlantDied,
                timeUnit = state.cardTimeUnit,
                heading = state.cardHeading,
                bottomPadding = bottomPadding,
                modifier = Modifier.statusBarsPadding()
            )
            FooterTab.Graveyard -> GraveyardViewer(
                deadPlants = state.deadPlants,
                onPlantClick = onPlantClick,
                onRevivePlant = onRevivePlant,
                heading = state.cardHeading,
                bottomPadding = bottomPadding,
                modifier = Modifier.statusBarsPadding()
            )
            FooterTab.Search -> GuideViewer(
                onSpeciesClick = onSpeciesClick,
                onDiseaseClick = onDiseaseClick,
                bottomPadding = bottomPadding,
                modifier = Modifier.statusBarsPadding()
            )
            FooterTab.Settings -> SettingsViewer(bottomPadding, Modifier.statusBarsPadding())
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainContentPreview() {
    FlowerWorldTheme {
        MainContent(
            state = MainUiState(plants = TestPlants, hasPlants = true, nowMillis = System.currentTimeMillis()),
            onFooterSelect = {},
            onFiltersChange = {},
            onFilterPanelToggle = {},
            onAddPlantClick = {},
            onPlantClick = {},
            onSpeciesClick = {},
            onDiseaseClick = {},
            onDiagnosePlant = {},
            onWaterPlant = {},
            onPlantRecovered = {},
            onPlantDied = {},
            onRevivePlant = {}
        )
    }
}
