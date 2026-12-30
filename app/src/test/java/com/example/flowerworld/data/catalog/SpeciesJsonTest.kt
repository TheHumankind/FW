package com.example.flowerworld.data.catalog

import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Pet
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.ToxicityLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Reads the real bundled guide, so a code or a shape the app does not know fails here and not on a phone. */
class SpeciesJsonTest {
    private val species: List<PlantSpecies> = SpeciesJson.parseAll(asset("plant_db.json"), asset("plant_names.json"))
    private val byId = species.associateBy { it.id }

    @Test
    fun readsEveryPlant() {
        assertEquals(980, species.size)
        assertEquals(980, byId.size)
        species.forEach { plant ->
            assertTrue(plant.id, listOf("en", "ru", "uk", "pl", "be").all { !plant.descriptions[it].isNullOrBlank() })
            assertTrue(plant.id, plant.diseases.isNotEmpty())
            assertTrue(plant.id, plant.temperature.optimumC.let { it.first < it.last })
            assertTrue(plant.id, plant.size.height?.let { it.typical <= it.max } ?: true)
            assertTrue(plant.id, plant.watering.days.values.all { it.first in 0..it.last && it.last > 0 })
        }
    }

    @Test
    fun dormantSeasonHasNoWatering() {
        assertNull(byId.getValue("lilies").watering.days[Season.Winter])
    }

    @Test
    fun deadlyPlantsAreMarkedAsDangerous() {
        assertTrue(byId.getValue("oleander").toxicity.isDangerousForPeople)
        listOf("lilies", "lily-asiatic", "lily-oriental", "lily-tiger", "daylilies").forEach {
            val toxicity = byId.getValue(it).toxicity
            assertTrue(it, toxicity.isDangerousForAnimals)
            assertTrue(it, Pet.Cats in toxicity.harmedPets)
        }
    }

    @Test
    fun aPlantWithoutToxicityDataIsNotCalledSafe() {
        assertNull(byId.getValue("lichen").toxicity.animals)
        assertEquals(ToxicityLevel.NotListed, byId.getValue("string-of-rubies").toxicity.animals)
    }

    /** Words with a second meaning in the sources once gave these plants diseases they do not have. */
    @Test
    fun lookalikeWordsAreNotDiseases() {
        fun plantsWith(disease: Disease) = species.filter { disease in it.diseases }.map { it.id }.toSet()

        assertTrue(species.none { it.isHouseplant && Disease.Mold in it.diseases })
        assertEquals(setOf("amaryllis"), plantsWith(Disease.RedBlotch))
        assertEquals(setOf("lawn-turf"), plantsWith(Disease.BrownPatch))
        assertTrue(plantsWith(Disease.Yellows).none { it in setOf("croton", "coleus", "ixora") })
        assertTrue(Disease.Virus !in byId.getValue("nerve-plant").diseases)
        assertTrue(plantsWith(Disease.LateBlight).none { it in setOf("celery", "lovage") })
    }

    private fun asset(name: String): String = File("src/main/assets/$name").readText()
}
