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
import com.example.spaceexplorer.ui.state_holder.FavoritesViewModel
import com.example.spaceexplorer.ui.state_holder.PlanetData
import com.example.spaceexplorer.ui.theme.*
import com.example.spaceexplorer.ui.ui_elements.GradientCard
import com.example.spaceexplorer.ui.ui_elements.InfoRow
import com.example.spaceexplorer.ui.ui_elements.SpaceCard

@Composable
fun PlanetDetailScreen(
    planetId: String,
    onBack: () -> Unit,
    favoritesViewModel: FavoritesViewModel = hiltViewModel()
) {
    val planet = PlanetData.findById(planetId)
    val favoritesState by favoritesViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(planetId) {
        favoritesViewModel.loadFavorites()
    }

    val existingFav = planet?.let { p ->
        favoritesState.favorites.find {
            it.nasaId == p.id && it.itemType.equals("Planet", ignoreCase = true)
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

    if (planet == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Planet not found")
        }
        return
    }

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
            // ── Hero section ─────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(SpacePurple.copy(alpha = 0.6f), SpaceBlue.copy(alpha = 0.3f), SpaceBackground),
                            radius = 600f
                        )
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
                            val existing = favoritesState.favorites.find { it.nasaId == planet.id }
                            if (existing != null) {
                                favoritesViewModel.deleteFavorite(existing.id, planet.name)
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
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(SpacePurple.copy(0.5f), SpaceBackground))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = planet.emoji, fontSize = 54.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = planet.name,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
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
                        contentColor = if (isFav) DangerRed else SpaceCyan
                    )
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = if (isFav) "Dans vos favoris (Modifier la note)" else "Ajouter aux favoris")
                }

                // Description
                GradientCard(modifier = Modifier.fillMaxWidth()) {
                    Text("About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(planet.description, style = MaterialTheme.typography.bodyMedium)
                }

                // Physical data
                SpaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("📐  Physical Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    InfoRow("Diameter", "%,.0f km".format(planet.diameterKm))
                    InfoRow("Distance from Sun", "%,.1f million km".format(planet.distanceFromSunMillionKm))
                    InfoRow("Moons", planet.moons.toString())
                }

                // Orbital data
                SpaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("🔄  Orbital Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    val rotLabel = if (planet.rotationPeriodDays < 0) "Rotation (retrograde)" else "Rotation Period"
                    InfoRow(rotLabel, "%.2f days".format(planet.rotationPeriodDays))
                    InfoRow("Revolution Period", "%.2f days".format(planet.revolutionPeriodDays))
                    val years = planet.revolutionPeriodDays / 365.25
                    InfoRow("Year Length", "%.2f Earth years".format(years))
                }

                // Fun fact
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(SpaceCyan.copy(0.25f), SpaceSurface)),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column {
                        Text("💡  Fun Fact", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(planet.funFact, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Dialogue d'ajout / mise à jour de favori
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Favori : ${planet.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ajoutez une note personnelle pour cette planète :",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note personnelle") },
                        placeholder = { Text("Ex: Ma planète préférée...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        favoritesViewModel.addFavorite(
                            nasaId = planet.id,
                            itemType = "Planet",
                            name = planet.name,
                            description = planet.description,
                            imageUrl = planet.emoji,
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
