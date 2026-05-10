package si.um.feri.plantpalapp.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import si.um.feri.plantpalapp.ui.screens.AddPlantScreen
import si.um.feri.plantpalapp.ui.screens.DiagnoseScreen
import si.um.feri.plantpalapp.ui.screens.HomeScreen
import si.um.feri.plantpalapp.ui.screens.PlantDetailScreen
import si.um.feri.plantpalapp.ui.screens.PlantDiseaseScreen
import si.um.feri.plantpalapp.ui.screens.PlantListScreen
import si.um.feri.plantpalapp.viewmodel.PlantViewModel

object Routes {
    const val HOME = "home"
    const val MY_PLANTS = "my_plants"
    const val ADD_PLANT = "add_plant"
    const val DIAGNOSE = "diagnose"
    const val PLANT_DETAIL = "plant_detail"
    const val EDIT_PLANT = "edit_plant"
    const val PLANT_DISEASE = "plant_disease"
}

@Composable
fun PlantNavHost(
    navController: NavHostController,
    viewModel: PlantViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToPlants = {
                    navController.navigate(Routes.MY_PLANTS) {
                        launchSingleTop = true
                    }
                },
                onNavigateToScan = {
                    navController.navigate(Routes.DIAGNOSE) {
                        launchSingleTop = true
                    }
                },
                onPlantClick = { id ->
                    navController.navigate("${Routes.PLANT_DETAIL}/$id")
                },
                onWaterPlant = { plant ->
                    viewModel.waterPlant(plant)
                }
            )
        }

        composable(Routes.MY_PLANTS) {
            PlantListScreen(
                viewModel = viewModel,
                onAddPlantClick = {
                    navController.navigate(Routes.ADD_PLANT)
                },
                onPlantClick = { id ->
                    navController.navigate("${Routes.PLANT_DETAIL}/$id")
                },
                onEditPlantClick = { id ->
                    navController.navigate("${Routes.EDIT_PLANT}/$id")
                },
                onGetStartedClick = {
                    navController.navigate(Routes.DIAGNOSE)
                }
            )
        }

        composable(
            route = "${Routes.ADD_PLANT}?species={species}&imageUri={imageUri}",
            arguments = listOf(
                navArgument("species") {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                },
                navArgument("imageUri") {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val recognizedSpecies = backStackEntry.arguments?.getString("species").orEmpty()
            val imageUri = backStackEntry.arguments?.getString("imageUri").orEmpty()

            AddPlantScreen(
                viewModel = viewModel,
                prefilledSpecies = recognizedSpecies,
                prefilledImageUri = imageUri,
                onPlantSaved = { id ->
                    navController.navigate("${Routes.PLANT_DETAIL}/$id")
                },
                onNavigateToList = {
                    navController.navigate(Routes.MY_PLANTS)
                }
            )
        }

        composable(Routes.DIAGNOSE) {
            DiagnoseScreen(
                onNavigateToPlants = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onConfirmRecognition = { species, imagePath ->
                    val encodedSpecies = Uri.encode(species)
                    val encodedImage = Uri.encode(imagePath ?: "")
                    navController.navigate(
                        "${Routes.ADD_PLANT}?species=$encodedSpecies&imageUri=$encodedImage"
                    ) {
                        popUpTo(Routes.DIAGNOSE)
                    }
                }
            )
        }

        composable(
            route = "${Routes.PLANT_DETAIL}/{plantId}",
            arguments = listOf(
                navArgument("plantId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId") ?: return@composable

            PlantDetailScreen(
                viewModel = viewModel,
                plantId = plantId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onDiagnoseDisease = { id ->
                    navController.navigate("${Routes.PLANT_DISEASE}/$id")
                }
            )
        }

        composable(
            route = "${Routes.EDIT_PLANT}/{plantId}",
            arguments = listOf(
                navArgument("plantId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId") ?: return@composable

            AddPlantScreen(
                viewModel = viewModel,
                plantId = plantId,
                onPlantSaved = { id ->
                    navController.navigate("${Routes.PLANT_DETAIL}/$id") {
                        popUpTo(Routes.MY_PLANTS)
                    }
                },
                onNavigateToList = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${Routes.PLANT_DISEASE}/{plantId}",
            arguments = listOf(
                navArgument("plantId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId") ?: return@composable

            PlantDiseaseScreen(
                plantViewModel = viewModel,
                plantId = plantId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
