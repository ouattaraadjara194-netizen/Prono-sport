package com.example.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

/**
 * Structured class to represent our parsed AI match prediction response.
 */
@JsonClass(generateAdapter = true)
data class ParsedPrediction(
    val predictedHomeScore: Int,
    val predictedAwayScore: Int,
    val homeWinProb: Int,
    val awayWinProb: Int,
    val drawProb: Int,
    val keyAnalysis: String,
    val recentForm: String,
    val keyPlayers: String,
    val bettingTip: String
)
