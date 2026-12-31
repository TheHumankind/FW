package com.example.flowerworld.ui.labels

import androidx.annotation.StringRes
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.PlantSort

@get:StringRes
val PlantSort.nameRes: Int
    get() = when (this) {
        PlantSort.NextWatering -> R.string.sort_next_watering
        PlantSort.Title -> R.string.sort_title
    }
