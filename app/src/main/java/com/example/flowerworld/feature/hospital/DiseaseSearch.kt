package com.example.flowerworld.feature.hospital

import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.DiseaseSymptoms
import com.example.flowerworld.domain.model.Symptom
import java.text.Normalizer

/**
 * What the search shows.
 *
 * @property diseases diseases that fit the query and have all the selected symptoms.
 * @property symptoms symptoms the user can add to narrow the list further.
 */
data class DiseaseSearchResult(val diseases: List<Disease>, val symptoms: List<Symptom>)

/** Searches diseases by localized names of the diseases themselves and of their symptoms. */
class DiseaseSearch(
    diseaseName: (Disease) -> String,
    symptomName: (Symptom) -> String
) {
    private val diseaseWords = DiseaseSymptoms.keys.associateWith { words(diseaseName(it)) }
    private val symptomWords = Symptom.entries.associateWith { words(symptomName(it)) }

    /**
     * Keeps the diseases that have every one of [selected] and match every comma-separated part of
     * [query] by name or by a symptom. [Disease.Unknown] is always offered, as the last one.
     */
    fun find(query: String, selected: Set<Symptom>): DiseaseSearchResult {
        val parts = query.split(',').map(::words).filter { it.isNotEmpty() }
        val withSelected = DiseaseSymptoms.filterValues { it.containsAll(selected) }
        val diseases = withSelected.filter { (disease, symptoms) ->
            parts.all { part ->
                matches(part, diseaseWords.getValue(disease)) ||
                    symptoms.any { matches(part, symptomWords.getValue(it)) }
            }
        }.keys
        val available = withSelected.values.flatten().toSet() - selected
        val symptoms = Symptom.entries.filter { symptom ->
            symptom in available &&
                (parts.isEmpty() || parts.any { matches(it, symptomWords.getValue(symptom)) })
        }
        return DiseaseSearchResult((diseases + Disease.Unknown).toList(), symptoms)
    }

    private fun matches(queryWords: List<String>, textWords: List<String>): Boolean =
        queryWords.all { query -> textWords.any { word -> wordMatches(query, word) } }

    /** True if [word] contains [query] or they differ only in the ending ("желтеют" and "жёлтые"). */
    private fun wordMatches(query: String, word: String): Boolean {
        if (query in word) return true
        val shorter = minOf(query.length, word.length)
        return shorter >= MinStemLength &&
            query.commonPrefixWith(word).length >= maxOf(MinStemLength, shorter - MaxEndingLength)
    }

    private companion object {
        const val MinStemLength = 4
        const val MaxEndingLength = 3

        val Diacritics = Regex("\\p{Mn}+")
        val Separators = Regex("[^\\p{L}\\p{N}]+")

        /** Lowercase words without diacritics, so "zolte" finds "żółte" and "желтые" finds "жёлтые". */
        fun words(text: String): List<String> =
            Normalizer.normalize(text.lowercase().replace('ł', 'l'), Normalizer.Form.NFD)
                .replace(Diacritics, "")
                // an apostrophe is a part of the word: "в'янення"
                .replace("'", "")
                .replace("’", "")
                .split(Separators)
                .filter { it.isNotEmpty() }
    }
}
