package si.um.feri.plantpalapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import si.um.feri.plantpalapp.data.Plant
import si.um.feri.plantpalapp.ui.theme.SurfaceDarkSecondary
import si.um.feri.plantpalapp.viewmodel.PlantViewModel
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image

@Composable
fun AddPlantScreen(
    viewModel: PlantViewModel,
    plantId: Int? = null,
    prefilledSpecies: String = "",
    prefilledImageUri: String = "",
    onPlantSaved: (Int) -> Unit,
    onNavigateToList: () -> Unit
) {
    val existingPlant by if (plantId != null) {
        viewModel.getById(plantId).collectAsStateWithLifecycle(initialValue = null)
    } else {
        remember { mutableStateOf(null) }
    }

    var name by remember { mutableStateOf("") }
    var species by remember { mutableStateOf(prefilledSpecies) }
    var wateringFrequencyDays by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf(false) }
    var speciesError by remember { mutableStateOf(false) }
    var wateringError by remember { mutableStateOf(false) }

    LaunchedEffect(existingPlant, prefilledSpecies) {
        if (existingPlant != null) {
            val plant = existingPlant!!
            name = plant.name
            species = plant.species
            wateringFrequencyDays = plant.wateringFrequencyDays.toString()
            notes = plant.notes
        } else if (prefilledSpecies.isNotBlank()) {
            species = prefilledSpecies
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (plantId == null) "Add Plant" else "Edit Plant",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Create a clean plant card like in the garden view.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

        // Prikaži sliko iz kamere če je na voljo
        val effectiveImageUri = prefilledImageUri.ifBlank { existingPlant?.imageUri.orEmpty() }
        if (effectiveImageUri.isNotBlank()) {
            val bitmap by produceState<android.graphics.Bitmap?>(null, effectiveImageUri) {
                value = withContext(Dispatchers.IO) {
                    BitmapFactory.decodeFile(effectiveImageUri)
                }
            }
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "Slika rastline",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Card(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PlantInput(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = "Plant name",
                    isError = nameError,
                    errorText = "Name is required"
                )

                PlantInput(
                    value = species,
                    onValueChange = {
                        species = it
                        speciesError = false
                    },
                    label = "Species",
                    isError = speciesError,
                    errorText = "Species is required"
                )

                PlantInput(
                    value = wateringFrequencyDays,
                    onValueChange = {
                        wateringFrequencyDays = it
                        wateringError = false
                    },
                    label = "Water every how many days?",
                    isError = wateringError,
                    errorText = "Enter valid number of days",
                    keyboardType = KeyboardType.Number
                )

                PlantInput(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notes",
                    minLines = 3
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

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
                        imageUri = prefilledImageUri.ifBlank { null },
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
                        // imageUri se ohrani iz obstoječe rastline
                    )
                    viewModel.update(updatedPlant) {
                        onPlantSaved(updatedPlant.id)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (plantId == null) "Save Plant" else "Update Plant")
        }

        OutlinedButton(
            onClick = onNavigateToList,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to My Garden")
        }
    }
}

@Composable
private fun PlantInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean = false,
    errorText: String = "",
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = minLines == 1,
        minLines = minLines,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = {
            if (isError) Text(errorText)
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceDarkSecondary,
            unfocusedContainerColor = SurfaceDarkSecondary,
            focusedBorderColor = SurfaceDarkSecondary,
            unfocusedBorderColor = SurfaceDarkSecondary
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    )
}