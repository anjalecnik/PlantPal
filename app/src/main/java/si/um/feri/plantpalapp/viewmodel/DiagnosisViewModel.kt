package si.um.feri.plantpalapp.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import si.um.feri.plantpalapp.ml.DiagnosisRepository
import si.um.feri.plantpalapp.ml.PlantClassifier
import si.um.feri.plantpalapp.ml.PlantRecognitionResult

class DiagnosisViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DiagnosisRepository(
        PlantClassifier(application)
    )

    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _result = MutableStateFlow<PlantRecognitionResult?>(null)
    val result: StateFlow<PlantRecognitionResult?> = _result.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun setCapturedBitmap(bitmap: Bitmap?) {
        _capturedBitmap.value = bitmap
        _result.value = null
        _error.value = null
    }

    fun classifyCapturedImage() {
        val bitmap = _capturedBitmap.value ?: run {
            _error.value = "Najprej zajemi sliko rastline."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _result.value = repository.classify(bitmap)
            } catch (e: Exception) {
                _error.value = e.message ?: "Napaka pri prepoznavanju rastline."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearResult() {
        _result.value = null
        _error.value = null
    }

    fun setError(message: String) {
        _error.value = message
    }
}