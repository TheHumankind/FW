package com.example.flowerworld.domain.repository

import com.example.flowerworld.domain.model.AppLanguage
import com.example.flowerworld.domain.model.IntervalUnit
import com.example.flowerworld.domain.model.PlantHeading
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalTime

/** User-level settings and one-time flags of the app. */
interface SettingsRepository {
    /** True once the user has seen the hint about battery optimization and autostart. */
    val reminderHintShown: Flow<Boolean>

    /**
     * The language of the app: the user's choice, or the device language until one is chosen.
     * A StateFlow, because it must be known at once, before the first screen is drawn.
     */
    val language: StateFlow<AppLanguage>

    /** What the time left until the next watering is counted in on a plant card. */
    val cardTimeUnit: Flow<IntervalUnit>

    /** Which name of a plant is its heading on the cards. */
    val cardHeading: Flow<PlantHeading>

    /** Local time of day when the daily watering summary notification is shown. */
    val reminderTime: Flow<LocalTime>

    suspend fun markReminderHintShown()

    suspend fun setLanguage(language: AppLanguage)

    suspend fun setCardTimeUnit(unit: IntervalUnit)

    suspend fun setCardHeading(heading: PlantHeading)

    suspend fun setReminderTime(time: LocalTime)
}
