package si.um.feri.plantpalapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import si.um.feri.plantpalapp.ui.navigation.PlantNavHost
import si.um.feri.plantpalapp.ui.navigation.Routes
import si.um.feri.plantpalapp.ui.theme.PlantPalAppTheme
import si.um.feri.plantpalapp.viewmodel.PlantViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PlantPalAppTheme {
                val navController = rememberNavController()
                val viewModel: PlantViewModel = viewModel()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                val showBottomBar = currentRoute == Routes.MY_PLANTS || currentRoute == Routes.ADD_PLANT

                Surface {
                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentRoute == Routes.MY_PLANTS,
                                        onClick = {
                                            navController.navigate(Routes.MY_PLANTS) {
                                                popUpTo(Routes.MY_PLANTS) { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        },
                                        icon = {
                                            Icon(Icons.Default.LocalFlorist, contentDescription = "My Plants")
                                        },
                                        label = { Text("My Plants") }
                                    )

                                    NavigationBarItem(
                                        selected = currentRoute == Routes.ADD_PLANT,
                                        onClick = {
                                            navController.navigate(Routes.ADD_PLANT) {
                                                launchSingleTop = true
                                            }
                                        },
                                        icon = {
                                            Icon(Icons.Default.AddBox, contentDescription = "Add")
                                        },
                                        label = { Text("Add") }
                                    )
                                }
                            }
                        }
                    ) { _paddingValues ->
                        PlantNavHost(
                            navController = navController,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}