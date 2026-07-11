package com.example.api

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

private const val TAG = "GeminiClient"

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Cleans up markdown code blocks if the response is wrapped in them,
     * and parses the JSON string into [ParsedPrediction].
     */
    fun parseGeminiResponse(rawText: String): ParsedPrediction {
        Log.d(TAG, "Raw response from Gemini: $rawText")
        try {
            // Trim whitespace
            var cleanText = rawText.trim()

            // If it starts with markdown code block formatting, extract just the JSON
            if (cleanText.contains("```json")) {
                val startIndex = cleanText.indexOf("```json") + "```json".length
                val endIndex = cleanText.lastIndexOf("```")
                if (endIndex > startIndex) {
                    cleanText = cleanText.substring(startIndex, endIndex).trim()
                }
            } else if (cleanText.contains("```")) {
                val startIndex = cleanText.indexOf("```") + "```".length
                val endIndex = cleanText.lastIndexOf("```")
                if (endIndex > startIndex) {
                    cleanText = cleanText.substring(startIndex, endIndex).trim()
                }
            }

            // Find the first '{' and last '}' just to be absolutely sure we isolate the JSON object
            val firstBrace = cleanText.indexOf("{")
            val lastBrace = cleanText.lastIndexOf("}")
            if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
                cleanText = cleanText.substring(firstBrace, lastBrace + 1)
            }

            val adapter = moshi.adapter(ParsedPrediction::class.java)
            return adapter.fromJson(cleanText) ?: throw Exception("Moshi returned null")
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing Gemini response, falling back to raw mode", e)
            
            // Safe fallback parsed prediction if parsing fails
            return ParsedPrediction(
                predictedHomeScore = 0,
                predictedAwayScore = 0,
                homeWinProb = 33,
                awayWinProb = 33,
                drawProb = 34,
                keyAnalysis = rawText,
                recentForm = "Non disponible (analyse brute)",
                keyPlayers = "Non disponible",
                bettingTip = "Aucun conseil disponible"
            )
        }
    }
}
