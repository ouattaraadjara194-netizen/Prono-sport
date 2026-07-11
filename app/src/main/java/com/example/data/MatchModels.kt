package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a sports match prediction saved in the Room database.
 */
@Entity(tableName = "match_predictions")
data class MatchPrediction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val homeTeam: String,
    val awayTeam: String,
    val sport: String,
    val league: String,
    val matchDate: String,
    val predictedHomeScore: Int,
    val predictedAwayScore: Int,
    val homeWinProb: Int,
    val awayWinProb: Int,
    val drawProb: Int,
    val keyAnalysis: String,
    val recentForm: String,
    val keyPlayers: String,
    val bettingTip: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Data class representing an upcoming match that the user can predict.
 */
data class UpcomingMatch(
    val id: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeIconUrl: String = "",
    val awayIconUrl: String = "",
    val league: String,
    val sport: String = "Football",
    val matchDate: String,
    val status: String = "À venir"
)
