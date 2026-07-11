package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.Content
import com.example.api.GenerateContentRequest
import com.example.api.GeminiClient
import com.example.api.GenerationConfig
import com.example.api.ParsedPrediction
import com.example.api.Part
import com.example.data.AppDatabase
import com.example.data.MatchPrediction
import com.example.data.MatchRepository
import com.example.data.UpcomingMatch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MatchViewModel"

sealed interface PredictionUiState {
    object Idle : PredictionUiState
    object Loading : PredictionUiState
    data class Success(val prediction: ParsedPrediction, val savedId: Long? = null) : PredictionUiState
    data class Error(val message: String) : PredictionUiState
}

class MatchViewModel(
    application: Application,
    private val repository: MatchRepository
) : AndroidViewModel(application) {

    // Preloaded upcoming fixtures
    val upcomingMatches: List<UpcomingMatch> = repository.getUpcomingMatches()

    // Saved predictions history from local Room DB
    val predictionsHistory: StateFlow<List<MatchPrediction>> = repository.allPredictions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected match (either from upcoming or custom)
    private val _selectedMatch = MutableStateFlow<UpcomingMatch?>(null)
    val selectedMatch: StateFlow<UpcomingMatch?> = _selectedMatch.asStateFlow()

    // Prediction process state
    private val _predictionUiState = MutableStateFlow<PredictionUiState>(PredictionUiState.Idle)
    val predictionUiState: StateFlow<PredictionUiState> = _predictionUiState.asStateFlow()

    // States for custom match inputs
    var customHomeTeam = MutableStateFlow("")
    var customAwayTeam = MutableStateFlow("")
    var customSport = MutableStateFlow("Football")
    var customLeague = MutableStateFlow("Ligue 1")

    fun selectMatch(match: UpcomingMatch) {
        _selectedMatch.value = match
        _predictionUiState.value = PredictionUiState.Idle
    }

    fun clearSelectedMatch() {
        _selectedMatch.value = null
        _predictionUiState.value = PredictionUiState.Idle
    }

    /**
     * Call the Gemini API to analyze the match and generate structured predictions.
     */
    fun runPrediction(homeTeam: String, awayTeam: String, sport: String, league: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _predictionUiState.value = PredictionUiState.Loading

            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                _predictionUiState.value = PredictionUiState.Error(
                    "Clé API manquante ou invalide. Veuillez configurer GEMINI_API_KEY dans le panneau Secrets de AI Studio."
                )
                return@launch
            }

            val systemInstruction = Content(
                parts = listOf(
                    Part(
                        text = "Tu es un expert mondial en analyse sportive et prédiction de matchs de football, basketball et autres sports. " +
                                "Analyse les deux équipes fournies par l'utilisateur et génère un pronostic réaliste en format JSON complet. " +
                                "Tu dois renvoyer STRICTEMENT un objet JSON correspondant au schéma suivant, sans aucun texte introductif ou explicatif en dehors du JSON : " +
                                "{\n" +
                                "  \"predictedHomeScore\": Int (le score prédit de l'équipe à domicile),\n" +
                                "  \"predictedAwayScore\": Int (le score prédit de l'équipe à l'extérieur),\n" +
                                "  \"homeWinProb\": Int (probabilité de victoire à domicile de 0 à 100),\n" +
                                "  \"awayWinProb\": Int (probabilité de victoire à l'extérieur de 0 à 100),\n" +
                                "  \"drawProb\": Int (probabilité de match nul de 0 à 100, la somme des 3 probabilités doit faire exactement 100),\n" +
                                "  \"keyAnalysis\": \"Une analyse synthétique, percutante et détaillée en Français sur la dynamique du match, les enjeux tactiques et les forces en présence.\",\n" +
                                "  \"recentForm\": \"Un résumé en Français sur la forme récente des deux équipes (les 5 derniers matchs) et leurs dernières confrontations directes (H2H).\",\n" +
                                "  \"keyPlayers\": \"Une liste des joueurs clés à surveiller pour chaque équipe et leur état de forme (blessures, suspensions ou forme étincelante).\",\n" +
                                "  \"bettingTip\": \"Un conseil de pronostic clair et réaliste en Français pour les parieurs (ex: 'Moins de 2.5 buts', 'Victoire de l'équipe A ou Nul', etc.).\"\n" +
                                "}\n" +
                                "Assure-toi que toutes les valeurs textuelles soient rédigées en français correct, avec des analyses sportives ultra-réalistes basées sur la réalité actuelle des clubs."
                    )
                )
            )

            val prompt = "Prédis le match suivant :\n" +
                    "Sport : $sport\n" +
                    "Compétition : $league\n" +
                    "Équipe à domicile : $homeTeam\n" +
                    "Équipe à l'extérieur : $awayTeam\n" +
                    "Fais l'analyse la plus détaillée possible basée sur leurs effectifs, actualités et forme en 2026."

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    responseMimeType = "application/json",
                    temperature = 0.7f
                ),
                systemInstruction = systemInstruction
            )

            try {
                val response = GeminiClient.service.generateContent(apiKey, request)
                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (rawText != null) {
                    val parsed = GeminiClient.parseGeminiResponse(rawText)
                    _predictionUiState.value = PredictionUiState.Success(parsed)
                } else {
                    _predictionUiState.value = PredictionUiState.Error("Gemini a retourné une réponse vide.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error executing prediction", e)
                _predictionUiState.value = PredictionUiState.Error("Échec de la connexion à l'IA : ${e.localizedMessage}")
            }
        }
    }

    /**
     * Save the prediction to local Room Database.
     */
    fun savePredictionToDb(
        homeTeam: String,
        awayTeam: String,
        sport: String,
        league: String,
        matchDate: String,
        parsed: ParsedPrediction
    ) {
        val currentState = _predictionUiState.value
        if (currentState is PredictionUiState.Success) {
            viewModelScope.launch(Dispatchers.IO) {
                val dbPrediction = MatchPrediction(
                    homeTeam = homeTeam,
                    awayTeam = awayTeam,
                    sport = sport,
                    league = league,
                    matchDate = matchDate,
                    predictedHomeScore = parsed.predictedHomeScore,
                    predictedAwayScore = parsed.predictedAwayScore,
                    homeWinProb = parsed.homeWinProb,
                    awayWinProb = parsed.awayWinProb,
                    drawProb = parsed.drawProb,
                    keyAnalysis = parsed.keyAnalysis,
                    recentForm = parsed.recentForm,
                    keyPlayers = parsed.keyPlayers,
                    bettingTip = parsed.bettingTip
                )
                val newId = repository.insert(dbPrediction)
                // Update state with saved ID to disable saving twice
                _predictionUiState.value = PredictionUiState.Success(parsed, savedId = newId)
            }
        }
    }

    /**
     * Delete a saved prediction.
     */
    fun deleteSavedPrediction(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteById(id)
        }
    }

    /**
     * Clear all saved history.
     */
    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearHistory()
        }
    }
}

/**
 * Factory class to instantiate the MatchViewModel with context-initialized repository.
 */
class MatchViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MatchViewModel::class.java)) {
            val database = AppDatabase.getDatabase(application)
            val repository = MatchRepository(database.matchPredictionDao())
            @Suppress("UNCHECKED_CAST")
            return MatchViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
