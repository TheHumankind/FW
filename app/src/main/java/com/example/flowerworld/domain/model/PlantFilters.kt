package com.example.flowerworld.domain.model

import java.text.Collator

/** The order of the user's plants. */
enum class PlantSort { NextWatering, Title }

/**
 * Narrows and orders the list of the user's plants; null (or a blank [query]) means "any".
 *
 * @property query words to look for in the title and the personal name.
 * @property speciesId id of the plant guide entry the plant is linked to.
 * @property isWatered see [Plant.isFreshlyWatered].
 * @property isToxic see [SpeciesToxicity.isToxic]; plants it is unknown for match neither true nor false.
 */
data class PlantFilters(
    val query: String = "",
    val speciesId: String? = null,
    val isWatered: Boolean? = null,
    val isToxic: Boolean? = null,
    val sort: PlantSort = PlantSort.NextWatering
) {
    /** True when some plants may be hidden. */
    val isNarrowing: Boolean
        get() = query.isNotBlank() || speciesId != null || isWatered != null || isToxic != null

    /** Shows all plants again, in the same order. */
    fun reset(): PlantFilters = PlantFilters(sort = sort)
}

/**
 * The plants that match [filters], in the chosen order.
 *
 * @param species the plant guide entries of the plants by id.
 * @param heading what the cards show; sorting by title follows it, so the list looks sorted.
 * @param collator compares texts the way the language of the app does.
 */
fun List<Plant>.applyFilters(
    filters: PlantFilters,
    species: Map<String, PlantSpecies>,
    heading: PlantHeading,
    nowMillis: Long,
    collator: Collator
): List<Plant> {
    val words = normalizeForSearch(filters.query).split(' ').filter { it.isNotEmpty() }
    val matching = filter { plant ->
        val searchText = normalizeForSearch("${plant.title} ${plant.name}")
        words.all { it in searchText } &&
            (filters.speciesId == null || plant.speciesId == filters.speciesId) &&
            (filters.isWatered == null || plant.isFreshlyWatered(nowMillis) == filters.isWatered) &&
            (filters.isToxic == null || species[plant.speciesId]?.toxicity?.isToxic == filters.isToxic)
    }
    return when (filters.sort) {
        // overdue plants come first
        PlantSort.NextWatering -> matching.sortedBy { it.nextWateringAt }
        PlantSort.Title -> matching.sortedWith(compareBy(collator) { it.headingText(heading) })
    }
}
