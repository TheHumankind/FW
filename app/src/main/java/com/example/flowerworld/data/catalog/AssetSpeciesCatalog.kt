package com.example.flowerworld.data.catalog

import android.content.Context
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.SpeciesFilters
import com.example.flowerworld.domain.model.ToxicityLevel
import com.example.flowerworld.domain.repository.SpeciesCatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException
import java.text.Normalizer

/**
 * Reads the plant guide from `assets/plant_db.json` (care data) and `assets/plant_names.json`
 * (localized names) once, keeps it in memory and searches it there; about 1000 entries.
 */
class AssetSpeciesCatalog(private val context: Context) : SpeciesCatalogRepository {
    private val loadLock = Mutex()
    private var entries: List<Entry>? = null

    /** A species with the text it is searched by, lower-cased and without accents. */
    private class Entry(val species: PlantSpecies) {
        val searchText: String = normalize(
            (listOf(species.name, species.id.replace('-', ' ')) + species.latinNames + species.names.values + species.aliases)
                .joinToString(" ")
        )
        val nameTexts: List<String> =
            (listOf(species.name) + species.latinNames + species.names.values + species.aliases).map(::normalize)
    }

    override suspend fun search(query: String, filters: SpeciesFilters): List<PlantSpecies> {
        val words = normalize(query).split(' ').filter { it.isNotEmpty() }
        return load()
            .filter { entry ->
                val species = entry.species
                (filters.group == null || species.group == filters.group) &&
                    (filters.light == null || species.light == filters.light) &&
                    (!filters.petSafeOnly || species.toxicity.animals == ToxicityLevel.Safe) &&
                    words.all { it in entry.searchText }
            }
            // houseplants first, then names that start with the query, then A-Z
            .sortedWith(
                compareBy<Entry> { !it.species.isHouseplant }
                    .thenBy { entry -> if (words.isNotEmpty() && entry.nameTexts.any { it.startsWith(words.first()) }) 0 else 1 }
                    .thenBy { it.species.name }
            )
            .map { it.species }
    }

    override suspend fun find(id: String): PlantSpecies? = load().firstOrNull { it.species.id == id }?.species

    private suspend fun load(): List<Entry> = loadLock.withLock {
        entries ?: withContext(Dispatchers.IO) { read() }.also { entries = it }
    }

    private fun read(): List<Entry> = try {
        SpeciesJson.parseAll(readAsset("plant_db.json"), readAsset("plant_names.json")).map(::Entry)
    } catch (e: JSONException) {
        throw IOException("The plant guide is damaged", e)
    }

    private fun readAsset(name: String): String = context.assets.open(name).bufferedReader().use { it.readText() }

    private companion object {
        /** Lower case, accents and diacritics removed (so "ё" matches "е"), for forgiving search. */
        fun normalize(text: String): String =
            Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").trim()
    }
}
