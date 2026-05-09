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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import si.um.feri.plantpalapp.R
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
            text = if (plantId == null) stringResource(R.string.add_plant_title)
                   else stringResource(R.string.edit_plant_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = stringResource(R.string.add_plant_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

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
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Card(
            shape = RoundedCornerShape(28.dp),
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
                    onValueChange = { name = it; nameError = false },
                    label = stringResource(R.string.plant_name_label),
                    isError = nameError,
                    errorText = stringResource(R.string.plant_name_error)
                )

                PlantInput(
                    value = species,
                    onValueChange = { species = it; speciesError = false },
                    label = stringResource(R.string.species_label),
                    isError = speciesError,
                    errorText = stringResource(R.string.species_error)
                )

                PlantInput(
                    value = wateringFrequencyDays,
                    onValueChange = { wateringFrequencyDays = it; wateringError = false },
                    label = stringResource(R.string.watering_freq_label),
                    isError = wateringError,
                    errorText = stringResource(R.string.watering_freq_error),
                    keyboardType = KeyboardType.Number
                )

                PlantInput(
                    value = notes,
                    onValueChange = { notes = it },
                    label = stringResource(R.string.notes_label),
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
                    viewModel.insert(newPlant) { newId -> onPlantSaved(newId) }
                } else {
                    val oldPlant = existingPlant ?: return@Button
                    val updatedPlant = oldPlant.copy(
                        name = name.trim(),
                        species = species.trim(),
                        wateringFrequencyDays = wateringDays!!,
                        notes = notes.trim()
                    )
                    viewModel.update(updatedPlant) { onPlantSaved(updatedPlant.id) }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (plantId == null) stringResource(R.string.btn_save_plant)
                else stringResource(R.string.btn_update_plant)
            )
        }

        OutlinedButton(
            onClick = onNavigateToList,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_back_to_garden))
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
        supportingText = { if (isError) Text(errorText) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceDarkSecondary,
            unfocusedContainerColor = SurfaceDarkSecondary,
            focusedBorderColor = SurfaceDarkSecondary,
            unfocusedBorderColor = SurfaceDarkSecondary
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
