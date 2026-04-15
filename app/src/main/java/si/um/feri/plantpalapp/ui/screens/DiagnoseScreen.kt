package si.um.feri.plantpalapp.ui.screens

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import si.um.feri.plantpalapp.viewmodel.DiagnosisViewModel
import androidx.compose.runtime.setValue

@Composable
fun DiagnoseScreen(
    viewModel: DiagnosisViewModel = viewModel(),
    onNavigateToPlants: () -> Unit,
    onConfirmRecognition: (String) -> Unit
) {
    val capturedBitmap by viewModel.capturedBitmap.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var launchedCamera by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        viewModel.setCapturedBitmap(bitmap)
        if (bitmap != null) {
            viewModel.classifyCapturedImage()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            takePictureLauncher.launch(null)
        } else {
            viewModel.setError("Kamera permission je bila zavrnjena.")
        }
    }

    LaunchedEffect(Unit) {
        if (!launchedCamera) {
            launchedCamera = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(error) {
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error!!)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Prepoznavanje rastlin",
                style = MaterialTheme.typography.headlineMedium
            )

            if (capturedBitmap != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Image(
                        bitmap = capturedBitmap!!.asImageBitmap(),
                        contentDescription = "Captured plant image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            if (isLoading) {
                CircularProgressIndicator()
                Text("Prepoznavam rastlino ...")
            }

            result?.let { recognition ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Rezultat prepoznave",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text("Species: ${recognition.label}")
                        Text("Zanesljivost: ${(recognition.confidence * 100).toInt()}%")

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                onConfirmRecognition(recognition.label)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Potrdi")
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.clearResult()
                                takePictureLauncher.launch(null)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Zavrni in slikaj ponovno")
                        }
                    }
                }
            }

            if (!isLoading && result == null) {
                OutlinedButton(
                    onClick = { takePictureLauncher.launch(null) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Odpri kamero ponovno")
                }

                OutlinedButton(
                    onClick = onNavigateToPlants,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Nazaj")
                }
            }
        }
    }
}