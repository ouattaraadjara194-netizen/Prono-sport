package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class MatchRepository(private val dao: MatchPredictionDao) {

    // Fetch all predictions from the Room DB
    val allPredictions: Flow<List<MatchPrediction>> = dao.getAllPredictions()

    // Insert a new prediction
    suspend fun insert(prediction: MatchPrediction): Long {
        return dao.insertPrediction(prediction)
    }

    // Delete a prediction by ID
    suspend fun deleteById(id: Int) {
        dao.deletePredictionById(id)
    }

    // Clear all history
    suspend fun clearHistory() {
        dao.clearAllPredictions()
    }

    /**
     * Get a list of high-profile, real-world upcoming fixtures.
     * Hardcoded for July 2026 to provide a rich starting dataset.
     */
    fun getUpcomingMatches(): List<UpcomingMatch> {
        return listOf(
            UpcomingMatch(
                id = "m1",
                homeTeam = "Paris Saint-Germain",
                awayTeam = "Olympique de Marseille",
                league = "Ligue 1 (France)",
                sport = "Football",
                matchDate = "11 Juillet 2026 - 21:00"
            ),
            UpcomingMatch(
                id = "m2",
                homeTeam = "Real Madrid",
                awayTeam = "FC Barcelone",
                league = "La Liga (Espagne)",
                sport = "Football",
                matchDate = "12 Juillet 2026 - 20:45"
            ),
            UpcomingMatch(
                id = "m3",
                homeTeam = "Manchester City",
                awayTeam = "Liverpool FC",
                league = "Premier League (Angleterre)",
                sport = "Football",
                matchDate = "12 Juillet 2026 - 17:30"
            ),
            UpcomingMatch(
                id = "m4",
                homeTeam = "Bayern Munich",
                awayTeam = "Borussia Dortmund",
                league = "Bundesliga (Allemagne)",
                sport = "Football",
                matchDate = "13 Juillet 2026 - 18:30"
            ),
            UpcomingMatch(
                id = "m5",
                homeTeam = "AC Milan",
                awayTeam = "Inter Milan",
                league = "Serie A (Italie)",
                sport = "Football",
                matchDate = "14 Juillet 2026 - 20:45"
            ),
            UpcomingMatch(
                id = "m6",
                homeTeam = "LA Lakers",
                awayTeam = "Boston Celtics",
                league = "NBA (USA)",
                sport = "Basketball",
                matchDate = "13 Juillet 2026 - 02:00"
            )
        )
    }
}
