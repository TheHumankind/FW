package com.example.flowerworld.feature.plantinfo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestPlants
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Illness
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantPhoto
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.feature.guide.SpeciesPickerDialog
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.components.AppCenteredMessage
import com.example.flowerworld.ui.components.AppIconButton
import com.example.flowerworld.ui.components.AppScreen
import com.example.flowerworld.ui.components.AppTextButton
import com.example.flowerworld.ui.components.LongPressMenuBox
import com.example.flowerworld.ui.components.MenuCardItem
import com.example.flowerworld.ui.components.PhotoPager
import com.example.flowerworld.ui.components.photoPageCount
import com.example.flowerworld.ui.components.rememberPhotoPicker
import com.example.flowerworld.ui.formatDate
import com.example.flowerworld.ui.formatDateTime
import com.example.flowerworld.ui.labels.capitalized
import com.example.flowerworld.ui.labels.everyDaysText
import com.example.flowerworld.ui.labels.guide
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.theme.Dimens
import com.example.flowerworld.ui.theme.FlowerWorldTheme
import java.time.LocalDate

private val PhotoHeight = 240.dp
private val BackButtonSize = 36.dp
private val BackButtonPadding = 16.dp

/**
 * Everything known about one plant, as a column: the latest photo on top, then the details. [onSpeciesClick]
 * gets the id of the plant guide entry the plant is linked to.
 */
@Composable
fun PlantInfoScreen(
    onBackClick: () -> Unit,
    onSpeciesClick: (speciesId: String) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlantInfoViewModel = viewModel(factory = PlantInfoViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pickPhoto = rememberPhotoPicker(viewModel::onPhotoPicked)
    PlantInfoContent(
        state = state,
        onAddPhotoClick = pickPhoto,
        onDeletePhoto = viewModel::onPhotoDelete,
        onBackClick = onBackClick,
        onEditRequest = viewModel::onEditRequest,
        onEditInput = viewModel::onEditInput,
        onEditDismiss = viewModel::onEditDismiss,
        onEditSave = viewModel::onEditSave,
        onSpeciesClick = onSpeciesClick,
        onDiseaseClick = onDiseaseClick,
        onSpeciesPickRequest = viewModel::onSpeciesPickRequest,
        onSpeciesPicked = viewModel::onSpeciesPicked,
        onSpeciesPickDismiss = viewModel::onSpeciesPickDismiss,
        onSpeciesUnlink = viewModel::onSpeciesUnlink,
        onUseRecommendedWatering = viewModel::onUseRecommendedWatering,
        modifier = modifier
    )
}

@Composable
private fun PlantInfoContent(
    state: PlantInfoUiState,
    onAddPhotoClick: () -> Unit,
    onDeletePhoto: (PlantPhoto) -> Unit,
    onBackClick: () -> Unit,
    onEditRequest: (PlantField) -> Unit,
    onEditInput: () -> Unit,
    onEditDismiss: () -> Unit,
    onEditSave: (text: String, unit: IntervalUnit) -> Unit,
    onSpeciesClick: (speciesId: String) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    onSpeciesPickRequest: () -> Unit,
    onSpeciesPicked: (PlantSpecies) -> Unit,
    onSpeciesPickDismiss: () -> Unit,
    onSpeciesUnlink: () -> Unit,
    onUseRecommendedWatering: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppScreen(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (state) {
                PlantInfoUiState.Loading -> Unit
                PlantInfoUiState.Error -> AppCenteredMessage(text = stringResource(R.string.plant_not_found))
                is PlantInfoUiState.Success -> {
                    PlantDetails(
                        plant = state.plant,
                        species = state.species,
                        photoFailed = state.photoFailed,
                        onAddPhotoClick = onAddPhotoClick,
                        onDeletePhoto = onDeletePhoto,
                        onEditRequest = onEditRequest,
                        onSpeciesClick = onSpeciesClick,
                        onDiseaseClick = onDiseaseClick,
                        onSpeciesPickRequest = onSpeciesPickRequest,
                        onSpeciesUnlink = onSpeciesUnlink,
                        onUseRecommendedWatering = onUseRecommendedWatering
                    )
                    if (state.pickingSpecies) {
                        SpeciesPickerDialog(onPicked = onSpeciesPicked, onDismiss = onSpeciesPickDismiss)
                    }
                    state.edit?.let { edit ->
                        EditPlantFieldDialog(
                            plant = state.plant,
                            edit = edit,
                            onSave = onEditSave,
                            onInput = onEditInput,
                            onDismiss = onEditDismiss
                        )
                    }
                }
            }
            // sticky: stays in the bottom-right corner while the details scroll, within thumb reach
            AppIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                onClick = onBackClick,
                size = BackButtonSize,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(BackButtonPadding)
            )
        }
    }
}

@Composable
private fun PlantDetails(
    plant: Plant,
    species: PlantSpecies?,
    photoFailed: Boolean,
    onAddPhotoClick: () -> Unit,
    onDeletePhoto: (PlantPhoto) -> Unit,
    onEditRequest: (PlantField) -> Unit,
    onSpeciesClick: (speciesId: String) -> Unit,
    onDiseaseClick: (Disease) -> Unit,
    onSpeciesPickRequest: () -> Unit,
    onSpeciesUnlink: () -> Unit,
    onUseRecommendedWatering: () -> Unit
) {
    val photos = plant.photosNewestFirst
    val pagerState = rememberPagerState { photoPageCount(photos.size) }
    // a new photo is the newest one: show it
    var lastPhotoCount by remember { mutableIntStateOf(photos.size) }
    LaunchedEffect(photos.size) {
        if (photos.size > lastPhotoCount) pagerState.animateScrollToPage(0)
        lastPhotoCount = photos.size
    }
    var photoToDelete by remember { mutableStateOf<PlantPhoto?>(null) }
    photoToDelete?.let { photo ->
        DeletePhotoDialog(
            onConfirm = {
                photoToDelete = null
                onDeletePhoto(photo)
            },
            onDismiss = { photoToDelete = null }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // a long press on the photos offers to add a photo or to delete the one on screen
        LongPressMenuBox(
            menu = { dismiss ->
                MenuCardItem(
                    text = stringResource(R.string.add_photo),
                    onClick = {
                        dismiss()
                        onAddPhotoClick()
                    }
                )
                photos.getOrNull(pagerState.currentPage)?.let { photo ->
                    MenuCardItem(
                        text = stringResource(R.string.delete_photo),
                        color = MaterialTheme.colorScheme.error,
                        onClick = {
                            dismiss()
                            photoToDelete = photo
                        }
                    )
                }
            }
        ) {
            PhotoPager(
                photoPaths = photos.map { it.path },
                pagerState = pagerState,
                contentDescription = plant.name,
                placeholder = Icons.Filled.Eco,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PhotoHeight)
            )
        }
        if (photoFailed) {
            Text(
                text = stringResource(R.string.error_save_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = Dimens.ScreenHorizontalPadding)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontalPadding)
                // room for the back button that floats over the bottom
                .padding(bottom = BackButtonSize + BackButtonPadding * 2),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            plant.illness?.let { IllnessRows(it, onDiseaseClick) }
            if (species == null) {
                PlantFields(plant, onEditRequest)
                AppTextButton(text = stringResource(R.string.guide_link), onClick = onSpeciesPickRequest)
            } else {
                SpeciesRow(
                    species = species,
                    onClick = { onSpeciesClick(species.id) },
                    onChangeClick = onSpeciesPickRequest,
                    onUnlinkClick = onSpeciesUnlink
                )
                PlantFields(plant, onEditRequest)
                RecommendedWatering(plant, species, onUseRecommendedWatering)
            }
        }
    }
}

/** The plant's own data. A long press on an editable row offers to edit it; the system rows cannot be edited. */
@Composable
private fun PlantFields(plant: Plant, onEditRequest: (PlantField) -> Unit) {
    EditableInfoRow(stringResource(R.string.field_name), plant.name) { onEditRequest(PlantField.Name) }
    EditableInfoRow(stringResource(R.string.field_title), plant.title) { onEditRequest(PlantField.Title) }
    // an empty note still has a row, otherwise there would be nothing to long press to add one
    EditableInfoRow(stringResource(R.string.field_notes), plant.notes.ifBlank { EmptyValue }) {
        onEditRequest(PlantField.Notes)
    }
    EditableInfoRow(
        stringResource(R.string.field_watering_interval),
        wateringIntervalText(plant.wateringIntervalHours)
    ) { onEditRequest(PlantField.WateringInterval) }
    InfoRow(stringResource(R.string.info_last_watered), formatDateTime(plant.lastWateredAt))
    // a dead plant has no next watering, it has a date of death instead
    plant.diedAt
        ?.let { InfoRow(stringResource(R.string.info_died), formatDateTime(it)) }
        ?: InfoRow(stringResource(R.string.info_next_watering), formatDateTime(plant.nextWateringAt))
}

/** The kind of plant: a tap opens its page in the guide, a long press offers to change or remove the link. */
@Composable
private fun SpeciesRow(
    species: PlantSpecies,
    onClick: () -> Unit,
    onChangeClick: () -> Unit,
    onUnlinkClick: () -> Unit
) {
    LongPressMenuBox(
        menu = { dismiss ->
            MenuCardItem(
                text = stringResource(R.string.guide_change),
                onClick = {
                    dismiss()
                    onChangeClick()
                }
            )
            MenuCardItem(
                text = stringResource(R.string.guide_unlink),
                onClick = {
                    dismiss()
                    onUnlinkClick()
                }
            )
        },
        onClick = onClick
    ) {
        LinkInfoRow(stringResource(R.string.plant_type), species.displayName(appLanguageCode()))
    }
}

/** What the plant is or was sick with; a tap on the disease opens its page when the guide has one. */
@Composable
private fun IllnessRows(illness: Illness, onDiseaseClick: (Disease) -> Unit) {
    val label = stringResource(R.string.info_disease)
    val name = capitalized(illness.disease.nameRes)
    if (illness.disease.guide != null) {
        LinkInfoRow(label, name, Modifier.clickable { onDiseaseClick(illness.disease) })
    } else {
        InfoRow(label, name)
    }
    InfoRow(stringResource(R.string.info_sick_since), formatDate(illness.since))
}

/** An [InfoRow] with an arrow that shows that the row opens something. */
@Composable
private fun LinkInfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f)) {
            InfoRow(label, value)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

/** How often the guide says to water in this season, with a button to use it when the plant's interval differs. */
@Composable
private fun RecommendedWatering(plant: Plant, species: PlantSpecies, onUseClick: () -> Unit) {
    val season = Season.of(LocalDate.now().month)
    val recommended = species.watering.days[season]
    val suggested = species.watering.suggestedDays(season)
    InfoRow(
        stringResource(R.string.guide_recommended),
        recommended?.let { everyDaysText(it) } ?: stringResource(R.string.species_no_watering)
    )
    // any interval inside the recommended range is fine; in a season without watering there is nothing to set
    if (recommended != null && suggested != null && !recommended.fits(plant.wateringIntervalHours)) {
        AppTextButton(
            text = stringResource(R.string.guide_use_recommended, pluralStringResource(R.plurals.days_count, suggested, suggested)),
            onClick = onUseClick
        )
    }
}

/** True when an interval of [hours] lies in this range of days. */
private fun IntRange.fits(hours: Int): Boolean = hours in first * HoursInDay..last * HoursInDay

@Composable
private fun DeletePhotoDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_photo_title)) },
        text = { Text(stringResource(R.string.delete_photo_text)) },
        confirmButton = { AppTextButton(text = stringResource(R.string.delete), onClick = onConfirm) },
        dismissButton = { AppTextButton(text = stringResource(R.string.cancel), onClick = onDismiss) }
    )
}

/** An [InfoRow] whose long press opens a small menu with "Edit"; [onEditClick] opens the editor. */
@Composable
private fun EditableInfoRow(label: String, value: String, onEditClick: () -> Unit) {
    LongPressMenuBox(
        menu = { dismiss ->
            MenuCardItem(
                text = stringResource(R.string.edit),
                onClick = {
                    dismiss()
                    onEditClick()
                }
            )
        }
    ) {
        InfoRow(label, value)
    }
}

private const val EmptyValue = "\u2014"

/** A small label with its value underneath. */
@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}


@Preview(showBackground = true)
@Composable
private fun PlantInfoContentPreview() {
    FlowerWorldTheme {
        PlantInfoContent(
            state = PlantInfoUiState.Success(TestPlants.first()),
            onAddPhotoClick = {},
            onDeletePhoto = {},
            onBackClick = {},
            onEditRequest = {},
            onEditInput = {},
            onEditDismiss = {},
            onEditSave = { _, _ -> },
            onSpeciesClick = {},
            onDiseaseClick = {},
            onSpeciesPickRequest = {},
            onSpeciesPicked = {},
            onSpeciesPickDismiss = {},
            onSpeciesUnlink = {},
            onUseRecommendedWatering = {}
        )
    }
}

/** The interval in whole days when it is a multiple of 24 hours, otherwise in hours. */
@Composable
private fun wateringIntervalText(hours: Int): String =
    if (hours % HoursInDay == 0) {
        pluralStringResource(R.plurals.days_count, hours / HoursInDay, hours / HoursInDay)
    } else {
        pluralStringResource(R.plurals.hours_count, hours, hours)
    }

private const val HoursInDay = 24
