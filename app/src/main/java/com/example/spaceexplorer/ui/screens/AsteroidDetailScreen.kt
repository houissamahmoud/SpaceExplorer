package com.example.spaceexplorer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spaceexplorer.ui.state_holder.AsteroidDetailViewModel
import com.example.spaceexplorer.ui.state_holder.FavoritesViewModel
import com.example.spaceexplorer.ui.theme.*
import com.example.spaceexplorer.ui.ui_elements.ErrorCard
import com.example.spaceexplorer.ui.ui_elements.GradientCard
import com.example.spaceexplorer.ui.ui_elements.InfoRow
import com.example.spaceexplorer.ui.ui_elements.LoadingView
import com.example.spaceexplorer.ui.ui_elements.SpaceCard

@Composable
fun AsteroidDetailScreen(
    asteroidId: String,
    onBack: () -> Unit,
    viewModel: AsteroidDetailViewModel = hiltViewModel(),
    favoritesViewModel: FavoritesViewModel = hiltViewModel()
) {
    LaunchedEffect(asteroidId) {
        viewModel.loadAsteroid(asteroidId)
        favoritesViewModel.loadFavorites()
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val favoritesState by favoritesViewModel.state.collectAsStateWithLifecycle()
    val asteroid = state.asteroid

    val existingFav = asteroid?.let { a ->
        favoritesState.favorites.find {
            it.nasaId == a.id && it.itemType.equals("Asteroid", ignoreCase = true)
        }
    }
    val isFav = existingFav != null

    var showAddDialog by remember { mutableStateOf(false) }
    var noteInput by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(favoritesState.userMessage) {
        favoritesState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            favoritesViewModel.clearUserMessage()
        }
    }

    LaunchedEffect(favoritesState.errorMessage) {
        favoritesState.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            favoritesViewModel.clearErrorMessage()
        }
    }

    if (state.isLoading && asteroid == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LoadingView(message = "Chargement des détails de l'astéroïde...")
        }
        return
    }

    if (asteroid == null) {
        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ErrorCard(
                    message = state.errorMessage ?: "Astéroïde introuvable",
                    onRetry = { viewModel.loadAsteroid(asteroidId) }
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBack) {
                    Text("Retour")
                }
            }
        }
        return
    }

    val dangerColor = if (asteroid.isPotentiallyHazardous) DangerRed else SafeGreen

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Top bar ──────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Brush.verticalGradient(listOf(SpaceBlue.copy(alpha = 0.7f), SpaceBackground))
                    )
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                // Bouton Favoris
                IconButton(
                    onClick = {
                        if (!isFav) {
                            showAddDialog = true
                        } else {
                            val existing = favoritesState.favorites.find { it.nasaId == asteroid.id }
                            if (existing != null) {
                                favoritesViewModel.deleteFavorite(existing.id, asteroid.name)
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(SpaceSurface.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favori",
                        tint = if (isFav) DangerRed else Color.White
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "☄️", fontSize = 56.sp)
                    Text(
                        text = asteroid.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                if (asteroid.isPotentiallyHazardous) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .background(DangerRed.copy(alpha = 0.85f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Text("Potentially Hazardous", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Bouton d'action Favoris
                OutlinedButton(
                    onClick = {
                        noteInput = existingFav?.note ?: ""
                        showAddDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isFav) DangerRed else SpacePurpleLight
                    )
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = if (isFav) "Dans vos favoris (Modifier la note)" else "Ajouter cet astéroïde aux favoris")
                }

                // Status badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(dangerColor, RoundedCornerShape(50))
                    )
                    Text(
                        text = if (asteroid.isPotentiallyHazardous) "Potentially Hazardous Asteroid" else "Non-Hazardous Asteroid",
                        color = dangerColor,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Close Approach
                GradientCard(modifier = Modifier.fillMaxWidth()) {
                    Text("📅  Close Approach", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    InfoRow("Date", asteroid.closeApproachDate)
                }

                // Orbital Data
                SpaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("🛸  Orbital Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    InfoRow("Relative Velocity", "%,.0f km/h".format(asteroid.relativeVelocityKmH))
                    InfoRow("Miss Distance", "%,.0f km".format(asteroid.missDistanceKm))
                    val moonDist = if (asteroid.missDistanceKm > 0) asteroid.missDistanceKm / 384_400 else 0.0
                    InfoRow("Miss Distance (Lunar)", "%.2f Lunar Distances".format(moonDist))
                }

                // Physical Characteristics
                SpaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("📏  Physical Characteristics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    InfoRow("Min Diameter", "${"%.3f".format(asteroid.estimatedDiameterMinKm)} km")
                    InfoRow("Max Diameter", "${"%.3f".format(asteroid.estimatedDiameterMaxKm)} km")
                    InfoRow("Avg Diameter", "%.3f km".format((asteroid.estimatedDiameterMinKm + asteroid.estimatedDiameterMaxKm) / 2))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Dialogue d'ajout / mise à jour de favori
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Favori : ${asteroid.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ajoutez une note personnelle pour cet astéroïde :",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note personnelle") },
                        placeholder = { Text("Ex: Risque de collision, date de suivi...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val desc = "Astéroïde géocroiseur. Vitesse: ${"%,.0f".format(asteroid.relativeVelocityKmH)} km/h. " +
                                (if (asteroid.isPotentiallyHazardous) "Potentiellement dangereux" else "Non dangereux")
                        favoritesViewModel.addFavorite(
                            nasaId = asteroid.id,
                            itemType = "Asteroid",
                            name = asteroid.name,
                            description = desc,
                            imageUrl = "☄️",
                            note = noteInput.trim()
                        )
                        showAddDialog = false
                    }
                ) {
                    Text("Enregistrer dans mes favoris")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
