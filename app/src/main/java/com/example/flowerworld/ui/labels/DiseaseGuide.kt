package com.example.flowerworld.ui.labels

import androidx.annotation.StringRes
import com.example.flowerworld.R
import com.example.flowerworld.domain.model.Disease

/** Texts of a disease page. */
data class DiseaseGuide(
    @get:StringRes val symptoms: Int,
    @get:StringRes val causes: Int,
    @get:StringRes val treatment: Int,
)

/** The page of a disease; null when the guide has none yet: only the most common diseases of houseplants have one. */
val Disease.guide: DiseaseGuide?
    get() = when (this) {
        Disease.RootRot -> DiseaseGuide(
            symptoms = R.string.disease_root_rot_symptoms,
            causes = R.string.disease_root_rot_causes,
            treatment = R.string.disease_root_rot_treatment
        )
        Disease.StemRot -> DiseaseGuide(
            symptoms = R.string.disease_stem_rot_symptoms,
            causes = R.string.disease_stem_rot_causes,
            treatment = R.string.disease_stem_rot_treatment
        )
        Disease.CrownRot -> DiseaseGuide(
            symptoms = R.string.disease_crown_rot_symptoms,
            causes = R.string.disease_crown_rot_causes,
            treatment = R.string.disease_crown_rot_treatment
        )
        Disease.BulbRot -> DiseaseGuide(
            symptoms = R.string.disease_bulb_rot_symptoms,
            causes = R.string.disease_bulb_rot_causes,
            treatment = R.string.disease_bulb_rot_treatment
        )
        Disease.SoftRot -> DiseaseGuide(
            symptoms = R.string.disease_soft_rot_symptoms,
            causes = R.string.disease_soft_rot_causes,
            treatment = R.string.disease_soft_rot_treatment
        )
        Disease.LeafSpot -> DiseaseGuide(
            symptoms = R.string.disease_leaf_spot_symptoms,
            causes = R.string.disease_leaf_spot_causes,
            treatment = R.string.disease_leaf_spot_treatment
        )
        Disease.BacterialSpot -> DiseaseGuide(
            symptoms = R.string.disease_bacterial_spot_symptoms,
            causes = R.string.disease_bacterial_spot_causes,
            treatment = R.string.disease_bacterial_spot_treatment
        )
        Disease.Anthracnose -> DiseaseGuide(
            symptoms = R.string.disease_anthracnose_symptoms,
            causes = R.string.disease_anthracnose_causes,
            treatment = R.string.disease_anthracnose_treatment
        )
        Disease.Botrytis -> DiseaseGuide(
            symptoms = R.string.disease_botrytis_symptoms,
            causes = R.string.disease_botrytis_causes,
            treatment = R.string.disease_botrytis_treatment
        )
        Disease.PowderyMildew -> DiseaseGuide(
            symptoms = R.string.disease_powdery_mildew_symptoms,
            causes = R.string.disease_powdery_mildew_causes,
            treatment = R.string.disease_powdery_mildew_treatment
        )
        Disease.Rust -> DiseaseGuide(
            symptoms = R.string.disease_rust_symptoms,
            causes = R.string.disease_rust_causes,
            treatment = R.string.disease_rust_treatment
        )
        Disease.Virus -> DiseaseGuide(
            symptoms = R.string.disease_virus_symptoms,
            causes = R.string.disease_virus_causes,
            treatment = R.string.disease_virus_treatment
        )
        else -> null
    }
