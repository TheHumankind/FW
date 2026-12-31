package com.example.flowerworld.domain.model

import java.time.Month
import kotlin.math.roundToInt

/**
 * A kind of plant from the bundled guide, with its care data (not a plant the user owns).
 *
 * [names] holds the localized names by language code (`ru`, `uk`, `pl`, `be`), possibly missing; [aliases] are
 * other names people search by (not shown); [descriptions] are by language code and always have `en`.
 * A null value means that no source gives it: the screens say "No data" and never guess.
 *
 * @property sunHours hours of direct sun a day.
 * @property diseases the most common first.
 */
data class PlantSpecies(
    val id: String,
    val name: String,
    val latinNames: List<String> = emptyList(),
    val names: Map<String, String> = emptyMap(),
    val aliases: List<String> = emptyList(),
    val descriptions: Map<String, String> = emptyMap(),
    val group: SpeciesGroup,
    val isHouseplant: Boolean,
    val soil: SpeciesSoil,
    val watering: SpeciesWatering,
    val light: LightLevel,
    val sunHours: NumberSpan?,
    val pot: SpeciesPot,
    val diseases: List<Disease>,
    val fertilizer: SpeciesFertilizer,
    val pruning: SpeciesPruning?,
    val repotting: SpeciesRepotting,
    val flowering: SpeciesFlowering?,
    val temperature: SpeciesTemperature,
    val size: SpeciesSize,
    val toxicity: SpeciesToxicity,
    val difficulty: Difficulty
) {
    /** The name in [languageCode] when the guide has one, otherwise the English name. */
    fun displayName(languageCode: String): String = names[languageCode] ?: name

    /** The description in [languageCode] when the guide has one, otherwise the English one. */
    fun description(languageCode: String): String = descriptions[languageCode] ?: descriptions["en"].orEmpty()
}

/** From [min] to [max]; a null [max] means "[min] or more". */
data class NumberSpan(val min: Int, val max: Int?)

/** Months from [first] to [last], both included; it may run over the new year. */
data class MonthSpan(val first: Month, val last: Month)

/** @property acidity accepted reactions; empty when unknown or when [phRange] says it in numbers. */
data class SpeciesSoil(
    val mix: SoilMix,
    val acidity: List<SoilAcidity>,
    val phRange: ClosedFloatingPointRange<Double>?
)

/**
 * @property days days between waterings per season; a season without an entry needs no watering, a range that
 * starts with 0 means that watering may be skipped (e.g. plants that stand in water).
 * @property forYoungPlantsOnly established plants are watered only in a drought.
 */
data class SpeciesWatering(
    val rule: WateringRule,
    val days: Map<Season, IntRange>,
    val forYoungPlantsOnly: Boolean = false
) {
    /**
     * One interval in days to start with: the middle of this [season]'s range, or of the nearest known one when
     * the plant is not watered in this season; null when it is never watered.
     */
    fun suggestedDays(season: Season): Int? =
        (days[season] ?: FallbackSeasons.firstNotNullOfOrNull { days[it] })
            ?.let { if (it.first == 0) it.last else ((it.first + it.last) / 2.0).roundToInt() }

    private companion object {
        val FallbackSeasons = listOf(Season.Summer, Season.Spring, Season.Autumn, Season.Winter)
    }
}

/** Pots have a [diameterCm] and a [style]; plants of the open ground a spacing and the smallest container. */
data class SpeciesPot(
    val place: GrowingPlace,
    val diameterCm: NumberSpan? = null,
    val style: PotStyle? = null,
    val spacingCm: NumberSpan? = null,
    val containerCm: NumberSpan? = null,
    val containerLitres: NumberSpan? = null
)

/** Either [everyDays] or [timesPerYear] is set, or none when there is nothing to schedule. */
data class SpeciesFertilizer(
    val type: FertilizerType,
    val everyDays: NumberSpan? = null,
    val timesPerYear: NumberSpan? = null,
    val months: List<MonthSpan> = emptyList()
)

data class SpeciesPruning(
    val kinds: List<PruningKind>,
    val months: List<MonthSpan>,
    val afterFlowering: Boolean
)

data class SpeciesRepotting(
    val kind: RepottingKind,
    val everyYears: NumberSpan? = null,
    val months: List<MonthSpan> = emptyList(),
    val note: RepottingNote? = null
)

data class SpeciesFlowering(
    val kind: FloweringKind,
    val months: List<MonthSpan> = emptyList(),
    val isIndoors: Boolean = false
)

/** @property survivesMin true when [minC] is the frost the plant survives, false when it must be kept above it. */
data class SpeciesTemperature(val optimumC: IntRange, val minC: Int?, val survivesMin: Boolean)

/** A usual size and the largest one, in cm. */
data class SizeCm(val typical: Int, val max: Int)

data class SpeciesSize(val height: SizeCm?, val spread: SizeCm?, val indoorHeightCm: Int?)

/** @property harmedPets animals the sources name; empty when they name none. */
data class SpeciesToxicity(
    val adults: ToxicityLevel?,
    val children: ToxicityLevel?,
    val animals: ToxicityLevel?,
    val harmedPets: List<Pet> = emptyList(),
    val causes: List<ToxicCause> = emptyList()
) {
    val isDangerousForPeople: Boolean get() = adults == ToxicityLevel.Dangerous || children == ToxicityLevel.Dangerous
    val isDangerousForAnimals: Boolean get() = animals == ToxicityLevel.Dangerous

    /**
     * True when the species harms people or animals at least mildly, false when it is known to be safe for all of them,
     * null when the sources are not enough to tell.
     */
    val isToxic: Boolean?
        get() {
            val levels = listOf(adults, children, animals)
            return when {
                levels.any { it != null && it >= ToxicityLevel.Mild } -> true
                levels.all { it == ToxicityLevel.Safe } -> false
                else -> null
            }
        }
}

/** Narrows a catalog search; null / false means "any". */
data class SpeciesFilters(
    val group: SpeciesGroup? = null,
    val light: LightLevel? = null,
    val petSafeOnly: Boolean = false
) {
    /** True when some species may be hidden. */
    val isNarrowing: Boolean get() = this != SpeciesFilters()
}
