package com.example.flowerworld.domain.model

import java.text.Normalizer

private val Diacritics = Regex("\\p{Mn}+")

/** [text] prepared for a forgiving search: lower case, no diacritics, so "zolty" finds "żółty" and "е" finds "ё". */
fun normalizeForSearch(text: String): String =
    // "ł" is a letter of its own and not an "l" with a mark, so the normalizer does not split it
    Normalizer.normalize(text.lowercase().replace('ł', 'l'), Normalizer.Form.NFD).replace(Diacritics, "").trim()
