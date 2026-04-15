package si.um.feri.plantpalapp.ml

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.delay

class PlantClassifier(
    private val context: Context
) {
    suspend fun classify(bitmap: Bitmap): PlantRecognitionResult {
        delay(1200)

        return PlantRecognitionResult(
            label = "Monstera deliciosa",
            confidence = 0.87f
        )
    }
}