package com.example.flowerworld.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.feature.addplant.AddPlantScreen
import com.example.flowerworld.feature.addplant.AddPlantViewModel
import com.example.flowerworld.feature.guide.DiseaseScreen
import com.example.flowerworld.feature.guide.SpeciesDetailScreen
import com.example.flowerworld.feature.guide.SpeciesDetailViewModel
import com.example.flowerworld.feature.hospital.DiagnosisScreen
import com.example.flowerworld.feature.hospital.DiagnosisViewModel
import com.example.flowerworld.feature.login.LoginScreen
import com.example.flowerworld.feature.main.MainScreen
import com.example.flowerworld.feature.plantinfo.PlantInfoScreen
import com.example.flowerworld.feature.plantinfo.PlantInfoViewModel
import com.example.flowerworld.feature.welcome.WelcomeScreen

/** Routes of the app; each one has its own back stack entry and so its own ViewModels. */
private object Routes {
    const val CanAddArg = "canAdd"
    const val DiseaseArg = "disease"

    const val Welcome = "welcome"
    const val Login = "login"
    const val Main = "main"
    const val AddPlant = "add_plant?title={${AddPlantViewModel.TitleArg}}&interval={${AddPlantViewModel.IntervalArg}}&species={${AddPlantViewModel.SpeciesArg}}"
    const val Species = "species/{${SpeciesDetailViewModel.SpeciesIdArg}}?canAdd={$CanAddArg}"
    const val DiseasePage = "disease/{$DiseaseArg}"
    const val PlantInfo = "plant_info/{${PlantInfoViewModel.PlantIdArg}}"
    const val Diagnosis = "diagnosis/{${DiagnosisViewModel.PlantIdArg}}"

    fun plantInfo(plantId: String) = "plant_info/$plantId"

    /** The choice of a disease for a plant that got sick. */
    fun diagnosis(plantId: String) = "diagnosis/$plantId"

    /** The page of a guide entry; [canAdd] shows the "Add to my plants" button. */
    fun species(id: String, canAdd: Boolean) = "species/$id?canAdd=$canAdd"

    fun disease(disease: Disease) = "disease/${disease.name}"

    /** The add-plant form, optionally with the title and watering interval (days) filled in. */
    fun addPlant(title: String? = null, intervalDays: Int? = null, speciesId: String? = null) =
        "add_plant?title=${Uri.encode(title.orEmpty())}&interval=${intervalDays ?: 0}&species=${Uri.encode(speciesId.orEmpty())}"
}

// TODO: switch back to Routes.Welcome once login and sign up are really used
private const val StartDestination = Routes.Main

private const val FadeOutMillis = 80
private const val FadeInMillis = 160

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = StartDestination,
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        // the old screen is gone before the new one appears, so their buttons never show through each other
        enterTransition = { fadeIn(tween(FadeInMillis, delayMillis = FadeOutMillis)) },
        exitTransition = { fadeOut(tween(FadeOutMillis)) }
    ) {
        composable(Routes.Welcome) {
            WelcomeScreen(
                onLoginClick = { navController.navigate(Routes.Login) },
                // there is no sign up yet: accounts arrive together with the backend
                onSignUpClick = {}
            )
        }
        composable(Routes.Login) {
            // No validation yet: "Confirm" goes straight to the main screen
            LoginScreen(
                onConfirmClick = {
                    navController.navigate(Routes.Main) {
                        // after logging in, "back" leaves the app instead of returning to the welcome screen
                        popUpTo(Routes.Welcome) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Main) {
            MainScreen(
                onAddPlantClick = { navController.navigate(Routes.addPlant()) },
                onSpeciesClick = { species -> navController.navigate(Routes.species(species.id, canAdd = true)) },
                onDiseaseClick = { navController.navigate(Routes.disease(it)) },
                onPlantClick = { plant -> navController.navigate(Routes.plantInfo(plant.id)) },
                onDiagnosePlant = { plant -> navController.navigate(Routes.diagnosis(plant.id)) }
            )
        }
        composable(
            route = Routes.PlantInfo,
            arguments = listOf(navArgument(PlantInfoViewModel.PlantIdArg) { type = NavType.StringType })
        ) {
            PlantInfoScreen(
                onBackClick = { navController.popBackStack() },
                onSpeciesClick = { id -> navController.navigate(Routes.species(id, canAdd = false)) },
                onDiseaseClick = { navController.navigate(Routes.disease(it)) }
            )
        }
        composable(
            route = Routes.Diagnosis,
            arguments = listOf(navArgument(DiagnosisViewModel.PlantIdArg) { type = NavType.StringType })
        ) {
            DiagnosisScreen(onClose = { navController.popBackStack() })
        }
        composable(
            route = Routes.Species,
            arguments = listOf(
                navArgument(SpeciesDetailViewModel.SpeciesIdArg) { type = NavType.StringType },
                navArgument(Routes.CanAddArg) {
                    type = NavType.BoolType
                    defaultValue = true
                }
            )
        ) { entry ->
            val canAdd = entry.arguments?.getBoolean(Routes.CanAddArg) ?: true
            SpeciesDetailScreen(
                onBackClick = { navController.popBackStack() },
                onAddClick = if (canAdd) {
                    { title, days, speciesId -> navController.navigate(Routes.addPlant(title, days, speciesId)) }
                } else {
                    null
                },
                onDiseaseClick = { navController.navigate(Routes.disease(it)) }
            )
        }
        composable(
            route = Routes.DiseasePage,
            arguments = listOf(navArgument(Routes.DiseaseArg) { type = NavType.StringType })
        ) { entry ->
            val name = checkNotNull(entry.arguments?.getString(Routes.DiseaseArg))
            DiseaseScreen(disease = Disease.valueOf(name), onBackClick = { navController.popBackStack() })
        }
        composable(
            route = Routes.AddPlant,
            arguments = listOf(
                navArgument(AddPlantViewModel.TitleArg) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(AddPlantViewModel.IntervalArg) {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument(AddPlantViewModel.SpeciesArg) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) {
            AddPlantScreen(
                onClose = { navController.popBackStack() },
                onSpeciesClick = { id -> navController.navigate(Routes.species(id, canAdd = false)) }
            )
        }
    }
}
