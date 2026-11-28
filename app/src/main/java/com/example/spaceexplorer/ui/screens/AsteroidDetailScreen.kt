package com.example.spaceexplorer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spaceexplorer.ui.state_holder.AsteroidDetailViewModel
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
    viewModel: AsteroidDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(asteroidId) {
        viewModel.loadAsteroid(asteroidId)
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val asteroid = state.asteroid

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

    Column(
        modifier = Modifier
            .fillMaxSize()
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
        Spacer(modifier = Modifier.height(80.dp))
    }
}
