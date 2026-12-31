package com.example.flowerworld.domain.model

import com.example.flowerworld.data.fake.TestSpecies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator
import java.util.Locale
import java.util.concurrent.TimeUnit

class PlantFiltersTest {
    private val now = TimeUnit.DAYS.toMillis(100)

    private fun plant(id: String, title: String, name: String = "", daysLeft: Int = 5, speciesId: String? = null) = Plant(
        id = id, title = title, notes = "", name = name, wateringIntervalHours = 240, photos = emptyList(),
        lastWateredAt = now - TimeUnit.DAYS.toMillis(10L - daysLeft), speciesId = speciesId
    )

    private fun toxicity(adults: ToxicityLevel?, children: ToxicityLevel?, animals: ToxicityLevel?) =
        SpeciesToxicity(adults, children, animals)

    private val safe = ToxicityLevel.Safe
    private val species = listOf(
        TestSpecies.copy(id = "toxic"),
        TestSpecies.copy(id = "safe", toxicity = toxicity(safe, safe, safe)),
        TestSpecies.copy(id = "unknown", toxicity = toxicity(safe, safe, ToxicityLevel.NotListed))
    ).associateBy { it.id }

    private val plants = listOf(
        plant("a", "Ёлка", name = "Яша", daysLeft = 9, speciesId = "toxic"),
        plant("b", "Żółty kwiat", daysLeft = 2, speciesId = "safe"),
        plant("c", "Жасмин", name = "Боб", daysLeft = -1, speciesId = "unknown"),
        plant("d", "Алоэ", daysLeft = 6)
    )

    private fun ids(filters: PlantFilters, heading: PlantHeading = PlantHeading.Title) =
        plants.applyFilters(filters, species, heading, now, Collator.getInstance(Locale.forLanguageTag("ru")))
            .joinToString("") { it.id }

    @Test
    fun withoutFiltersAllPlantsAreSortedByWatering() {
        assertEquals("cbda", ids(PlantFilters()))
        assertFalse(PlantFilters(sort = PlantSort.Title).isNarrowing)
    }

    @Test
    fun queryLooksInTitleAndNameForgivingly() {
        assertEquals("a", ids(PlantFilters(query = "елка")))
        assertEquals("b", ids(PlantFilters(query = " KWIAT zolty ")))
        assertEquals("c", ids(PlantFilters(query = "боб")))
        assertEquals("", ids(PlantFilters(query = "кактус")))
    }

    @Test
    fun wateredMeansMoreThanHalfOfTheIntervalIsLeft() {
        assertEquals("da", ids(PlantFilters(isWatered = true)))
        assertEquals("cb", ids(PlantFilters(isWatered = false)))
        assertFalse(plant("x", "t", daysLeft = 5).isFreshlyWatered(now))
        assertTrue(plant("x", "t", daysLeft = 5).isFreshlyWatered(now - 1))
    }

    @Test
    fun wateringStateChangesAtTwentyPercentAndWhenOverdue() {
        // the interval is 10 days, so 20% are 2 days
        val plant = plant("x", "t", daysLeft = 2)
        assertEquals(WateringState.Fine, plant.wateringState(now - 1))
        assertEquals(WateringState.Soon, plant.wateringState(now))
        assertEquals(WateringState.Soon, plant.wateringState(plant.nextWateringAt - 1))
        assertEquals(WateringState.Overdue, plant.wateringState(plant.nextWateringAt))
    }

    @Test
    fun toxicityLeavesOutPlantsItIsUnknownFor() {
        assertEquals("a", ids(PlantFilters(isToxic = true)))
        assertEquals("b", ids(PlantFilters(isToxic = false)))
        assertNull(toxicity(null, null, null).isToxic)
        assertEquals(true, toxicity(safe, null, ToxicityLevel.Mild).isToxic)
    }

    @Test
    fun filtersAreCombined() {
        assertEquals("b", ids(PlantFilters(speciesId = "safe")))
        assertEquals("", ids(PlantFilters(speciesId = "safe", isWatered = true)))
    }

    @Test
    fun sortingByTitleFollowsTheHeadingOfTheCards() {
        // "ё" is next to "е", not after "я"
        assertEquals("dac", ids(PlantFilters(sort = PlantSort.Title)).replace("b", ""))
        // Алоэ and Żółty kwiat have no name, so their titles are shown
        assertEquals("dca", ids(PlantFilters(sort = PlantSort.Title), PlantHeading.Name).replace("b", ""))
    }

    @Test
    fun resetKeepsTheOrder() {
        val filters = PlantFilters("q", "safe", isWatered = true, isToxic = false, sort = PlantSort.Title)
        assertTrue(filters.isNarrowing)
        assertEquals(PlantFilters(sort = PlantSort.Title), filters.reset())
    }
}
