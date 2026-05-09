package si.um.feri.plantpalapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import si.um.feri.plantpalapp.R
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import si.um.feri.plantpalapp.ui.navigation.PlantNavHost
import si.um.feri.plantpalapp.ui.navigation.Routes
import si.um.feri.plantpalapp.ui.theme.PlantPalAppTheme
import si.um.feri.plantpalapp.viewmodel.PlantViewModel
import si.um.feri.plantpalapp.worker.WateringWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule watering reminder (non-blocking, background)
        scheduleWateringReminder()

        setContent {
            PlantPalAppTheme {
                val navController = rememberNavController()
                val plantViewModel: PlantViewModel = viewModel()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                val showBottomBar = currentRoute in listOf(
                    Routes.HOME,
                    Routes.MY_PLANTS,
                    Routes.DIAGNOSE
                )

                Surface {
                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentRoute == Routes.HOME,
                                        onClick = {
                                            navController.navigate(Routes.HOME) {
                                                popUpTo(Routes.HOME) { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        },
                                        icon = {
                                            Icon(Icons.Filled.Home, contentDescription = "Home")
                                        },
                                        label = { Text(stringResource(R.string.nav_home)) }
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
                                                    .size(48.dp)
                                                    .background(
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.CameraAlt,
                                                    contentDescription = "Scan",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        },
                                        label = { Text(stringResource(R.string.nav_scan)) }
                                    )

                                    NavigationBarItem(
                                        selected = currentRoute == Routes.MY_PLANTS,
                                        onClick = {
                                            navController.navigate(Routes.MY_PLANTS) {
                                                popUpTo(Routes.HOME) { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                Icons.Filled.LocalFlorist,
                                                contentDescription = "My Plants"
                                            )
                                        },
                                        label = { Text(stringResource(R.string.nav_my_plants)) }
                                    )
                                }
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

    private fun scheduleWateringReminder() {
        try {
            val workRequest = PeriodicWorkRequestBuilder<WateringWorker>(
                repeatInterval = 1,
                repeatIntervalTimeUnit = TimeUnit.DAYS
            ).build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                WateringWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        } catch (e: Exception) {
            // Non-critical — don't crash app if WorkManager fails
        }
    }
}
