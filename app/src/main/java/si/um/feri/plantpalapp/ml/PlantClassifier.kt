package si.um.feri.plantpalapp.ml

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.task.vision.classifier.ImageClassifier

// Model mora biti v: app/src/main/assets/plant_classifier.tflite
// Prenesi z: https://www.kaggle.com/models/google/aiy/tfLite/vision-classifier-plants-v1
// Datoteko 3.tflite preimenuj v plant_classifier.tflite in postavi v assets/

class PlantClassifier(private val context: Context) {

    fun isModelAvailable(): Boolean =
        runCatching { context.assets.open(MODEL_FILE).close() }.isSuccess

    suspend fun classify(bitmap: Bitmap): PlantRecognitionResult = withContext(Dispatchers.IO) {
        if (!isModelAvailable()) {
            throw IllegalStateException(
                "Model ni najden. Dodaj plant_classifier.tflite v app/src/main/assets/"
            )
        }

        var classifier: ImageClassifier? = null
        var scaledBitmap: Bitmap? = null

        try {
            val options = ImageClassifier.ImageClassifierOptions.builder()
                .setMaxResults(MAX_RESULTS)
                .build()

            classifier = ImageClassifier.createFromFileAndOptions(context, MODEL_FILE, options)

            scaledBitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
            val tensorImage = TensorImage.fromBitmap(scaledBitmap)

            val results = classifier.classify(tensorImage)

            val topCategory = results
                .flatMap { it.categories }
                .filter { it.label.lowercase() != "background" }
                .maxByOrNull { it.score }
                ?: return@withContext PlantRecognitionResult("Neznana rastlina", 0f)

            val label = formatLabel(topCategory.label)
            PlantRecognitionResult(
                label = label.ifBlank { "Neznana rastlina" },
                confidence = topCategory.score
            )
        } catch (e: Exception) {
            throw RuntimeException("TFLite napaka: ${e.javaClass.simpleName}: ${e.message}", e)
        } finally {
            classifier?.close()
            if (scaledBitmap != null && scaledBitmap !== bitmap) {
                scaledBitmap.recycle()
            }
        }
    }

    fun close() {}

    private fun formatLabel(label: String): String {
        val mid = label.trim()
        return MID_TO_NAME[mid] ?: mid
            .replace(Regex("^\\d+\\s+"), "")
            .replace("_", " ")
            .replaceFirstChar { it.uppercase() }
            .trim()
    }

    companion object {
        private const val MODEL_FILE = "plant_classifier.tflite"
        private const val INPUT_SIZE = 224
        private const val MAX_RESULTS = 3

        // Freebase MID → latinsko ime (Google AIY Vision Plants V1)
        private val MID_TO_NAME = mapOf(
            "/m/0359px"  to "Monstera deliciosa",
            "/m/025nd"   to "Vrtnica (Rosa)",
            "/m/0fbw6"   to "Tulipan (Tulipa)",
            "/m/025_4n8" to "Orhideja (Orchidaceae)",
            "/m/0jg24"   to "Fikus (Ficus)",
            "/m/04svg"   to "Sivka (Lavandula)",
            "/m/0cv9b"   to "Sončnica (Helianthus)",
            "/m/0fw9z"   to "Marjetica (Bellis)",
            "/m/04lbp"   to "Kaktus (Cactaceae)",
            "/m/05s2s"   to "Palma (Arecaceae)",
            "/m/07j7r"   to "Drevo",
            "/m/0c9ph"   to "Aloja vera (Aloe vera)",
            "/m/03d4s"   to "Bambus (Bambusoideae)",
            "/m/0ftqr"   to "Falenopsis (Phalaenopsis)",
            "/m/0jg57"   to "Pothos (Epipremnum aureum)",
            "/m/02xwb"   to "Nageljček (Dianthus)",
            "/m/0grw1"   to "Hortenzija (Hydrangea)",
            "/m/01z3r"   to "Bršljan (Hedera)",
            "/m/0dv5r"   to "Zamiokulkas (ZZ plant)",
            "/m/0h23m"   to "Sansevieria (Snake plant)",
            "/m/09d5w"   to "Pelargonija (Pelargonium)",
            "/m/015p6"   to "Javor (Acer)",
            "/m/0c_jw"   to "Bromelija (Bromeliaceae)",
            "/m/0gd2v"   to "Kalateja (Calathea)",
            "/m/07qdb4"  to "Difenbahija (Dieffenbachia)",
            "/m/05z_kps" to "Spatifilum (Spathiphyllum)",
            "/m/01kb2c"  to "Begonija (Begonia)",
            "/m/01z1kdw" to "Agava (Agave)",
            "/m/02wbm"   to "Čaj (Camellia sinensis)",
            "/m/0fbdv"   to "Gerber marjetica (Gerbera)",
            "/m/02y94w"  to "Orhideja (Phalaenopsis)",

            // Dodatni MIDi odkritih med testiranjem
            "/m/0376ws"  to "Krizantema (Chrysanthemum)",
            "/m/0cn6p"   to "Gardenia (Gardenia jasminoides)",
            "/m/01f91_"  to "Iris (Iris)",
            "/m/0fjgya"  to "Vijolica (Viola)",
            "/m/0f4_f"   to "Mak (Papaver)",
            "/m/03nksm"  to "Magnolija (Magnolia)",
            "/m/01xqw"   to "Kamilica (Matricaria)",
            "/m/0bzjvm"  to "Žajbelj (Salvia officinalis)",
            "/m/0fw85"   to "Trava (Poaceae)",
            "/m/04rky"   to "Praproti (Polypodiopsida)",
            "/m/0gd36"   to "Kaktus (Echinopsis)",
            "/m/02wv6h"  to "Lovor (Laurus nobilis)",
            "/m/01nkt"   to "Rožmarin (Salvia rosmarinus)",
            "/m/0f4_7"   to "Timijan (Thymus)"
        )
    }
}
