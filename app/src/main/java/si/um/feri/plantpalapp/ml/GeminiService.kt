package si.um.feri.plantpalapp.ml

import android.graphics.Bitmap
import android.util.Base64
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import si.um.feri.plantpalapp.BuildConfig
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

// ── OpenAI REST data classes ───────────────────────────────────────────────────

data class OpenAIRequest(
    @SerializedName("model") val model: String,
    @SerializedName("messages") val messages: List<OpenAIMessage>,
    @SerializedName("max_tokens") val maxTokens: Int,
    @SerializedName("temperature") val temperature: Double
)

data class OpenAIMessage(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: List<OpenAIContent>
)

data class OpenAIContent(
    @SerializedName("type") val type: String,
    @SerializedName("text") val text: String? = null,
    @SerializedName("image_url") val imageUrl: OpenAIImageUrl? = null
)

data class OpenAIImageUrl(
    @SerializedName("url") val url: String,
    @SerializedName("detail") val detail: String = "low"
)

data class OpenAIResponse(
    @SerializedName("choices") val choices: List<OpenAIChoice>? = null,
    @SerializedName("error") val error: OpenAIError? = null
)

data class OpenAIChoice(
    @SerializedName("message") val message: OpenAIResponseMessage? = null
)

data class OpenAIResponseMessage(
    @SerializedName("content") val content: String? = null
)

data class OpenAIError(
    @SerializedName("message") val message: String,
    @SerializedName("type") val type: String? = null,
    @SerializedName("code") val code: String? = null
)

// ── Retrofit interface ─────────────────────────────────────────────────────────

interface OpenAIApiService {
    @POST("chat/completions")
    suspend fun chatCompletion(
        @Body request: OpenAIRequest
    ): OpenAIResponse
}

// ── Result model (nespremenjen) ────────────────────────────────────────────────

data class DiseaseResult(
    val healthStatus: String,
    val detectedIssue: String,
    val symptoms: String,
    val treatment: String,
    val confidence: String
)

// ── Service ────────────────────────────────────────────────────────────────────

class GeminiService {   // ime je obdržano za kompatibilnost z ViewModelom

    private val api: OpenAIApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req: Request = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer ${BuildConfig.OPENAI_API_KEY}")
                    .addHeader("Content-Type", "application/json")
                    .build()
                chain.proceed(req)
            }
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.openai.com/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenAIApiService::class.java)
    }

    suspend fun diagnosePlant(bitmap: Bitmap, species: String): DiseaseResult {
        val base64Image = bitmapToBase64(bitmap)
        val dataUrl = "data:image/jpeg;base64,$base64Image"

        val request = OpenAIRequest(
            model = "gpt-4o-mini",
            maxTokens = 600,
            temperature = 0.2,
            messages = listOf(
                OpenAIMessage(
                    role = "user",
                    content = listOf(
                        OpenAIContent(
                            type = "image_url",
                            imageUrl = OpenAIImageUrl(url = dataUrl, detail = "low")
                        ),
                        OpenAIContent(
                            type = "text",
                            text = buildPrompt(species)
                        )
                    )
                )
            )
        )

        val response = try {
            api.chatCompletion(request)
        } catch (e: HttpException) {
            // Read OpenAI's error body for the real message
            val errorBody = e.response()?.errorBody()?.string() ?: ""
            val apiMsg = try {
                val gson = com.google.gson.Gson()
                val err = gson.fromJson(errorBody, OpenAIResponse::class.java)
                err?.error?.message
            } catch (_: Exception) { null }

            val msg = when {
                apiMsg != null -> apiMsg
                e.code() == 429 -> "Quota exceeded. Add billing credits at platform.openai.com/account/billing"
                e.code() == 401 -> "Invalid API key. Check OPENAI_API_KEY in local.properties."
                e.code() == 400 -> "Bad request — image may be too large."
                else -> "Server error ${e.code()}"
            }
            throw Exception(msg)
        }

        // Check for API-level error in response body
        response.error?.let { err ->
            throw Exception(err.message)
        }

        val text = response.choices
            ?.firstOrNull()
            ?.message
            ?.content
            ?: throw IllegalStateException("Empty response from OpenAI")

        return parseResponse(text)
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val scaled = if (bitmap.width > 512 || bitmap.height > 512) {
            val scale = 512f / maxOf(bitmap.width, bitmap.height)
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt(),
                (bitmap.height * scale).toInt(),
                true
            )
        } else bitmap

        return ByteArrayOutputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }
    }

    private fun buildPrompt(species: String): String = buildString {
        appendLine("You are a plant health expert. Analyze this plant image and diagnose any diseases, pests, or health issues.")
        if (species.isNotBlank()) appendLine("The plant species is: $species.")
        appendLine()
        appendLine("Respond ONLY in this exact format (no extra text, no markdown, no asterisks):")
        appendLine("HEALTH: [Healthy / Mildly stressed / Diseased / Severely affected]")
        appendLine("ISSUE: [Name of disease/pest/condition or None detected]")
        appendLine("SYMPTOMS: [Brief description of visible symptoms, or None]")
        appendLine("TREATMENT: [Specific treatment recommendation, or No treatment needed]")
        append("CONFIDENCE: [High / Medium / Low]")
    }

    private fun parseResponse(text: String): DiseaseResult {
        fun extract(prefix: String): String =
            text.lines()
                .firstOrNull { it.trimStart().startsWith(prefix) }
                ?.substringAfter(prefix)
                ?.trim()
                ?: "—"

        return DiseaseResult(
            healthStatus = extract("HEALTH: "),
            detectedIssue = extract("ISSUE: "),
            symptoms = extract("SYMPTOMS: "),
            treatment = extract("TREATMENT: "),
            confidence = extract("CONFIDENCE: ")
        )
    }
}
