package si.um.feri.plantpalapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.um.feri.plantpalapp.data.Plant
import si.um.feri.plantpalapp.viewmodel.PlantViewModel

@Composable
fun AddPlantScreen(
    viewModel: PlantViewModel,
    plantId: Int? = null,
    onPlantSaved: (Int) -> Unit,
    onNavigateToList: () -> Unit
) {
    val existingPlant by if (plantId != null) {
        viewModel.getById(plantId).collectAsStateWithLifecycle(initialValue = null)
    } else {
        remember { mutableStateOf(null) }
    }

    var name by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("") }
    var wateringFrequencyDays by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf(false) }
    var speciesError by remember { mutableStateOf(false) }
    var wateringError by remember { mutableStateOf(false) }

    LaunchedEffect(existingPlant) {
        existingPlant?.let { plant ->
            name = plant.name
            species = plant.species
            wateringFrequencyDays = plant.wateringFrequencyDays.toString()
            notes = plant.notes
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (plantId == null) "Dodaj rastlino" else "Uredi rastlino",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = false
            },
            label = { Text("Ime rastline") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = nameError,
            supportingText = {
                if (nameError) Text("Ime je obvezno")
            }
        )

        OutlinedTextField(
            value = species,
            onValueChange = {
                species = it
                speciesError = false
            },
            label = { Text("Vrsta rastline") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = speciesError,
            supportingText = {
                if (speciesError) Text("Vrsta je obvezna")
            }
        )

        OutlinedTextField(
            value = wateringFrequencyDays,
            onValueChange = {
                wateringFrequencyDays = it
                wateringError = false
            },
            label = { Text("Zalivanje na koliko dni") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = wateringError,
            supportingText = {
                if (wateringError) Text("Vnesi veljavno število dni")
            }
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Opombe") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val wateringDays = wateringFrequencyDays.toIntOrNull()

                nameError = name.isBlank()
                speciesError = species.isBlank()
                wateringError = wateringDays == null || wateringDays <= 0

                if (nameError || speciesError || wateringError) return@Button

                if (plantId == null) {
                    val newPlant = Plant(
                        name = name.trim(),
                        species = species.trim(),
                        wateringFrequencyDays = wateringDays!!,
                        lastWateredDate = System.currentTimeMillis(),
                        notes = notes.trim()
                    )

                    viewModel.insert(newPlant) { newId ->
                        onPlantSaved(newId)
                    }
                } else {
                    val oldPlant = existingPlant ?: return@Button

                    val updatedPlant = oldPlant.copy(
                        name = name.trim(),
                        species = species.trim(),
                        wateringFrequencyDays = wateringDays!!,
                        notes = notes.trim()
                    )

                    viewModel.update(updatedPlant) {
                        onPlantSaved(updatedPlant.id)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (plantId == null) "Shrani rastlino" else "Posodobi rastlino")
        }

        OutlinedButton(
            onClick = onNavigateToList,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Seznam rastlin")
        }
    }
}