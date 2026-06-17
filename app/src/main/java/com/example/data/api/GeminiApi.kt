package com.example.data.api

import com.example.BuildConfig
import com.example.data.models.OrchestrationResult
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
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
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    suspend fun generateContentFlash(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse

    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent25Flash(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiOrchestrator {
    private val apiService = RetrofitClient.service
    private val responseAdapter = RetrofitClient.moshi.adapter(OrchestrationResult::class.java)

    suspend fun orchestratePrompt(
        prompt: String,
        customKey: String?,
        selectedModels: List<String>,
        activeAgents: String
    ): OrchestrationResult {
        val key = if (!customKey.isNullOrBlank()) customKey else BuildConfig.GEMINI_API_KEY
        if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
            throw IllegalArgumentException("API Key not set. Please set your Gemini API model key in the Settings section.")
        }

        val systemCommand = """
            You are the Master Orchestrator and Result Merger AI in MultiMind AI Orchestrator application.
            The user prompt is: "$prompt"
            The active team agents role in context: $activeAgents
            Models selected to participate: ${selectedModels.joinToString(", ")}

            Please process this prompt through the perspectives of the selected models in parallel (fully simulating their distinct styles of output):
            - GPT: Structural, concise, highly authoritative.
            - Claude: Highly logical, explaining deep principles, meticulous text structures.
            - Gemini: Conversational, rich references, dynamic formatting.
            - DeepSeek: Extremely technical Engineering & analytical thought line, starting with search-logic deep chain-of-thought enclosed in <think>...</think> tags.
            - Grok: Direct, witty, sarcastic/humorous but extremely smart, addressing real-time contexts.

            After simulating these parallel model responses:
            - Execute the "Result Merger AI" logic: Evaluate completed outputs, prune contradictions or hallucinations, filter redundant facts.
            - Synthesize a singular, highly optimized, complete master "mergedAnswer" which stands out as superior.
            - Provide a detailed tabular comparison analysis card with quality score, speed, cost, tokens, etc.

            You MUST respond STRICTLY in JSON format with exactly the following JSON keys (do not wrap with any other container except this dictionary):
            {
              "masterStatus": "Succesfully completed parallel orchestration",
              "mergedAnswer": "The merged dynamic final response styled in rich markdown...",
              "bestFacts": "Extracted best factual points... ",
              "bestLogic": "Synthesized logic / reasoning chains...",
              "bestCode": "Merged programming blocks/structures if technical, otherwise descriptive writing code tips...",
              "bestWriting": "Most expressive, elegant, or user-appealing prose paragraph...",
              "confidenceScore": 0.95,
              "sources": ["Primary web reference details", "Semantic catalog"],
              "citations": ["Citation list item 1", "Citation list item 2"],
              "modelResults": [
                {
                  "modelName": "GPT",
                  "responseText": "Simulated GPT response...",
                  "qualityScore": 9.2,
                  "speedMs": 1400,
                  "tokensUsed": 450,
                  "cost": 0.0009,
                  "confidenceScore": 0.92
                }
                ... [repeat for GPT, Claude, Gemini, DeepSeek, Grok based on selected models]
              ],
              "comparisonCards": [
                {
                  "modelName": "GPT-4o",
                  "quality": "9.2/10",
                  "speed": "1.4s",
                  "tokens": "450",
                  "cost": "${'$'}0.0009",
                  "confidence": "92%"
                }
                ... [repeat for GPT, Claude, Gemini, DeepSeek, Grok based on selected models]
              ]
            }
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = systemCommand)))
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.7f
            )
        )

        // Try calling the newer model (gemini-2.5-flash) first, then fallback to gemini-1.5-flash as necessary.
        val rawResponse = try {
            apiService.generateContent25Flash(key, request)
        } catch (e: Exception) {
            apiService.generateContentFlash(key, request)
        }

        val jsonText = rawResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IllegalStateException("Received empty content response from Gemini API.")

        // Clean out possible markdown code block wraps (```json ... ```)
        val sanitizedJson = jsonText.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        return responseAdapter.fromJson(sanitizedJson)
            ?: throw IllegalStateException("Failed to parse JSON schema output from Gemini.")
    }
}
