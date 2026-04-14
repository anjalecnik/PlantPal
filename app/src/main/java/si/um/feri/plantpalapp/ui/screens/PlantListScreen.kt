package si.um.feri.plantpalapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.um.feri.plantpalapp.data.Plant
import si.um.feri.plantpalapp.viewmodel.PlantViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlantListScreen(
    viewModel: PlantViewModel,
    onAddPlantClick: () -> Unit,
    onPlantClick: (Int) -> Unit,
    onEditPlantClick: (Int) -> Unit
) {
    val plants by viewModel.allPlants.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            Button(onClick = onAddPlantClick) {
                Text("+ Dodaj")
            }
        }
    ) { paddingValues ->
        if (plants.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Ni še dodanih rastlin.",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Dodaj svojo prvo rastlino.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(plants) { plant ->
                    PlantListItem(
                        plant = plant,
                        onClick = { onPlantClick(plant.id) },
                        onEditClick = { onEditPlantClick(plant.id) },
                        onDeleteClick = { viewModel.delete(plant) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlantListItem(
    plant: Plant,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = plant.name,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = plant.species,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "Nazadnje zalita: ${dateFormat.format(Date(plant.lastWateredDate))}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Na ${plant.wateringFrequencyDays} dni",
                style = MaterialTheme.typography.bodyMedium
            )

            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEditClick) {
                    Text("Uredi")
                }
                TextButton(onClick = onDeleteClick) {
                    Text("Izbriši")
                }
            }
        }
    }
}