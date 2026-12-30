package com.example.flowerworld.ui.labels

import androidx.annotation.StringRes
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Difficulty
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.FertilizerType
import com.example.flowerworld.domain.model.GrowingPlace
import com.example.flowerworld.domain.model.LightLevel
import com.example.flowerworld.domain.model.Pet
import com.example.flowerworld.domain.model.PotStyle
import com.example.flowerworld.domain.model.PruningKind
import com.example.flowerworld.domain.model.RepottingKind
import com.example.flowerworld.domain.model.RepottingNote
import com.example.flowerworld.domain.model.Season
import com.example.flowerworld.domain.model.SoilAcidity
import com.example.flowerworld.domain.model.SoilMix
import com.example.flowerworld.domain.model.SpeciesGroup
import com.example.flowerworld.domain.model.ToxicCause
import com.example.flowerworld.domain.model.ToxicityLevel
import com.example.flowerworld.domain.model.WateringRule

@get:StringRes
val SpeciesGroup.nameRes: Int
    get() = when (this) {
        SpeciesGroup.Foliage -> R.string.group_foliage
        SpeciesGroup.Succulents -> R.string.group_succulents
        SpeciesGroup.Flowering -> R.string.group_flowering
        SpeciesGroup.Edible -> R.string.group_edible
        SpeciesGroup.Garden -> R.string.group_garden
        SpeciesGroup.Special -> R.string.group_special
    }

@get:StringRes
val Season.nameRes: Int
    get() = when (this) {
        Season.Spring -> R.string.season_spring
        Season.Summer -> R.string.season_summer
        Season.Autumn -> R.string.season_autumn
        Season.Winter -> R.string.season_winter
    }

@get:StringRes
val SoilAcidity.nameRes: Int
    get() = when (this) {
        SoilAcidity.Acid -> R.string.ph_acid
        SoilAcidity.Neutral -> R.string.ph_neutral
        SoilAcidity.Alkaline -> R.string.ph_alkaline
    }

@get:StringRes
val SoilMix.nameRes: Int
    get() = when (this) {
        SoilMix.Loam -> R.string.soil_loam
        SoilMix.Potting -> R.string.soil_potting
        SoilMix.SandyLoam -> R.string.soil_sandy_loam
        SoilMix.Humus -> R.string.soil_humus
        SoilMix.Cactus -> R.string.soil_cactus
        SoilMix.Airy -> R.string.soil_airy
        SoilMix.AcidMix -> R.string.soil_acid_mix
        SoilMix.Epiphyte -> R.string.soil_epiphyte
        SoilMix.Bark -> R.string.soil_bark
        SoilMix.Carnivorous -> R.string.soil_carnivorous
        SoilMix.Sand -> R.string.soil_sand
        SoilMix.Fern -> R.string.soil_fern
        SoilMix.Mount -> R.string.soil_mount
        SoilMix.Violet -> R.string.soil_violet
        SoilMix.Water -> R.string.soil_water
        SoilMix.Bonsai -> R.string.soil_bonsai
        SoilMix.Clay -> R.string.soil_clay
        SoilMix.Jar -> R.string.soil_jar
        SoilMix.Tray -> R.string.soil_tray
        SoilMix.Moss -> R.string.soil_moss
        SoilMix.Rock -> R.string.soil_rock
        SoilMix.Aquarium -> R.string.soil_aquarium
        SoilMix.Pond -> R.string.soil_pond
        SoilMix.Bog -> R.string.soil_bog
        SoilMix.None -> R.string.soil_none
    }

@get:StringRes
val WateringRule.nameRes: Int
    get() = when (this) {
        WateringRule.FullyDry -> R.string.water_rule_fully_dry
        WateringRule.MostlyDry -> R.string.water_rule_mostly_dry
        WateringRule.Top5Cm -> R.string.water_rule_top5_cm
        WateringRule.Top3Cm -> R.string.water_rule_top3_cm
        WateringRule.SurfaceDry -> R.string.water_rule_surface_dry
        WateringRule.EvenlyMoist -> R.string.water_rule_evenly_moist
        WateringRule.AlwaysWet -> R.string.water_rule_always_wet
        WateringRule.InWater -> R.string.water_rule_in_water
        WateringRule.Soak -> R.string.water_rule_soak
        WateringRule.WeeklyRain -> R.string.water_rule_weekly_rain
        WateringRule.DroughtOnly -> R.string.water_rule_drought_only
        WateringRule.Rinse -> R.string.water_rule_rinse
        WateringRule.Flood -> R.string.water_rule_flood
        WateringRule.LeafCup -> R.string.water_rule_leaf_cup
        WateringRule.BarkAlmostDry -> R.string.water_rule_bark_almost_dry
        WateringRule.ChangeWater -> R.string.water_rule_change_water
        WateringRule.NotNeeded -> R.string.water_rule_not_needed
    }

@get:StringRes
val LightLevel.nameRes: Int
    get() = when (this) {
        LightLevel.Low -> R.string.light_low
        LightLevel.Medium -> R.string.light_medium
        LightLevel.Bright -> R.string.light_bright
        LightLevel.Any -> R.string.light_any
        LightLevel.FullSun -> R.string.light_full_sun
        LightLevel.SunOrPartShade -> R.string.light_sun_or_part_shade
        LightLevel.PartShade -> R.string.light_part_shade
        LightLevel.Shade -> R.string.light_shade
    }

@get:StringRes
val GrowingPlace.nameRes: Int
    get() = when (this) {
        GrowingPlace.Pot -> R.string.place_pot
        GrowingPlace.OpenGround -> R.string.place_open_ground
        GrowingPlace.Jar -> R.string.place_jar
        GrowingPlace.Tray -> R.string.place_tray
        GrowingPlace.Aquarium -> R.string.place_aquarium
        GrowingPlace.Pond -> R.string.place_pond
        GrowingPlace.Vase -> R.string.place_vase
        GrowingPlace.Mounted -> R.string.place_mounted
        GrowingPlace.None -> R.string.place_none
    }

@get:StringRes
val PotStyle.nameRes: Int
    get() = when (this) {
        PotStyle.Snug -> R.string.pot_style_snug
        PotStyle.OneSizeUp -> R.string.pot_style_one_size_up
        PotStyle.Heavy -> R.string.pot_style_heavy
        PotStyle.Container -> R.string.pot_style_container
        PotStyle.Shallow -> R.string.pot_style_shallow
        PotStyle.OrMounted -> R.string.pot_style_or_mounted
        PotStyle.Hanging -> R.string.pot_style_hanging
        PotStyle.Deep -> R.string.pot_style_deep
        PotStyle.Vase -> R.string.pot_style_vase
        PotStyle.Basket -> R.string.pot_style_basket
    }

@get:StringRes
val FertilizerType.nameRes: Int
    get() = when (this) {
        FertilizerType.Balanced -> R.string.fert_balanced
        FertilizerType.BalancedHalf -> R.string.fert_balanced_half
        FertilizerType.BalancedQuarter -> R.string.fert_balanced_quarter
        FertilizerType.Cactus -> R.string.fert_cactus
        FertilizerType.Bloom -> R.string.fert_bloom
        FertilizerType.Palm -> R.string.fert_palm
        FertilizerType.Violet -> R.string.fert_violet
        FertilizerType.Bromeliad -> R.string.fert_bromeliad
        FertilizerType.Orchid -> R.string.fert_orchid
        FertilizerType.AcidLoving -> R.string.fert_acid_loving
        FertilizerType.HighPotassium -> R.string.fert_high_potassium
        FertilizerType.SlowRelease -> R.string.fert_slow_release
        FertilizerType.AnyComplete -> R.string.fert_any_complete
        FertilizerType.Citrus -> R.string.fert_citrus
        FertilizerType.Rose -> R.string.fert_rose
        FertilizerType.LowNitrogen -> R.string.fert_low_nitrogen
        FertilizerType.HighNitrogen -> R.string.fert_high_nitrogen
        FertilizerType.Lawn -> R.string.fert_lawn
        FertilizerType.Compost -> R.string.fert_compost
        FertilizerType.None -> R.string.fert_none
        FertilizerType.Bulb -> R.string.fert_bulb
        FertilizerType.RootTabs -> R.string.fert_root_tabs
        FertilizerType.AquariumLiquid -> R.string.fert_aquarium_liquid
        FertilizerType.Insects -> R.string.fert_insects
    }

@get:StringRes
val PruningKind.nameRes: Int
    get() = when (this) {
        PruningKind.SpentFlowers -> R.string.prune_spent_flowers
        PruningKind.DeadParts -> R.string.prune_dead_parts
        PruningKind.Shape -> R.string.prune_shape
        PruningKind.Pinch -> R.string.prune_pinch
        PruningKind.Hard -> R.string.prune_hard
        PruningKind.None -> R.string.prune_none
        PruningKind.Roots -> R.string.prune_roots
        PruningKind.Thin -> R.string.prune_thin
        PruningKind.Suckers -> R.string.prune_suckers
        PruningKind.FruitWood -> R.string.prune_fruit_wood
        PruningKind.ToGround -> R.string.prune_to_ground
        PruningKind.Mow -> R.string.prune_mow
        PruningKind.Harvest -> R.string.prune_harvest
        PruningKind.OldWood -> R.string.prune_old_wood
        PruningKind.Train -> R.string.prune_train
        PruningKind.Runners -> R.string.prune_runners
    }

@get:StringRes
val RepottingKind.nameRes: Int
    get() = when (this) {
        RepottingKind.Repot -> R.string.repot_repot
        RepottingKind.Divide -> R.string.repot_divide
        RepottingKind.Lift -> R.string.repot_lift
        RepottingKind.PlantOnce -> R.string.repot_plant_once
        RepottingKind.Offsets -> R.string.repot_offsets
        RepottingKind.None -> R.string.repot_none
        RepottingKind.Annual -> R.string.repot_annual
        RepottingKind.Sow -> R.string.repot_sow
    }

@get:StringRes
val RepottingNote.nameRes: Int
    get() = when (this) {
        RepottingNote.LiftForWinter -> R.string.repot_note_lift_for_winter
        RepottingNote.SeparateOffsets -> R.string.repot_note_separate_offsets
        RepottingNote.AfterBloom -> R.string.repot_note_after_bloom
        RepottingNote.Dormant -> R.string.repot_note_dormant
        RepottingNote.DislikesMoving -> R.string.repot_note_dislikes_moving
        RepottingNote.AfterFrost -> R.string.repot_note_after_frost
    }

@get:StringRes
val ToxicityLevel.nameRes: Int
    get() = when (this) {
        ToxicityLevel.Safe -> R.string.toxicity_safe
        ToxicityLevel.NotListed -> R.string.toxicity_not_listed
        ToxicityLevel.Mild -> R.string.toxicity_mild
        ToxicityLevel.Toxic -> R.string.toxicity_toxic
        ToxicityLevel.Dangerous -> R.string.toxicity_dangerous
    }

@get:StringRes
val Pet.nameRes: Int
    get() = when (this) {
        Pet.Cats -> R.string.pet_cats
        Pet.Dogs -> R.string.pet_dogs
        Pet.Horses -> R.string.pet_horses
    }

@get:StringRes
val ToxicCause.nameRes: Int
    get() = when (this) {
        ToxicCause.Oxalates -> R.string.cause_oxalates
        ToxicCause.Terpenes -> R.string.cause_terpenes
        ToxicCause.Saponins -> R.string.cause_saponins
        ToxicCause.Cycasin -> R.string.cause_cycasin
        ToxicCause.Alkaloids -> R.string.cause_alkaloids
        ToxicCause.Cyanide -> R.string.cause_cyanide
        ToxicCause.Glycosides -> R.string.cause_glycosides
        ToxicCause.CardiacGlycosides -> R.string.cause_cardiac_glycosides
        ToxicCause.Aloin -> R.string.cause_aloin
        ToxicCause.Lycorine -> R.string.cause_lycorine
        ToxicCause.Phototoxins -> R.string.cause_phototoxins
        ToxicCause.Toxalbumins -> R.string.cause_toxalbumins
        ToxicCause.EssentialOils -> R.string.cause_essential_oils
        ToxicCause.Thujone -> R.string.cause_thujone
        ToxicCause.Grayanotoxins -> R.string.cause_grayanotoxins
        ToxicCause.Taxine -> R.string.cause_taxine
        ToxicCause.Tulipalin -> R.string.cause_tulipalin
        ToxicCause.Lectins -> R.string.cause_lectins
        ToxicCause.Solanine -> R.string.cause_solanine
        ToxicCause.AlliumSulfides -> R.string.cause_allium_sulfides
        ToxicCause.Nicotine -> R.string.cause_nicotine
        ToxicCause.Caffeine -> R.string.cause_caffeine
    }

@get:StringRes
val Difficulty.nameRes: Int
    get() = when (this) {
        Difficulty.Easy -> R.string.difficulty_easy
        Difficulty.Medium -> R.string.difficulty_medium
        Difficulty.Hard -> R.string.difficulty_hard
    }

@get:StringRes
val Disease.nameRes: Int
    get() = when (this) {
        Disease.RootRot -> R.string.disease_root_rot
        Disease.LeafSpot -> R.string.disease_leaf_spot
        Disease.PowderyMildew -> R.string.disease_powdery_mildew
        Disease.Botrytis -> R.string.disease_botrytis
        Disease.Nematodes -> R.string.disease_nematodes
        Disease.StemRot -> R.string.disease_stem_rot
        Disease.SouthernBlight -> R.string.disease_southern_blight
        Disease.Fusarium -> R.string.disease_fusarium
        Disease.BacterialSpot -> R.string.disease_bacterial_spot
        Disease.Mold -> R.string.disease_mold
        Disease.BrownPatch -> R.string.disease_brown_patch
        Disease.SootyMold -> R.string.disease_sooty_mold
        Disease.Rust -> R.string.disease_rust
        Disease.BulbRot -> R.string.disease_bulb_rot
        Disease.Chlorosis -> R.string.disease_chlorosis
        Disease.SoftRot -> R.string.disease_soft_rot
        Disease.Virus -> R.string.disease_virus
        Disease.Anthracnose -> R.string.disease_anthracnose
        Disease.CrownRot -> R.string.disease_crown_rot
        Disease.Yellows -> R.string.disease_yellows
        Disease.Phytophthora -> R.string.disease_phytophthora
        Disease.Smut -> R.string.disease_smut
        Disease.PinkRot -> R.string.disease_pink_rot
        Disease.LeafScorch -> R.string.disease_leaf_scorch
        Disease.Scab -> R.string.disease_scab
        Disease.Canker -> R.string.disease_canker
        Disease.BlackRot -> R.string.disease_black_rot
        Disease.LeafCurl -> R.string.disease_leaf_curl
        Disease.BacterialWilt -> R.string.disease_bacterial_wilt
        Disease.DownyMildew -> R.string.disease_downy_mildew
        Disease.HoneyFungus -> R.string.disease_honey_fungus
        Disease.RingSpot -> R.string.disease_ring_spot
        Disease.Aspergillus -> R.string.disease_aspergillus
        Disease.NeedleCast -> R.string.disease_needle_cast
        Disease.TipBlight -> R.string.disease_tip_blight
        Disease.Verticillium -> R.string.disease_verticillium
        Disease.DutchElm -> R.string.disease_dutch_elm
        Disease.FireBlight -> R.string.disease_fire_blight
        Disease.BrownRot -> R.string.disease_brown_rot
        Disease.TarSpot -> R.string.disease_tar_spot
        Disease.OakWilt -> R.string.disease_oak_wilt
        Disease.BoxBlight -> R.string.disease_box_blight
        Disease.PetalBlight -> R.string.disease_petal_blight
        Disease.Gall -> R.string.disease_gall
        Disease.BlackSpot -> R.string.disease_black_spot
        Disease.Clubroot -> R.string.disease_clubroot
        Disease.LeafBlight -> R.string.disease_leaf_blight
        Disease.DampingOff -> R.string.disease_damping_off
        Disease.RedBlotch -> R.string.disease_red_blotch
        Disease.WhiteMold -> R.string.disease_white_mold
        Disease.ClematisWilt -> R.string.disease_clematis_wilt
        Disease.DollarSpot -> R.string.disease_dollar_spot
        Disease.RedThread -> R.string.disease_red_thread
        Disease.SnowMold -> R.string.disease_snow_mold
        Disease.BlossomEndRot -> R.string.disease_blossom_end_rot
        Disease.Blackleg -> R.string.disease_blackleg
        Disease.EarlyBlight -> R.string.disease_early_blight
        Disease.LateBlight -> R.string.disease_late_blight
        Disease.CommonScab -> R.string.disease_common_scab
        Disease.MummyBerry -> R.string.disease_mummy_berry
        Disease.BlackKnot -> R.string.disease_black_knot
        Disease.NoneSerious -> R.string.disease_none_serious
        Disease.CitrusGreening -> R.string.disease_citrus_greening
        Disease.ChestnutBlight -> R.string.disease_chestnut_blight
        Disease.RiceBlast -> R.string.disease_rice_blast
        Disease.FoodPathogens -> R.string.disease_food_pathogens
        Disease.Pollution -> R.string.disease_pollution
        Disease.SpiderMites -> R.string.disease_spider_mites
        Disease.Aphids -> R.string.disease_aphids
        Disease.Mealybugs -> R.string.disease_mealybugs
        Disease.ScaleInsects -> R.string.disease_scale_insects
        Disease.Thrips -> R.string.disease_thrips
        Disease.Whiteflies -> R.string.disease_whiteflies
        Disease.FungusGnats -> R.string.disease_fungus_gnats
        Disease.Unknown -> R.string.disease_unknown
    }
