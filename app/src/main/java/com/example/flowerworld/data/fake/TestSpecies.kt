package com.example.flowerworld.data.fake

import com.example.flowerworld.domain.model.Difficulty
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.FertilizerType
import com.example.flowerworld.domain.model.FloweringKind
import com.example.flowerworld.domain.model.GrowingPlace
import com.example.flowerworld.domain.model.LightLevel
import com.example.flowerworld.domain.model.MonthSpan
import com.example.flowerworld.domain.model.NumberSpan
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.PotStyle
import com.example.flowerworld.domain.model.PruningKind
import com.example.flowerworld.domain.model.RepottingKind
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.SizeCm
import com.example.flowerworld.domain.model.SoilAcidity
import com.example.flowerworld.domain.model.SoilMix
import com.example.flowerworld.domain.model.SpeciesFertilizer
import com.example.flowerworld.domain.model.SpeciesFlowering
import com.example.flowerworld.domain.model.SpeciesGroup
import com.example.flowerworld.domain.model.SpeciesPot
import com.example.flowerworld.domain.model.SpeciesPruning
import com.example.flowerworld.domain.model.SpeciesRepotting
import com.example.flowerworld.domain.model.SpeciesSize
import com.example.flowerworld.domain.model.SpeciesSoil
import com.example.flowerworld.domain.model.SpeciesTemperature
import com.example.flowerworld.domain.model.SpeciesToxicity
import com.example.flowerworld.domain.model.SpeciesWatering
import com.example.flowerworld.domain.model.ToxicCause
import com.example.flowerworld.domain.model.ToxicityLevel
import com.example.flowerworld.domain.model.WateringRule
import java.time.Month

/** A made-up plant guide entry for previews and tests; not real care data. */
val TestSpecies = PlantSpecies(
    id = "test-species",
    name = "Test plant",
    latinNames = listOf("Planta exemplaris"),
    names = mapOf("ru" to "Тестовое растение"),
    descriptions = mapOf("en" to "A made-up plant with large leaves."),
    group = SpeciesGroup.Foliage,
    isHouseplant = true,
    soil = SpeciesSoil(SoilMix.Potting, listOf(SoilAcidity.Acid, SoilAcidity.Neutral), 5.5..7.0),
    watering = SpeciesWatering(
        rule = WateringRule.Top3Cm,
        days = mapOf(Season.Spring to 5..7, Season.Summer to 3..7, Season.Autumn to 7..10),
    ),
    light = LightLevel.Medium,
    sunHours = NumberSpan(0, 1),
    pot = SpeciesPot(GrowingPlace.Pot, diameterCm = NumberSpan(12, 30), style = PotStyle.OneSizeUp),
    diseases = listOf(Disease.RootRot, Disease.LeafSpot),
    fertilizer = SpeciesFertilizer(
        type = FertilizerType.BalancedHalf,
        everyDays = NumberSpan(28, 42),
        months = listOf(MonthSpan(Month.APRIL, Month.SEPTEMBER)),
    ),
    pruning = SpeciesPruning(listOf(PruningKind.DeadParts), listOf(MonthSpan(Month.MARCH, Month.APRIL)), afterFlowering = false),
    repotting = SpeciesRepotting(RepottingKind.Repot, NumberSpan(2, 3), listOf(MonthSpan(Month.MARCH, Month.APRIL))),
    flowering = SpeciesFlowering(FloweringKind.Rare),
    temperature = SpeciesTemperature(optimumC = 16..24, minC = 10, survivesMin = false),
    size = SpeciesSize(SizeCm(70, 100), SizeCm(75, 120), indoorHeightCm = 30),
    toxicity = SpeciesToxicity(
        adults = ToxicityLevel.Mild,
        children = ToxicityLevel.Toxic,
        animals = ToxicityLevel.Dangerous,
        causes = listOf(ToxicCause.Oxalates),
    ),
    difficulty = Difficulty.Easy,
)
