package com.example.flowerworld.domain.model

import java.time.Clock
import java.time.LocalDate
import java.time.Month

/** Seasons of the northern hemisphere, which the care data is written for. */
enum class Season {
    Spring, Summer, Autumn, Winter;

    companion object {
        /** The season of today's date on [clock]. */
        fun current(clock: Clock = Clock.systemDefaultZone()): Season = of(LocalDate.now(clock).month)

        fun of(month: Month): Season = when (month) {
            Month.MARCH, Month.APRIL, Month.MAY -> Spring
            Month.JUNE, Month.JULY, Month.AUGUST -> Summer
            Month.SEPTEMBER, Month.OCTOBER, Month.NOVEMBER -> Autumn
            else -> Winter
        }
    }
}
