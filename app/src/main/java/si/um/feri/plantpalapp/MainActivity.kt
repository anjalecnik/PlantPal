package si.um.feri.plantpalapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PlantPalAppTheme {
                val navController = rememberNavController()
                val plantViewModel: PlantViewModel = viewModel()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                Surface {
                    Scaffold(
                        bottomBar = {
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
                                        Icon(
                                            Icons.Default.Home,
                                            contentDescription = "Home"
                                        )
                                    },
                                    label = {
                                        Text("Home")
                                    }
                                )

                                NavigationBarItem(
                                    selected = currentRoute == Routes.DIAGNOSE,
                                    onClick = {
                                        navController.navigate(Routes.DIAGNOSE) {
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.CameraAlt,
                                                contentDescription = "Add Plant",
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    },
                                    label = {
                                        Text("Scan")
                                    }
                                )

                                NavigationBarItem(
                                    selected = currentRoute == Routes.MY_PLANTS,
                                    onClick = {
                                        navController.navigate(Routes.MY_PLANTS) {
                                            popUpTo(Routes.MY_PLANTS) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            Icons.Default.LocalFlorist,
                                            contentDescription = "My Plants"
                                        )
                                    },
                                    label = {
                                        Text("My Plants")
                                    }
                                )
                            }
                        }
                    ) { _ ->
                        PlantNavHost(
                            navController = navController,
                            viewModel = plantViewModel
                        )
                    }
                }
            }
        }
    }
}