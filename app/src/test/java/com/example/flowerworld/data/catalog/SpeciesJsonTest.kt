package com.example.flowerworld.data.catalog

import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Pet
import com.example.flowerworld.domain.model.PlantSpecies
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

    /** ASPCA lists these under a synonym or another common name, so they were once called safe or only mild. */
    @Test
    fun plantsHarmfulToPetsAreNotCalledSafe() {
        listOf("oregano", "portulaca", "lemon", "calamondin", "jade-plant", "lavender", "hostas", "peony", "grapes").forEach {
            val toxicity = byId.getValue(it).toxicity
            assertEquals(it, ToxicityLevel.Toxic, toxicity.animals)
            assertTrue(it, toxicity.harmedPets.containsAll(listOf(Pet.Cats, Pet.Dogs)))
        }
        listOf("mandarin", "pomelo", "kumquat", "makrut-lime", "coleus").forEach {
            assertEquals(it, ToxicityLevel.NotListed, byId.getValue(it).toxicity.animals)
        }
    }

    /** The zones where an annual can be grown say nothing about the frost it survives. */
    @Test
    fun annualsAndSproutsDoNotGetTheHardinessOfTheirZones() {
        assertEquals(-5, byId.getValue("nasturtium").temperature.minC)
        assertEquals(-5, byId.getValue("alyssum").temperature.minC)
        assertNull(byId.getValue("pea-shoots").temperature.minC)
        assertNull(byId.getValue("wheatgrass").temperature.minC)
    }

    /** The user could not tell such plants apart in the search. */
    @Test
    fun differentPlantsHaveDifferentNames() {
        listOf("ru", "uk", "pl", "be").forEach { language ->
            val sameName = species.groupBy({ it.names.getValue(language).lowercase() }, { it.id }).values.filter { it.size > 1 }
            assertEquals(language, emptyList<List<String>>(), sameName)
        }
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
