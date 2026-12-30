package com.example.flowerworld.ui.labels

import androidx.annotation.StringRes
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Symptom

@get:StringRes
val Symptom.nameRes: Int
    get() = when (this) {
        Symptom.YellowLeaves -> R.string.symptom_yellow_leaves
        Symptom.PaleLeaves -> R.string.symptom_pale_leaves
        Symptom.MottledLeaves -> R.string.symptom_mottled_leaves
        Symptom.DryTips -> R.string.symptom_dry_tips
        Symptom.DistortedLeaves -> R.string.symptom_distorted_leaves
        Symptom.StickyLeaves -> R.string.symptom_sticky_leaves
        Symptom.BrownSpots -> R.string.symptom_brown_spots
        Symptom.BlackSpots -> R.string.symptom_black_spots
        Symptom.YellowSpots -> R.string.symptom_yellow_spots
        Symptom.RedSpots -> R.string.symptom_red_spots
        Symptom.WetSpots -> R.string.symptom_wet_spots
        Symptom.PaleDots -> R.string.symptom_pale_dots
        Symptom.SilveryStreaks -> R.string.symptom_silvery_streaks
        Symptom.WhiteCoating -> R.string.symptom_white_coating
        Symptom.GreyCoating -> R.string.symptom_grey_coating
        Symptom.BlackCoating -> R.string.symptom_black_coating
        Symptom.WhiteClumps -> R.string.symptom_white_clumps
        Symptom.OrangePowder -> R.string.symptom_orange_powder
        Symptom.BrownBumps -> R.string.symptom_brown_bumps
        Symptom.Webbing -> R.string.symptom_webbing
        Symptom.CrawlingInsects -> R.string.symptom_crawling_insects
        Symptom.FlyingInsects -> R.string.symptom_flying_insects
        Symptom.Wilting -> R.string.symptom_wilting
        Symptom.LeafDrop -> R.string.symptom_leaf_drop
        Symptom.BudDrop -> R.string.symptom_bud_drop
        Symptom.StuntedGrowth -> R.string.symptom_stunted_growth
        Symptom.SoftStem -> R.string.symptom_soft_stem
        Symptom.DarkStem -> R.string.symptom_dark_stem
        Symptom.RottenRoots -> R.string.symptom_rotten_roots
        Symptom.RottenFlowers -> R.string.symptom_rotten_flowers
        Symptom.RottenFruit -> R.string.symptom_rotten_fruit
        Symptom.Ulcers -> R.string.symptom_ulcers
        Symptom.Growths -> R.string.symptom_growths
        Symptom.DyingShoots -> R.string.symptom_dying_shoots
        Symptom.BadSmell -> R.string.symptom_bad_smell
    }
