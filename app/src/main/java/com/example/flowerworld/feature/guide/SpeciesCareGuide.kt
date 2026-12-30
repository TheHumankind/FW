package com.example.flowerworld.feature.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flowerworld.R
import com.example.flowerworld.data.fake.TestSpecies
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.MonthSpan
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.SpeciesFertilizer
import com.example.flowerworld.domain.model.SpeciesPot
import com.example.flowerworld.domain.model.SpeciesPruning
import com.example.flowerworld.domain.model.SpeciesRepotting
import com.example.flowerworld.domain.model.SpeciesSize
import com.example.flowerworld.domain.model.SpeciesSoil
import com.example.flowerworld.domain.model.SpeciesTemperature
import com.example.flowerworld.domain.model.SpeciesToxicity
import com.example.flowerworld.domain.model.SpeciesWatering
import com.example.flowerworld.domain.model.ToxicityLevel
import com.example.flowerworld.ui.appLanguageCode
import com.example.flowerworld.ui.components.AppTextButton
import com.example.flowerworld.ui.labels.acidityText
import com.example.flowerworld.ui.labels.everyDaysText
import com.example.flowerworld.ui.labels.guide
import com.example.flowerworld.ui.labels.monthsText
import com.example.flowerworld.ui.labels.nameRes
import com.example.flowerworld.ui.labels.text
import com.example.flowerworld.ui.labels.textIn
import com.example.flowerworld.ui.theme.FlowerWorldTheme
import java.time.LocalDate

/**
 * Everything the plant guide knows about one species, as a column of sections; the current season is in bold.
 * A plant that can kill starts with a warning. [onDiseaseClick] gets a disease that has its own page.
 */
@Composable
fun SpeciesCareGuide(species: PlantSpecies, onDiseaseClick: (Disease) -> Unit, modifier: Modifier = Modifier) {
    val language = appLanguageCode()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        DangerNotice(species.toxicity)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (species.latinNames.isNotEmpty()) {
                Text(
                    text = species.latinNames.joinToString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic
                )
            }
            Text(species.description(language), style = MaterialTheme.typography.bodyLarge)
            if (language != "en" && language !in species.descriptions) {
                Text(stringResource(R.string.species_description_fallback), style = MaterialTheme.typography.bodySmall)
            }
            GuideRow(R.string.species_difficulty, stringResource(species.difficulty.nameRes))
        }
        WateringSection(species.watering)
        GuideSection(R.string.guide_light) {
            GuideRow(R.string.guide_light, stringResource(species.light.nameRes))
            GuideRow(R.string.species_sun_hours, species.sunHours?.textIn(R.string.species_hours_a_day))
        }
        TemperatureSection(species.temperature)
        SoilAndPotSection(species.soil, species.pot)
        FertilizerSection(species.fertilizer)
        PruningSection(species.pruning)
        RepottingSection(species.repotting)
        GuideSection(R.string.species_bloom) { GuideText(species.flowering?.text()) }
        SizeSection(species.size)
        DiseasesSection(species.diseases, onDiseaseClick)
        SafetySection(species.toxicity)
        Text(stringResource(R.string.species_attribution), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun DangerNotice(toxicity: SpeciesToxicity) {
    if (!toxicity.isDangerousForPeople && !toxicity.isDangerousForAnimals) return
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (toxicity.isDangerousForPeople) {
                Text(stringResource(R.string.species_danger_people), fontWeight = FontWeight.Bold)
            }
            if (toxicity.isDangerousForAnimals) {
                Text(stringResource(R.string.species_danger_animals), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WateringSection(watering: SpeciesWatering) {
    val currentSeason = Season.of(LocalDate.now().month)
    GuideSection(R.string.species_watering) {
        GuideRow(R.string.species_watering_how, stringResource(watering.rule.nameRes))
        Season.entries.forEach { season ->
            GuideRow(
                label = season.nameRes,
                value = watering.days[season]?.let { everyDaysText(it) } ?: stringResource(R.string.species_no_watering),
                emphasized = season == currentSeason
            )
        }
        if (watering.forYoungPlantsOnly) {
            Text(stringResource(R.string.species_watering_young), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TemperatureSection(temperature: SpeciesTemperature) {
    GuideSection(R.string.species_optimum) {
        GuideText(stringResource(R.string.species_celsius, "${temperature.optimumC.first}–${temperature.optimumC.last}"))
        GuideRow(
            label = if (temperature.survivesMin) R.string.species_survives else R.string.species_keep_above,
            // a real minus sign, not a hyphen
            value = temperature.minC?.let { stringResource(R.string.species_celsius, it.toString().replace('-', '−')) }
        )
    }
}

@Composable
private fun SoilAndPotSection(soil: SpeciesSoil, pot: SpeciesPot) {
    GuideSection(R.string.species_soil_pot) {
        GuideRow(R.string.species_soil, stringResource(soil.mix.nameRes))
        GuideRow(R.string.species_acidity, soil.acidityText())
        GuideRow(R.string.species_place, stringResource(pot.place.nameRes))
        pot.diameterCm?.let { GuideRow(R.string.species_pot_size, it.textIn(R.string.species_cm)) }
        pot.style?.let { GuideRow(R.string.species_pot_style, stringResource(it.nameRes)) }
        pot.spacingCm?.let { GuideRow(R.string.species_spacing, it.textIn(R.string.species_cm)) }
        pot.containerCm?.let { GuideRow(R.string.species_container_width, it.textIn(R.string.species_cm)) }
        pot.containerLitres?.let { GuideRow(R.string.species_container_volume, it.textIn(R.string.species_litres)) }
    }
}

@Composable
private fun FertilizerSection(fertilizer: SpeciesFertilizer) {
    GuideSection(R.string.species_fertilizer) {
        GuideRow(R.string.species_type, stringResource(fertilizer.type.nameRes))
        fertilizer.everyDays?.let { GuideRow(R.string.species_how_often, it.textIn(R.plurals.every_n_days, it.max ?: it.min)) }
        fertilizer.timesPerYear?.let { GuideRow(R.string.species_how_often, it.textIn(R.plurals.times_a_year, it.max ?: it.min)) }
        MonthsRow(fertilizer.months)
    }
}

@Composable
private fun PruningSection(pruning: SpeciesPruning?) {
    GuideSection(R.string.species_pruning) {
        if (pruning == null) {
            GuideText(null)
        } else {
            GuideText(pruning.kinds.map { stringResource(it.nameRes) }.joinToString(". "))
            MonthsRow(pruning.months)
            if (pruning.afterFlowering) GuideRow(R.string.species_note, stringResource(R.string.species_after_bloom))
        }
    }
}

@Composable
private fun RepottingSection(repotting: SpeciesRepotting) {
    GuideSection(R.string.species_repotting) {
        GuideRow(R.string.species_what_to_do, stringResource(repotting.kind.nameRes))
        repotting.everyYears?.let {
            GuideRow(R.string.species_how_often, if (it.max == 1) stringResource(R.string.every_year) else it.textIn(R.plurals.every_n_years, it.max ?: it.min))
        }
        MonthsRow(repotting.months)
        repotting.note?.let { GuideRow(R.string.species_note, stringResource(it.nameRes)) }
    }
}

@Composable
private fun SizeSection(size: SpeciesSize) {
    GuideSection(R.string.species_size) {
        GuideRow(R.string.species_height, size.height?.text())
        GuideRow(R.string.species_spread, size.spread?.text())
        size.indoorHeightCm?.let {
            GuideRow(R.string.species_indoor_height, stringResource(R.string.species_cm, it.toString()))
        }
    }
}

/** One disease per line; those with a page of their own are links. */
@Composable
private fun DiseasesSection(diseases: List<Disease>, onDiseaseClick: (Disease) -> Unit) {
    GuideSection(R.string.species_diseases) {
        diseases.forEach { disease ->
            val name = capitalized(disease.nameRes)
            if (disease.guide != null) AppTextButton(text = name, onClick = { onDiseaseClick(disease) }) else GuideText(name)
        }
    }
}

@Composable
private fun SafetySection(toxicity: SpeciesToxicity) {
    GuideSection(R.string.species_safety) {
        ToxicityRow(R.string.species_adults, toxicity.adults)
        ToxicityRow(R.string.species_children, toxicity.children)
        ToxicityRow(R.string.species_animals, toxicity.animals)
        if (toxicity.harmedPets.isNotEmpty()) {
            GuideRow(R.string.species_harmful_to, toxicity.harmedPets.map { stringResource(it.nameRes) }.joinToString())
        }
        if (toxicity.causes.isNotEmpty()) {
            GuideRow(R.string.species_poison, namesOf(toxicity.causes.map { it.nameRes }))
        }
    }
}

@Composable
private fun ToxicityRow(label: Int, level: ToxicityLevel?) =
    GuideRow(label, level?.let { stringResource(it.nameRes) })

@Composable
private fun MonthsRow(months: List<MonthSpan>) {
    if (months.isNotEmpty()) GuideRow(R.string.species_months, monthsText(months))
}

/** The names joined with commas, the first one with a capital letter. */
@Composable
private fun namesOf(names: List<Int>): String =
    names.map { stringResource(it) }.joinToString().replaceFirstChar(Char::uppercase)

/** The name as the start of a line: with a capital letter. */
@Composable
internal fun capitalized(name: Int): String = stringResource(name).replaceFirstChar(Char::uppercase)

@Composable
internal fun GuideSection(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}

/** A value that needs no label of its own; null is shown as "No data". */
@Composable
private fun GuideText(value: String?) {
    Text(value ?: stringResource(R.string.no_data), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
}

/** The label on the left, the value on the right; a long value wraps. Null is shown as "No data". */
@Composable
private fun GuideRow(label: Int, value: String?, emphasized: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasized) FontWeight.Bold else null,
            modifier = Modifier.weight(2f)
        )
        Text(
            text = value ?: stringResource(R.string.no_data),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(3f)
        )
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun SpeciesCareGuidePreview() {
    FlowerWorldTheme {
        SpeciesCareGuide(TestSpecies, onDiseaseClick = {})
    }
}
