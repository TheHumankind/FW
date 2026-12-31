package com.example.flowerworld.feature.addplant

import com.example.flowerworld.data.fake.TestSpecies
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.ui.FieldError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AddPlantUiStateTest {
    private val other = TestSpecies.copy(id = "other")

    @Test
    fun `species fills an empty form and clears its errors`() {
        val state = AddPlantUiState(titleError = FieldError.Required, intervalError = FieldError.Required, pickingSpecies = true)
            .withSpecies(TestSpecies, "Monstera", 7)
        assertEquals(TestSpecies.id, state.speciesId)
        assertEquals("Monstera", state.title)
        assertEquals("7", state.wateringInterval)
        assertNull(state.titleError)
        assertNull(state.intervalError)
        assertEquals(false, state.pickingSpecies)
    }

    @Test
    fun `another species replaces what the first one filled in`() {
        val state = AddPlantUiState().withSpecies(TestSpecies, "Monstera", 7).withSpecies(other, "Aloe", 14)
        assertEquals("other", state.speciesId)
        assertEquals("Aloe", state.title)
        assertEquals("14", state.wateringInterval)
    }

    @Test
    fun `what the user typed is kept`() {
        val state = AddPlantUiState(title = "My plant", wateringInterval = "12", intervalUnit = IntervalUnit.Hours)
            .withSpecies(TestSpecies, "Monstera", 12)
            .withSpecies(other, "Aloe", 14)
        assertEquals("My plant", state.title)
        assertEquals("12", state.wateringInterval)
        assertEquals(IntervalUnit.Hours, state.intervalUnit)
    }

    @Test
    fun `species without a recommended interval leaves the field empty`() {
        val state = AddPlantUiState().withSpecies(TestSpecies, "Monstera", 7).withSpecies(other, "Aloe", null)
        assertEquals("", state.wateringInterval)
    }
}
