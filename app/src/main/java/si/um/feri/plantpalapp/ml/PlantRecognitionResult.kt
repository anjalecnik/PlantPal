package si.um.feri.plantpalapp.ml

data class PlantRecognitionResult(
    val label: String,
    val confidence: Float,
    val imageUri: String? = null
)