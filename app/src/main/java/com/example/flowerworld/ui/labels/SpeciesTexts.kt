package com.example.flowerworld.ui.labels

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.FloweringKind
import com.example.flowerworld.domain.model.MonthSpan
import com.example.flowerworld.domain.model.NumberSpan
import com.example.flowerworld.domain.model.SizeCm
import com.example.flowerworld.domain.model.SoilAcidity
import com.example.flowerworld.domain.model.SpeciesFlowering
import com.example.flowerworld.domain.model.SpeciesSoil
import java.time.Month
import java.time.format.TextStyle

/** "7", "3–7" or, without an upper end, "from 6". */
@Composable
fun NumberSpan.text(): String {
    val max = max
    return when (max) {
        null -> stringResource(R.string.species_from, min.toString())
        min -> min.toString()
        else -> "$min–$max"
    }
}

/** The range inside [unit], e.g. "15–25 cm". */
@Composable
fun NumberSpan.textIn(@StringRes unit: Int): String = stringResource(unit, text())

/** The range inside a sentence whose form depends on its upper end, e.g. "Every 3–7 days". */
@Composable
fun NumberSpan.textIn(@PluralsRes plural: Int, count: Int = max ?: min): String =
    pluralStringResource(plural, count, text())

/** "Every 3–7 days", or "Every 7 days or not at all" when the range starts with 0. */
@Composable
fun everyDaysText(days: IntRange): String {
    val text = NumberSpan(days.first.takeIf { it > 0 } ?: days.last, days.last).textIn(R.plurals.every_n_days, days.last)
    return if (days.first > 0) text else stringResource(R.string.species_or_no_watering, text)
}

/** "March–May, September" in the language of the app; "All year" for twelve months. */
@Composable
fun monthsText(months: List<MonthSpan>): String {
    if (months.any { it.first == Month.JANUARY && it.last == Month.DECEMBER }) return stringResource(R.string.all_year)
    val locale = LocalConfiguration.current.locales[0]
    return months.joinToString { span ->
        listOf(span.first, span.last).distinct().joinToString("–") { it.getDisplayName(TextStyle.FULL_STANDALONE, locale) }
    }
}

@Composable
fun SizeCm.text(): String =
    if (typical == max) stringResource(R.string.species_cm, max.toString())
    else stringResource(R.string.species_size_up_to, typical, max)

@Composable
fun SpeciesFlowering.text(): String = when (kind) {
    FloweringKind.InMonths ->
        monthsText(months).let { if (isIndoors) stringResource(R.string.bloom_indoor, it) else it }
    FloweringKind.Rare -> stringResource(R.string.bloom_rare)
    FloweringKind.Never -> stringResource(R.string.bloom_none)
    FloweringKind.OnceInLife -> stringResource(R.string.bloom_once)
}

/** "acidic–neutral, pH 5.5–7.0" with whatever is known, or null. */
@Composable
fun SpeciesSoil.acidityText(): String? {
    val names = mutableListOf<String>()
    for (value in SoilAcidity.entries) if (value in acidity) names += stringResource(value.nameRes)
    val ph = phRange?.let { "pH ${it.start}–${it.endInclusive}" }
    return listOfNotNull(names.joinToString().ifEmpty { null }, ph).joinToString("; ").ifEmpty { null }
}
