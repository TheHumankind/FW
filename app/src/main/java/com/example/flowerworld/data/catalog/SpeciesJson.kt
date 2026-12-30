package com.example.flowerworld.data.catalog

import com.example.flowerworld.domain.model.CodedTrait
import com.example.flowerworld.domain.model.MonthSpan
import com.example.flowerworld.domain.model.NumberSpan
import com.example.flowerworld.domain.model.PlantSpecies
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.SizeCm
import com.example.flowerworld.domain.model.SpeciesFertilizer
import com.example.flowerworld.domain.model.SpeciesFlowering
import com.example.flowerworld.domain.model.SpeciesPot
import com.example.flowerworld.domain.model.SpeciesPruning
import com.example.flowerworld.domain.model.SpeciesRepotting
import com.example.flowerworld.domain.model.SpeciesSize
import com.example.flowerworld.domain.model.SpeciesSoil
import com.example.flowerworld.domain.model.SpeciesTemperature
import com.example.flowerworld.domain.model.SpeciesToxicity
import com.example.flowerworld.domain.model.SpeciesWatering
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Month

/** Reads the bundled guide (`plant_db.json`, format: `tools/plant_db/SCHEMA.md`) with the names of `plant_names.json`. */
internal object SpeciesJson {
    /** @throws JSONException when the data is damaged or has a code the app does not know. */
    fun parseAll(guide: String, names: String): List<PlantSpecies> {
        val allNames = JSONObject(names)
        return JSONArray(guide).objects().map { parse(it, allNames.optJSONObject(it.getString("id"))) }
    }

    private fun parse(json: JSONObject, localized: JSONObject?): PlantSpecies {
        // a localized value is "Main name|alias|alias": the main name is shown, the aliases are only searched
        val rawNames = localized?.strings().orEmpty()
        val light = json.getJSONObject("light")
        return PlantSpecies(
            id = json.getString("id"),
            name = json.getString("name"),
            latinNames = json.getJSONArray("latin").strings(),
            names = rawNames.mapValues { it.value.substringBefore('|') },
            aliases = rawNames.values.flatMap { it.split('|').drop(1) },
            descriptions = json.getJSONObject("description").strings(),
            group = json.trait("group"),
            isHouseplant = json.getBoolean("houseplant"),
            soil = json.getJSONObject("soil").let { soil ->
                SpeciesSoil(
                    mix = soil.trait("mix"),
                    acidity = soil.traits("ph"),
                    phRange = soil.optJSONArray("phRange")?.let { it.getDouble(0)..it.getDouble(1) },
                )
            },
            watering = watering(json.getJSONObject("water")),
            light = light.trait("level"),
            sunHours = light.span("sunHours"),
            pot = json.getJSONObject("pot").let { pot ->
                SpeciesPot(
                    place = pot.trait("place"),
                    diameterCm = pot.span("cm"),
                    style = pot.traitOrNull("style"),
                    spacingCm = pot.span("spacingCm"),
                    containerCm = pot.span("containerCm"),
                    containerLitres = pot.span("containerL"),
                )
            },
            diseases = json.traits("diseases"),
            fertilizer = json.getJSONObject("fertilizer").let {
                SpeciesFertilizer(it.trait("type"), it.span("everyDays"), it.span("timesPerYear"), it.months())
            },
            pruning = json.optJSONObject("pruning")?.let {
                SpeciesPruning(it.traits("kinds"), it.months(), it.getBoolean("afterBloom"))
            },
            repotting = json.getJSONObject("repotting").let {
                SpeciesRepotting(it.trait("kind"), it.span("everyYears"), it.months(), it.traitOrNull("note"))
            },
            flowering = json.optJSONObject("bloom")?.let {
                SpeciesFlowering(it.trait("kind"), it.months(), it.getBoolean("indoor"))
            },
            temperature = json.getJSONObject("temperature").let {
                SpeciesTemperature(
                    optimumC = it.getJSONArray("optimum").intRange(),
                    minC = it.intOrNull("min"),
                    survivesMin = it.optString("minKind") == "survives",
                )
            },
            size = json.getJSONObject("size").let {
                SpeciesSize(it.size("height"), it.size("spread"), it.intOrNull("indoorHeight"))
            },
            toxicity = json.getJSONObject("toxicity").let {
                SpeciesToxicity(
                    adults = it.traitOrNull("adults"),
                    children = it.traitOrNull("children"),
                    animals = it.traitOrNull("animals"),
                    harmedPets = it.traits("pets"),
                    causes = it.traits("causes"),
                )
            },
            difficulty = json.trait("difficulty"),
        )
    }

    private fun watering(json: JSONObject) = SpeciesWatering(
        rule = json.trait("rule"),
        days = Season.entries
            .associateWith { json.getJSONArray(it.name.lowercase()).intRange() }
            // 0 means "no watering in this season"
            .filterValues { it.last > 0 },
        forYoungPlantsOnly = json.getBoolean("youngOnly"),
    )

    private inline fun <reified T> traitOf(code: String): T where T : Enum<T>, T : CodedTrait =
        enumValues<T>().firstOrNull { it.code == code }
            ?: throw JSONException("Unknown ${T::class.java.simpleName}: $code")

    private inline fun <reified T> JSONObject.trait(key: String): T where T : Enum<T>, T : CodedTrait =
        traitOf(getString(key))

    private inline fun <reified T> JSONObject.traitOrNull(key: String): T? where T : Enum<T>, T : CodedTrait =
        if (isNull(key)) null else traitOf<T>(getString(key))

    private inline fun <reified T> JSONObject.traits(key: String): List<T> where T : Enum<T>, T : CodedTrait =
        optJSONArray(key)?.strings().orEmpty().map { traitOf<T>(it) }

    private fun JSONObject.intOrNull(key: String): Int? = if (isNull(key)) null else getInt(key)

    private fun JSONObject.span(key: String): NumberSpan? =
        optJSONArray(key)?.let { NumberSpan(it.getInt(0), if (it.isNull(1)) null else it.getInt(1)) }

    private fun JSONObject.size(key: String): SizeCm? = optJSONArray(key)?.let { SizeCm(it.getInt(0), it.getInt(1)) }

    private fun JSONObject.months(): List<MonthSpan> {
        val array = getJSONArray("months")
        return (0 until array.length()).map { i ->
            array.getJSONArray(i).let { MonthSpan(Month.of(it.getInt(0)), Month.of(it.getInt(1))) }
        }
    }

    private fun JSONObject.strings(): Map<String, String> = keys().asSequence().associateWith { getString(it) }

    private fun JSONArray.intRange(): IntRange = getInt(0)..getInt(1)

    private fun JSONArray.strings(): List<String> = (0 until length()).map { getString(it) }

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
}
