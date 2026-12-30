package com.example.flowerworld.reminder

import com.example.flowerworld.domain.model.Plant
import java.time.Instant
import java.time.ZoneId

/**
 * What the daily notification reports.
 *
 * @property dueToday plants whose watering falls on the current day (including the hours that already passed).
 * @property overdue plants whose watering was due before the current day started.
 * @property sick plants in the hospital: they need care every day, whether or not they are watered.
 */
data class DailySummary(val dueToday: Int, val overdue: Int, val sick: Int = 0) {
    val needsWatering: Boolean get() = dueToday > 0 || overdue > 0
    val isEmpty: Boolean get() = !needsWatering && sick == 0

    companion object {
        fun of(plants: List<Plant>, nowMillis: Long, zone: ZoneId = ZoneId.systemDefault()): DailySummary {
            val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
            val startOfToday = today.atStartOfDay(zone).toInstant().toEpochMilli()
            val endOfToday = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val overdue = plants.count { it.nextWateringAt < startOfToday }
            val dueToday = plants.count { it.nextWateringAt in startOfToday until endOfToday }
            return DailySummary(dueToday, overdue, sick = plants.count { it.illness != null })
        }
    }
}
