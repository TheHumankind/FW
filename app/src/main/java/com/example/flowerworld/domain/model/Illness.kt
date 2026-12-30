package com.example.flowerworld.domain.model

/**
 * State of a plant that is in the hospital.
 *
 * @property since epoch millis when the user marked the plant as sick.
 */
data class Illness(val disease: Disease, val since: Long)
