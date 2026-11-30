package com.example.spaceexplorer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spaceexplorer.domain.model.Favorite
import com.example.spaceexplorer.ui.state_holder.FavoritesViewModel
import com.example.spaceexplorer.ui.theme.*
import com.example.spaceexplorer.ui.ui_elements.ErrorCard
import com.example.spaceexplorer.ui.ui_elements.LoadingView
import com.example.spaceexplorer.ui.ui_elements.SpaceCard

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, Planet, Asteroid

    // Recharger automatiquement les favoris locaux à chaque arrivée sur l'écran
    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }

    // États des dialogues
    var editingFavorite by remember { mutableStateOf<Favorite?>(null) }
    var noteInput by remember { mutableStateOf("") }
    var deletingFavorite by remember { mutableStateOf<Favorite?>(null) }

    val filteredList = remember(state.favorites, selectedFilter) {
        when (selectedFilter) {
            "Planet" -> state.favorites.filter { it.itemType.equals("Planet", ignoreCase = true) }
            "Asteroid" -> state.favorites.filter { it.itemType.equals("Asteroid", ignoreCase = true) }
            else -> state.favorites
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.userMessage) {
        state.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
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
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            // ── En-tête ────────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "Mes Favoris",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${state.favorites.size} favori(s) enregistré(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { viewModel.loadFavorites() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Actualiser",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Filtres de catégories ──────────────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { selectedFilter = "ALL" },
                    label = { Text("Tous (${state.favorites.size})") }
                )
                FilterChip(
                    selected = selectedFilter == "Planet",
                    onClick = { selectedFilter = "Planet" },
                    label = { Text("Planètes") }
                )
                FilterChip(
                    selected = selectedFilter == "Asteroid",
                    onClick = { selectedFilter = "Asteroid" },
                    label = { Text("Astéroïdes") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── États d'affichage ──────────────────────────────────────────────
            if (state.isLoading && state.favorites.isEmpty()) {
                LoadingView(message = "Chargement des favoris...")
            } else {
                if (state.isLoading || state.isActionLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                }
                state.errorMessage?.let { error ->
                    ErrorCard(
                        message = error,
                        onRetry = {
                            viewModel.clearErrorMessage()
                            viewModel.loadFavorites()
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (filteredList.isEmpty() && state.errorMessage == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "🌌", fontSize = 48.sp)
                            Text(
                                text = "Aucun favori enregistré",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ajoutez des planètes ou des astéroïdes depuis leurs fiches de détails.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredList, key = { it.id }) { favorite ->
                            FavoriteCard(
                                favorite = favorite,
                                onEditNote = {
                                    editingFavorite = favorite
                                    noteInput = favorite.note ?: ""
                                },
                                onDelete = {
                                    deletingFavorite = favorite
                                }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }

    // ── Boîte de dialogue : Modifier la note (UPDATE / PUT) ────────────────
    editingFavorite?.let { fav ->
        AlertDialog(
            onDismissRequest = { editingFavorite = null },
            title = {
                Text(
                    text = "Modifier la note de ${fav.name}",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ajoutez ou modifiez une note personnelle :",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Votre note") },
                        placeholder = { Text("Ex: Mission d'exploration prévue...") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateFavoriteNote(fav.id, noteInput.trim())
                        editingFavorite = null
                    }
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingFavorite = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    // ── Boîte de dialogue : Confirmation de suppression (DELETE) ─────────
    deletingFavorite?.let { fav ->
        AlertDialog(
            onDismissRequest = { deletingFavorite = null },
            title = {
                Text(
                    text = "Supprimer le favori ?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Êtes-vous sûr de vouloir retirer « ${fav.name} » de vos favoris ? Cette action est irréversible.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFavorite(fav.id, fav.name)
                        deletingFavorite = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Supprimer", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingFavorite = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun FavoriteCard(
    favorite: Favorite,
    onEditNote: () -> Unit,
    onDelete: () -> Unit
) {
    val isPlanet = favorite.itemType.equals("Planet", ignoreCase = true)
    val badgeColor = if (isPlanet) SpaceCyan else WarningOrange
    val iconEmoji = if (favorite.imageUrl.isNotBlank() && favorite.imageUrl.length <= 4) {
        favorite.imageUrl
    } else if (isPlanet) {
        "🪐"
    } else {
        "☄️"
    }

    SpaceCard(
        modifier = Modifier.fillMaxWidth(),
        gradientColors = listOf(SpaceSurfaceVar, SpaceSurface)
    ) {
        // En-tête de la carte
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = iconEmoji, fontSize = 28.sp)
                Column {
                    Text(
                        text = favorite.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (isPlanet) "Planète" else "Astéroïde",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Supprimer",
                    tint = DangerRed.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = favorite.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(10.dp))

        // Section Note
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📝 Note personnelle :",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                if (!favorite.note.isNullOrBlank()) {
                    Text(
                        text = favorite.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = "Aucune note pour le moment",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            IconButton(onClick = onEditNote) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Modifier la note",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (favorite.createdAt.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Enregistré le : ${favorite.createdAt.take(10)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}
