package si.um.feri.plantpalapp.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.um.feri.plantpalapp.ml.DiagnosisRepository
import si.um.feri.plantpalapp.ml.PlantClassifier
import si.um.feri.plantpalapp.ml.PlantRecognitionResult

class DiagnosisViewModel(application: Application) : AndroidViewModel(application) {

    private val classifier = PlantClassifier(application)
    private val repository = DiagnosisRepository(classifier)

    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _result = MutableStateFlow<PlantRecognitionResult?>(null)
    val result: StateFlow<PlantRecognitionResult?> = _result.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val isModelAvailable: Boolean get() = classifier.isModelAvailable()

    // Glavna vstopna točka po TakePicture: naloži bitmap iz URI in klasificiraj.
    // Slika se naloži pri max 1024px z RGB_565 (2 bajta/piksel) da prihranimo heap.
    fun loadAndClassifyFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _result.value = null

            try {
                val bitmap = withContext(Dispatchers.IO) { loadScaledBitmap(context, uri) }

                if (bitmap == null) {
                    _error.value = "Napaka pri nalaganju slike."
                    return@launch
                }

                _capturedBitmap.value = bitmap
                _result.value = repository.classify(bitmap)

            } catch (e: Exception) {
                _error.value = e.message ?: "Napaka pri prepoznavanju rastline."
            } finally {
                _isLoading.value = false
            }
        }
    }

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

    // Shrani bitmap iz pomnilnika v trajno shrambo (filesDir/plant_images/).
    // Vrne absolutno pot datoteke ali null ob napaki.
    fun saveImagePermanently(context: Context): String? {
        val bitmap = _capturedBitmap.value ?: return null
        return try {
            val dir = java.io.File(context.filesDir, "plant_images").also { it.mkdirs() }
            val file = java.io.File(dir, "plant_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun clearResult() {
        _result.value = null
        _error.value = null
    }

    fun setError(message: String) {
        _error.value = message
    }

    private fun loadScaledBitmap(context: Context, uri: Uri, maxSize: Int = 1024): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxSize || bounds.outHeight / sampleSize > maxSize) {
            sampleSize *= 2
        }

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }
}
