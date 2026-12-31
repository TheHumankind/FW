package com.example.flowerworld.ui.labels

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.IntervalUnit

/** "3 days" or "5 hours": [count] of this unit. */
@Composable
fun IntervalUnit.countText(count: Int): String = pluralStringResource(
    when (this) {
        IntervalUnit.Days -> R.plurals.days_count
        IntervalUnit.Hours -> R.plurals.hours_count
    },
    count,
    count
)

/** An interval of [hours] in its natural unit, see [IntervalUnit.of]. */
@Composable
fun intervalText(hours: Int): String = IntervalUnit.of(hours).let { it.countText(hours / it.hours) }

/** Plural name of the unit ("Days", "Hours"), for selectors. */
@get:StringRes
val IntervalUnit.nameRes: Int
    get() = when (this) {
        IntervalUnit.Days -> R.string.unit_days
        IntervalUnit.Hours -> R.string.unit_hours
    }
