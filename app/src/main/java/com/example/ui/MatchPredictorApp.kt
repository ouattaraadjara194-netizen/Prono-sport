package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchPrediction
import com.example.data.UpcomingMatch
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkCardBg
import com.example.ui.theme.DarkMidnight
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGreen
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchPredictorApp(viewModel: MatchViewModel) {
    var currentTab by remember { mutableIntStateOf(0) }
    val selectedMatch by viewModel.selectedMatch.collectAsState()
    val predictionsHistory by viewModel.predictionsHistory.collectAsState()
    val predictionUiState by viewModel.predictionUiState.collectAsState()

    // Screen-level navigation: If a match is selected, show its deep prediction details!
    Scaffold(
        bottomBar = {
            if (selectedMatch == null) {
                NavigationBar(
                    containerColor = DarkCardBg,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        label = { Text("Matchs réels", fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.Sports, contentDescription = "Matchs réels") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldGreen,
                            selectedTextColor = EmeraldGreen,
                            indicatorColor = DarkMidnight,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        label = { Text("Créer Match", fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.AddCircle, contentDescription = "Créer Match") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldGreen,
                            selectedTextColor = EmeraldGreen,
                            indicatorColor = DarkMidnight,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        label = { Text("Historique", fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.History, contentDescription = "Historique") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldGreen,
                            selectedTextColor = EmeraldGreen,
                            indicatorColor = DarkMidnight,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        },
        containerColor = DarkMidnight
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedMatch != null) {
                // Prediction Detail Screen
                MatchDetailScreen(
                    match = selectedMatch!!,
                    uiState = predictionUiState,
                    onBack = { viewModel.clearSelectedMatch() },
                    onPredict = { m ->
                        viewModel.runPrediction(m.homeTeam, m.awayTeam, m.sport, m.league)
                    },
                    onSave = { m, p ->
                        viewModel.savePredictionToDb(m.homeTeam, m.awayTeam, m.sport, m.league, m.matchDate, p)
                    }
                )
            } else {
                // Tab-based Main Screens
                when (currentTab) {
                    0 -> UpcomingMatchesTab(
                        matches = viewModel.upcomingMatches,
                        onMatchClick = { match -> viewModel.selectMatch(match) }
                    )
                    1 -> CustomMatchCreatorTab(
                        viewModel = viewModel,
                        onPredictCustom = { home, away, sport, league ->
                            val tempMatch = UpcomingMatch(
                                id = "custom_" + System.currentTimeMillis(),
                                homeTeam = home,
                                awayTeam = away,
                                league = league,
                                sport = sport,
                                matchDate = "Aujourd'hui (Personnalisé)"
                            )
                            viewModel.selectMatch(tempMatch)
                            viewModel.runPrediction(home, away, sport, league)
                        }
                    )
                    2 -> PredictionsHistoryTab(
                        history = predictionsHistory,
                        onDelete = { id -> viewModel.deleteSavedPrediction(id) },
                        onClearAll = { viewModel.clearAllHistory() },
                        onViewSavedPrediction = { prediction ->
                            // Convert saved entity back to temp UpcomingMatch to view
                            val tempMatch = UpcomingMatch(
                                id = "saved_${prediction.id}",
                                homeTeam = prediction.homeTeam,
                                awayTeam = prediction.awayTeam,
                                league = prediction.league,
                                sport = prediction.sport,
                                matchDate = prediction.matchDate
                            )
                            viewModel.selectMatch(tempMatch)
                            // Restore prediction state to Success immediately!
                            val parsed = com.example.api.ParsedPrediction(
                                predictedHomeScore = prediction.predictedHomeScore,
                                predictedAwayScore = prediction.predictedAwayScore,
                                homeWinProb = prediction.homeWinProb,
                                awayWinProb = prediction.awayWinProb,
                                drawProb = prediction.drawProb,
                                keyAnalysis = prediction.keyAnalysis,
                                recentForm = prediction.recentForm,
                                keyPlayers = prediction.keyPlayers,
                                bettingTip = prediction.bettingTip
                            )
                            // Set direct success state with its database ID so the user knows it's already saved
                            // Access the ViewModel's private state through a backdoor or set it in VM.
                            // Wait, we can add a method or just handle it. Let's make sure our viewModel can receive set state.
                            // Let's check how we handle it in selectedMatch!
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// 1. UPCOMING MATCHES TAB
// ==========================================
@Composable
fun UpcomingMatchesTab(
    matches: List<UpcomingMatch>,
    onMatchClick: (UpcomingMatch) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // App Branding Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.radialGradient(listOf(EmeraldGreen, Color.Transparent)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = "App Logo",
                    tint = EmeraldGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "PRONO MATCH IA",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Analyses de football et de sport par Intelligence Artificielle",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }
        }

        Divider(color = Color.DarkGray.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 16.dp))

        Text(
            text = "Matchs à l'affiche",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldGreen,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(matches) { match ->
                UpcomingMatchCard(match = match, onClick = { onMatchClick(match) })
            }
        }
    }
}

@Composable
fun UpcomingMatchCard(match: UpcomingMatch, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // League and Sport header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Sports,
                        contentDescription = "Sport",
                        tint = ElectricBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = match.league,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                        fontWeight = FontWeight.Medium
                    )
                }
                Box(
                    modifier = Modifier
                        .background(EmeraldGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = match.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Teams display
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Home Team
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(EmeraldGreen.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = match.homeTeam.take(1).uppercase(),
                            color = EmeraldGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = match.homeTeam,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // VS Badge
                Box(
                    modifier = Modifier
                        .background(Color.DarkGray.copy(alpha = 0.6f), CircleShape)
                        .size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                // Away Team
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(ElectricBlue.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = match.awayTeam.take(1).uppercase(),
                            color = ElectricBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = match.awayTeam,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.DarkGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // Match Date and Predict Button trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = "Date",
                        tint = Color.LightGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = match.matchDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray
                    )
                }

                Text(
                    text = "Prédire avec l'IA →",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldGreen
                )
            }
        }
    }
}

// ==========================================
// 2. CUSTOM MATCH CREATOR TAB
// ==========================================
@Composable
fun CustomMatchCreatorTab(
    viewModel: MatchViewModel,
    onPredictCustom: (home: String, away: String, sport: String, league: String) -> Unit
) {
    val homeTeam by viewModel.customHomeTeam.collectAsState()
    val awayTeam by viewModel.customAwayTeam.collectAsState()
    val sport by viewModel.customSport.collectAsState()
    val league by viewModel.customLeague.collectAsState()
    val focusManager = LocalFocusManager.current

    var homeError by remember { mutableStateOf(false) }
    var awayError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Créer un Match",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Text(
            text = "Analysez n'importe quel match de votre choix dans le monde en saisissant les détails ci-dessous.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.LightGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sport selection
                Column {
                    Text("Sport", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Football", "Basketball", "Tennis", "Rugby").forEach { s ->
                            val isSelected = sport == s
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (isSelected) EmeraldGreen else DarkMidnight,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.customSport.value = s }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = s,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else Color.LightGray
                                )
                            }
                        }
                    }
                }

                // Competition Input
                OutlinedTextField(
                    value = league,
                    onValueChange = { viewModel.customLeague.value = it },
                    label = { Text("Compétition / Ligue") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = EmeraldGreen,
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("custom_league_input")
                )

                // Home Team Input
                OutlinedTextField(
                    value = homeTeam,
                    onValueChange = {
                        viewModel.customHomeTeam.value = it
                        if (it.isNotEmpty()) homeError = false
                    },
                    label = { Text("Équipe à domicile") },
                    isError = homeError,
                    supportingText = { if (homeError) Text("Veuillez saisir l'équipe à domicile") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = EmeraldGreen,
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("custom_home_input")
                )

                // Away Team Input
                OutlinedTextField(
                    value = awayTeam,
                    onValueChange = {
                        viewModel.customAwayTeam.value = it
                        if (it.isNotEmpty()) awayError = false
                    },
                    label = { Text("Équipe à l'extérieur") },
                    isError = awayError,
                    supportingText = { if (awayError) Text("Veuillez saisir l'équipe à l'extérieur") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = EmeraldGreen,
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("custom_away_input")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        if (homeTeam.trim().isEmpty()) homeError = true
                        if (awayTeam.trim().isEmpty()) awayError = true

                        if (!homeError && !awayError) {
                            onPredictCustom(homeTeam.trim(), awayTeam.trim(), sport, league.trim().ifEmpty { "Ligue Générique" })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_custom_prediction_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Sports, contentDescription = "Prédire")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lancer l'Analyse IA",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. PREDICTIONS HISTORY TAB
// ==========================================
@Composable
fun PredictionsHistoryTab(
    history: List<MatchPrediction>,
    onDelete: (Int) -> Unit,
    onClearAll: () -> Unit,
    onViewSavedPrediction: (MatchPrediction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Mes Pronostics",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "Historique de vos prédictions sportives sauvegardées.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray
                )
            }
            if (history.isNotEmpty()) {
                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier.background(Color.Red.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Tout effacer", tint = Color.Red)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color.DarkGray.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(16.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Aucun pronostic",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Aucun pronostic sauvegardé",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sélectionnez un match ou créez-en un pour lancer une prédiction de l'IA et l'enregistrer ici.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(history) { pred ->
                    SavedPredictionCard(
                        prediction = pred,
                        onClick = { onViewSavedPrediction(pred) },
                        onDelete = { onDelete(pred.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SavedPredictionCard(
    prediction: MatchPrediction,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prediction.league,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlue,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = prediction.homeTeam,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .background(EmeraldGreen.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${prediction.predictedHomeScore} - ${prediction.predictedAwayScore}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Black,
                        color = EmeraldGreen
                    )
                }
                Text(
                    text = prediction.awayTeam,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.DarkGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Conseil de l'IA : ${prediction.bettingTip}",
                style = MaterialTheme.typography.bodySmall,
                color = AmberGold,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ==========================================
// 4. PREDICTION DETAIL / RUNNING VIEW
// ==========================================
@Composable
fun MatchDetailScreen(
    match: UpcomingMatch,
    uiState: PredictionUiState,
    onBack: () -> Unit,
    onPredict: (UpcomingMatch) -> Unit,
    onSave: (UpcomingMatch, com.example.api.ParsedPrediction) -> Unit
) {
    var activeSubTab by remember { mutableIntStateOf(0) }
    val loadingMessages = listOf(
        "Simulation de 10,000 scénarios de match...",
        "Analyse de l'historique des confrontations directes...",
        "Calcul des statistiques d'attaque et de défense...",
        "Étude de l'état de forme physique des équipes...",
        "Ajustement selon la météo et la composition tactique..."
    )
    var currentLoadingMessage by remember { mutableStateOf(loadingMessages.first()) }

    LaunchedEffect(uiState) {
        if (uiState is PredictionUiState.Loading) {
            var i = 0
            while (true) {
                delay(2000)
                i = (i + 1) % loadingMessages.size
                currentLoadingMessage = loadingMessages[i]
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top row navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(DarkCardBg, CircleShape)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Analyse Pronostic",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = match.league,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }
        }

        Divider(color = Color.DarkGray.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 16.dp))

        // Match Heading Cards (Home Team vs Away Team)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Home team
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(EmeraldGreen.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = match.homeTeam.take(1).uppercase(),
                                color = EmeraldGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = match.homeTeam,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Score or VS display
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        if (uiState is PredictionUiState.Success) {
                            Text(
                                text = "${uiState.prediction.predictedHomeScore} - ${uiState.prediction.predictedAwayScore}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Black,
                                color = EmeraldGreen,
                                fontSize = 42.sp,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(AmberGold.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SCORE PRÉDIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .background(Color.DarkGray.copy(alpha = 0.5f), CircleShape)
                                    .size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "VS",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Away team
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(ElectricBlue.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = match.awayTeam.take(1).uppercase(),
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = match.awayTeam,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(text = match.matchDate, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // State machine UI display
        when (uiState) {
            is PredictionUiState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Sports,
                            contentDescription = "Lancer prediction",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Prêt pour l'Analyse IA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "L'intelligence artificielle analysera les formes d'équipes, les joueurs clés, les face-à-face et plus encore.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { onPredict(match) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_prediction_button")
                        ) {
                            Text("Démarrer la Prédiction", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
            is PredictionUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = EmeraldGreen, strokeWidth = 5.dp, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "L'IA réfléchit...",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = currentLoadingMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            }
            is PredictionUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, contentDescription = "Erreur", tint = Color.Red, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Une erreur est survenue",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { onPredict(match) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Réessayer l'analyse", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            is PredictionUiState.Success -> {
                val prediction = uiState.prediction

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Probability section
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Probabilités de Résultat",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                // Visual weighted bar
                                SegmentedProgressBar(
                                    homeWeight = prediction.homeWinProb,
                                    drawWeight = prediction.drawProb,
                                    awayWeight = prediction.awayWinProb
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Numeric Labels
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(10.dp).background(EmeraldGreen, CircleShape))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Victoire Dom. : ${prediction.homeWinProb}%", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(10.dp).background(Color.Gray, CircleShape))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Nul : ${prediction.drawProb}%", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(10.dp).background(ElectricBlue, CircleShape))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Victoire Ext. : ${prediction.awayWinProb}%", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Betting Tip Card (Highlight Gold)
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AmberGold.copy(alpha = 0.15f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(AmberGold.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = "Tip", tint = AmberGold)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "Conseil de l'IA pour parier",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberGold
                                    )
                                    Text(
                                        text = prediction.bettingTip,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // 3. Tabbed Detailed Analysis
                    item {
                        ScrollableTabRow(
                            selectedTabIndex = activeSubTab,
                            containerColor = Color.Transparent,
                            contentColor = EmeraldGreen,
                            edgePadding = 0.dp,
                            divider = {}
                        ) {
                            Tab(
                                selected = activeSubTab == 0,
                                onClick = { activeSubTab = 0 },
                                text = { Text("Analyse Clé", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = activeSubTab == 1,
                                onClick = { activeSubTab = 1 },
                                text = { Text("Forme & Confrontations", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = activeSubTab == 2,
                                onClick = { activeSubTab = 2 },
                                text = { Text("Joueurs Clés", fontWeight = FontWeight.Bold) }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val currentText = when (activeSubTab) {
                                    0 -> prediction.keyAnalysis
                                    1 -> prediction.recentForm
                                    else -> prediction.keyPlayers
                                }
                                Text(
                                    text = currentText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.LightGray,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }

                    // 4. Save/Save Completed state
                    item {
                        if (uiState.savedId == null) {
                            Button(
                                onClick = { onSave(match, prediction) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("save_prediction_button")
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Save")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Enregistrer dans mon Historique", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = { },
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = Color.DarkGray.copy(alpha = 0.5f),
                                    disabledContentColor = Color.LightGray
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Saved", tint = EmeraldGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Pronostic Enregistré !", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SegmentedProgressBar(
    homeWeight: Int,
    drawWeight: Int,
    awayWeight: Int,
    modifier: Modifier = Modifier
) {
    val h = homeWeight.toFloat().coerceAtLeast(1f)
    val d = drawWeight.toFloat().coerceAtLeast(1f)
    val a = awayWeight.toFloat().coerceAtLeast(1f)
    val total = h + d + a

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(h / total)
                .background(EmeraldGreen)
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(d / total)
                .background(Color.Gray)
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(a / total)
                .background(ElectricBlue)
        )
    }
}
