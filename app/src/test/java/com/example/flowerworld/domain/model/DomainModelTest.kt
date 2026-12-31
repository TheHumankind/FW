package com.example.flowerworld.domain.model

import com.example.flowerworld.data.fake.TestSpecies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Month
import java.util.concurrent.TimeUnit

class DomainModelTest {
    @Test
    fun parseIntervalHoursConvertsDaysAndHours() {
        assertEquals(72, parseIntervalHours("3", IntervalUnit.Days))
        assertEquals(12, parseIntervalHours(" 12 ", IntervalUnit.Hours))
    }

    @Test
    fun parseIntervalHoursRejectsBadInput() {
        assertNull(parseIntervalHours("", IntervalUnit.Days))
        assertNull(parseIntervalHours("0", IntervalUnit.Days))
        assertNull(parseIntervalHours("-2", IntervalUnit.Hours))
        assertNull(parseIntervalHours("two", IntervalUnit.Days))
        assertNull(parseIntervalHours("999999999999", IntervalUnit.Days))
    }

    @Test
    fun intervalIsShownInDaysOnlyWhenItIsWholeDays() {
        assertEquals(IntervalUnit.Days, IntervalUnit.of(72))
        assertEquals(IntervalUnit.Hours, IntervalUnit.of(36))
    }

    @Test
    fun searchTextHasNoCaseAndNoDiacritics() {
        assertEquals("zolty lisc", normalizeForSearch(" Żółty liść "))
        assertEquals(normalizeForSearch("елка"), normalizeForSearch("Ёлка"))
    }

    @Test
    fun seasonsFollowTheNorthernHemisphere() {
        assertEquals(Season.Winter, Season.of(Month.DECEMBER))
        assertEquals(Season.Winter, Season.of(Month.FEBRUARY))
        assertEquals(Season.Spring, Season.of(Month.MARCH))
        assertEquals(Season.Summer, Season.of(Month.AUGUST))
        assertEquals(Season.Autumn, Season.of(Month.NOVEMBER))
    }

    @Test
    fun timeUntilNextWateringRoundsDaysDownAndHoursUp() {
        val plant = Plant(
            id = "1", title = "t", notes = "", name = "n", wateringIntervalHours = 60, photos = emptyList(),
            lastWateredAt = 0L
        )
        val now = TimeUnit.HOURS.toMillis(10) // 50 hours left

        assertEquals(2, plant.timeUntilNextWatering(now, IntervalUnit.Days)) // 2.08 days
        assertEquals(50, plant.timeUntilNextWatering(now, IntervalUnit.Hours))
        // 50.5 hours left: hours are rounded up
        assertEquals(51, plant.timeUntilNextWatering(now - TimeUnit.MINUTES.toMillis(30), IntervalUnit.Hours))
    }

    @Test
    fun overduePlantHasZeroTimeLeft() {
        val plant = Plant(
            id = "1", title = "t", notes = "", name = "n", wateringIntervalHours = 24, photos = emptyList(),
            lastWateredAt = 0L
        )
        val now = TimeUnit.DAYS.toMillis(5)

        assertTrue(plant.isWateringDue(now))
        assertEquals(0, plant.timeUntilNextWatering(now, IntervalUnit.Days))
    }

    @Test
    fun plantWithoutPersonalNameIsHeadedByItsTitle() {
        val plant = Plant(id = "1", title = "Monstera", notes = "", name = "Bob", wateringIntervalHours = 24, photos = emptyList())

        assertEquals("Bob", plant.headingText(PlantHeading.Name))
        assertEquals("Monstera", plant.headingText(PlantHeading.Title))
        assertEquals("Monstera", plant.copy(name = "").headingText(PlantHeading.Name))
    }

    @Test
    fun suggestedWateringIsTheMiddleOfTheSeasonRange() {
        val watering = TestSpecies.watering.copy(days = mapOf(Season.Summer to 3..7, Season.Autumn to 10..14))

        assertEquals(12, watering.suggestedDays(Season.Autumn))
        assertEquals(5, watering.suggestedDays(Season.Winter)) // not watered in winter: summer is the nearest known
        assertNull(watering.copy(days = emptyMap()).suggestedDays(Season.Spring))
    }

    @Test
    fun speciesShowsLocalizedTextsWhenThereAreAny() {
        assertEquals("Тестовое растение", TestSpecies.displayName("ru"))
        assertEquals("Test plant", TestSpecies.displayName("pl"))
        assertEquals("A made-up plant with large leaves.", TestSpecies.description("pl"))
    }
}
