package com.example.flowerworld.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantHeading
import com.example.flowerworld.ui.components.AppDropdown
import com.example.flowerworld.ui.components.AppListScreen
import com.example.flowerworld.ui.components.AppSection
import com.example.flowerworld.ui.components.AppTimeField
import com.example.flowerworld.ui.labels.flag
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme
import java.time.LocalTime

/** App settings: how the plant cards look, the language, the time of the daily reminder and backups. */
@Composable
fun SettingsViewer(
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onLanguageSelect = viewModel::onLanguageSelect,
        onCardTimeUnitSelect = viewModel::onCardTimeUnitSelect,
        onCardHeadingSelect = viewModel::onCardHeadingSelect,
        onReminderTimeSelect = viewModel::onReminderTimeSelect,
        onBackupFolderPick = viewModel::onBackupFolderPick,
        onAutomaticBackupChange = viewModel::onAutomaticBackupChange,
        onBackUpClick = viewModel::onBackUpClick,
        onRestoreConfirm = viewModel::onRestoreConfirm,
        bottomPadding = bottomPadding,
        modifier = modifier
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onLanguageSelect: (AppLanguage) -> Unit,
    onCardTimeUnitSelect: (IntervalUnit) -> Unit,
    onCardHeadingSelect: (PlantHeading) -> Unit,
    onReminderTimeSelect: (LocalTime) -> Unit,
    onBackupFolderPick: (uri: String, next: AfterFolderPick) -> Unit,
    onAutomaticBackupChange: (Boolean) -> Unit,
    onBackUpClick: () -> Unit,
    onRestoreConfirm: (uri: String) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    AppListScreen(title = stringResource(R.string.settings_header), modifier = modifier) {
        if (state is SettingsUiState.Success) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.ListPadding)
                    .padding(bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)
            ) {
                AppSection(title = stringResource(R.string.settings_cards_section)) {
                    AppDropdown(
                        items = PlantHeading.entries,
                        selected = state.cardHeading,
                        onSelect = onCardHeadingSelect,
                        label = stringResource(R.string.settings_card_heading),
                        itemLabel = { stringResource(it.nameRes) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    AppDropdown(
                        items = IntervalUnit.entries,
                        selected = state.cardTimeUnit,
                        onSelect = onCardTimeUnitSelect,
                        label = stringResource(R.string.settings_card_time_unit),
                        itemLabel = { stringResource(it.nameRes) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                AppSection(title = stringResource(R.string.settings_general_section)) {
                    AppDropdown(
                        items = AppLanguage.entries,
                        selected = state.language,
                        onSelect = onLanguageSelect,
                        label = stringResource(R.string.settings_language),
                        itemLabel = { stringResource(it.nameRes) },
                        itemLeading = { Text(it.flag) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    AppTimeField(
                        time = state.reminderTime,
                        onTimeSelect = onReminderTimeSelect,
                        label = stringResource(R.string.settings_reminder_time),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                BackupSection(
                    backup = state.backup,
                    reminderTime = state.reminderTime,
                    isBusy = state.isBackupBusy,
                    restoreResult = state.restoreResult,
                    onFolderPick = onBackupFolderPick,
                    onAutomaticChange = onAutomaticBackupChange,
                    onBackUpClick = onBackUpClick,
                    onRestoreConfirm = onRestoreConfirm
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview() {
    FlowerWorldTheme {
        SettingsContent(
            state = SettingsUiState.Success(AppLanguage.English, IntervalUnit.Days, PlantHeading.Title, LocalTime.of(9, 0)),
            onLanguageSelect = {},
            onCardTimeUnitSelect = {},
            onCardHeadingSelect = {},
            onReminderTimeSelect = {},
            onBackupFolderPick = { _, _ -> },
            onAutomaticBackupChange = {},
            onBackUpClick = {},
            onRestoreConfirm = {},
            bottomPadding = 0.dp
        )
    }
}
