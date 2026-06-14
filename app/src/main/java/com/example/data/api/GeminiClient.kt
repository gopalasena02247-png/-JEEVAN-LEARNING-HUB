package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

interface GeminiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiService = retrofit.create(GeminiService::class.java)

    /**
     * Checks if the configured API key is valid (not empty and not the placeholder)
     */
    fun isApiKeyAvailable(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && !key.contains("PLACEHOLDER", ignoreCase = true)
    }

    /**
     * Helper to call the Gemini API. If the key is unavailable, a friendly error message
     * or mock AI tutor response is returned.
     */
    suspend fun getAIOfflineOrOnlineResponse(prompt: String, systemInstruction: String? = null): String {
        if (!isApiKeyAvailable()) {
            // Provide high-quality local academic explanations as fallback when the API Key is not set up yet
            return generateLocalFallbackResponse(prompt)
        }

        return try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
            )
            val response = service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Received empty content from AI Guru. Please try rephrasing your topic."
        } catch (e: Exception) {
            "Connection Error: ${e.localizedMessage ?: "Could not connect to Gemini endpoint."}\n\n[Offline Helper]: Here is a quick educational digest instead:\n\n${generateLocalFallbackResponse(prompt)}"
        }
    }

    private fun generateLocalFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("physics") || lower.contains("friction") || lower.contains("force") || lower.contains("vector") -> """
                📐 **Class 1-8 Science Helper (Offline Digest)**
                
                You searched for Science topics! Here is a core concept recall:
                
                *   **Friction:** Friction is a force that slows down sliding items. Smooth surfaces have less friction, while rough ones have more.
                *   **States of Matter:** Solids have a fixed shape (like ice), liquids flow (like water), and gases fill the room (like air).
                *   **Light & Sun:** The Sun is the main source of light and energy on Earth.
                
                *School Tip: Always stay curious about why things float in water and fall back to the ground when thrown with force!*
            """.trimIndent()
            
            lower.contains("chemistry") || lower.contains("reaction") || lower.contains("atom") || lower.contains("mole") -> """
                🧪 **Class 1-8 Matter & Air Helper (Offline Digest)**
                
                You searched for Chemistry topics! Here is a core concept recall:
                
                *   **Water Formula:** Water is made of Hydrogen and Oxygen (written as H₂O).
                *   **Common Salt:** The salt we eat in food is scientifically called Sodium Chloride (NaCl).
                *   **Acids:** Lemon is sour because it contains citric acid! Keep acids away from your eyes.
                
                *School Tip: Chemistry is all around us from bubble soaps in bathrooms to warm baking cakes in ovens!*
            """.trimIndent()

            lower.contains("math") || lower.contains("calculus") || lower.contains("algebra") || lower.contains("probability") -> """
                ➗ **Class 1-8 Mathematics Helper (Offline Digest)**
                
                You searched for Maths topics! Here is a core concept recall:
                
                *   **Area of Rectangle:** It is calculated by multiplying length with width (Length * Width).
                *   **Angles:** A triangle's internal angles always add up to 180 degrees.
                *   **Primes:** 2 is the smallest prime number and the only even prime!
                
                *School Tip: Multiplying by 10 is very easy, just add a zero at the end of the number!*
            """.trimIndent()

            else -> """
                🌟 **Jeevan AI Guru - Offline Tutor Mode**
                
                Your API key is not fully configured, so I am running in Offline Smart Mode! Here are standard school study tips:
                
                1. **Daily Practice:** Try solving at least 5 math questions every single day to stay speedy!
                2. **Science Experiments:** Do cute science experiments with your teachers or parents, like mixing water and food colors.
                3. **Curious Mind:** Don't hesitate to ask your teachers "Why?" and "How?" about everything you see!
                
                *Setup Tip: Inform your teacher or set the 'GEMINI_API_KEY' variable inside the '.env' file in your workspace to enable live AI generated answers!*
            """.trimIndent()
        }
    }
}
