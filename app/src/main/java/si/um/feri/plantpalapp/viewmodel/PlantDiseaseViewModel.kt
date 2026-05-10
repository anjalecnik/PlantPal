package si.um.feri.plantpalapp.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.um.feri.plantpalapp.data.DiagnosisRecord
import si.um.feri.plantpalapp.data.PlantDatabase
import si.um.feri.plantpalapp.ml.DiseaseResult
import si.um.feri.plantpalapp.ml.GeminiService

sealed class DiseaseState {
    object Idle : DiseaseState()
    object Loading : DiseaseState()
    data class Success(val result: DiseaseResult) : DiseaseState()
    data class Error(val message: String) : DiseaseState()
}

class PlantDiseaseViewModel(application: Application) : AndroidViewModel(application) {

    private val geminiService = GeminiService()
    private val dao = PlantDatabase.getDatabase(application).diagnosisRecordDao()

    // Bitmap drži samo v pomnilniku, ne na disku
    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _state = MutableStateFlow<DiseaseState>(DiseaseState.Idle)
    val state: StateFlow<DiseaseState> = _state.asStateFlow()

    fun getHistory(plantId: Int): Flow<List<DiagnosisRecord>> =
        dao.getByPlantId(plantId)

    /** Naloži bitmap iz URI (kamera ali galerija) – ostane samo v pomnilniku */
    fun loadBitmapFromUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bmp = try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val opts = BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }
                    BitmapFactory.decodeStream(stream, null, opts)

                    var sample = 1
                    while (opts.outWidth / sample > 1024 || opts.outHeight / sample > 1024) sample *= 2

                    context.contentResolver.openInputStream(uri)?.use { s2 ->
                        BitmapFactory.decodeStream(s2, null, BitmapFactory.Options().apply {
                            inSampleSize = sample
                            inPreferredConfig = Bitmap.Config.ARGB_8888
                        })
                    }
                }
            } catch (e: Exception) {
                null
            }
            _capturedBitmap.value = bmp
            _state.value = DiseaseState.Idle
        }
    }

    /** Pošlje sliko Geminiju in shrani rezultat v DB */
    fun diagnose(plantId: Int, plantName: String, species: String) {
        val bitmap = _capturedBitmap.value ?: return
        viewModelScope.launch {
            _state.value = DiseaseState.Loading
            try {
                val result = withContext(Dispatchers.IO) {
                    geminiService.diagnosePlant(bitmap, species)
                }
                // Shrani v zgodovino
                dao.insert(
                    DiagnosisRecord(
                        plantId = plantId,
                        plantName = plantName,
                        healthStatus = result.healthStatus,
                        detectedIssue = result.detectedIssue,
                        symptoms = result.symptoms,
                        treatment = result.treatment,
                        confidence = result.confidence
                    )
                )
                _state.value = DiseaseState.Success(result)
                // Bitmap ni več potreben
                _capturedBitmap.value = null
            } catch (e: Exception) {
                _state.value = DiseaseState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun deleteRecord(record: DiagnosisRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(record)
        }
    }

    fun reset() {
        _capturedBitmap.value = null
        _state.value = DiseaseState.Idle
    }
}
