package com.example.flowerworld.feature.hospital

import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.DiseaseSymptoms
import com.example.flowerworld.domain.model.Symptom
import com.example.flowerworld.domain.model.symptoms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiseaseSearchTest {
    private val search = DiseaseSearch(
        diseaseName = { if (it == Disease.Rust) "Ржавчина" else it.name },
        symptomName = {
            when (it) {
                Symptom.YellowLeaves -> "Жёлтые листья"
                Symptom.StickyLeaves -> "Липкие листья"
                Symptom.YellowSpots -> "Żółte plamy"
                else -> it.name
            }
        }
    )

    @Test
    fun everyRealDiseaseHasSymptoms() {
        val notAnIllness = setOf(
            Disease.NoneSerious, Disease.FoodPathogens, Disease.Pollution, Disease.Unknown
        )
        assertEquals(Disease.entries.toSet() - notAnIllness, DiseaseSymptoms.keys)
        assertTrue(DiseaseSymptoms.values.none { it.isEmpty() })
    }

    @Test
    fun emptyQueryShowsEverything() {
        val result = search.find("", emptySet())
        assertEquals(DiseaseSymptoms.keys + Disease.Unknown, result.diseases.toSet())
        assertEquals(Symptom.entries, result.symptoms)
    }

    @Test
    fun findsDiseaseByName() {
        assertEquals(listOf(Disease.Rust, Disease.Unknown), search.find("ржав", emptySet()).diseases)
    }

    @Test
    fun typedSymptomLeavesOnlyDiseasesThatHaveIt() {
        val expected = DiseaseSymptoms.keys.filter { Symptom.YellowLeaves in it.symptoms } + Disease.Unknown
        // other word order, no "ё", another ending
        assertEquals(expected, search.find("листья желтеют", emptySet()).diseases)
    }

    @Test
    fun ignoresPolishDiacritics() {
        assertTrue(Disease.Rust in search.find("zolte", emptySet()).diseases)
    }

    @Test
    fun allSelectedAndTypedSymptomsAreRequired() {
        val expected = DiseaseSymptoms.keys.filter {
            it.symptoms.containsAll(setOf(Symptom.YellowLeaves, Symptom.StickyLeaves))
        } + Disease.Unknown
        assertEquals(expected, search.find("", setOf(Symptom.YellowLeaves, Symptom.StickyLeaves)).diseases)
        assertEquals(expected, search.find("липкие", setOf(Symptom.YellowLeaves)).diseases)
        assertEquals(expected, search.find("желтые, липкие", emptySet()).diseases)
    }

    @Test
    fun suggestsOnlySymptomsThatKeepSomeDisease() {
        val symptoms = search.find("", setOf(Symptom.Webbing)).symptoms
        assertTrue(Symptom.PaleDots in symptoms)
        assertFalse(Symptom.Webbing in symptoms)
        assertFalse(Symptom.StickyLeaves in symptoms)
    }

    @Test
    fun unknownDiseaseIsOfferedWhenNothingMatches() {
        assertEquals(listOf(Disease.Unknown), search.find("qwerty", emptySet()).diseases)
    }
}
