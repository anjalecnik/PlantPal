package si.um.feri.plantpalapp.ml

import android.graphics.Bitmap

class DiagnosisRepository(
    private val classifier: PlantClassifier
) {
    suspend fun classify(bitmap: Bitmap): PlantRecognitionResult {
        return classifier.classify(bitmap)
    }

    fun close() {
        classifier.close()
    }
}