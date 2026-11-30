package com.example.spaceexplorer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spaceexplorer.ui.model.Asteroid
import com.example.spaceexplorer.ui.state_holder.AsteroidListViewModel
import com.example.spaceexplorer.ui.theme.*
import com.example.spaceexplorer.ui.ui_elements.ErrorCard
import com.example.spaceexplorer.ui.ui_elements.LoadingView
import com.example.spaceexplorer.ui.ui_elements.SpaceCard

@Composable
fun AsteroidListScreen(
    onAsteroidClick: (String) -> Unit,
    viewModel: AsteroidListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Text(
            text = "☄️  Near-Earth Asteroids",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Upcoming close approaches from NASA NeoWs",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        HazardLegend()
        Spacer(modifier = Modifier.height(12.dp))

        if (state.isLoading && state.asteroids.isEmpty()) {
            LoadingView(message = "Recherche des astéroïdes géocroiseurs...")
        } else {
            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
            }
            state.errorMessage?.let { error ->
                ErrorCard(message = error, onRetry = { viewModel.loadAsteroids() })
                Spacer(modifier = Modifier.height(12.dp))
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.asteroids, key = { it.id }) { asteroid ->
                    AsteroidItem(
                        asteroid = asteroid,
                        onClick = { onAsteroidClick(asteroid.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun HazardLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendDot(color = DangerRed, label = "Potentially Hazardous")
        LegendDot(color = SafeGreen, label = "Safe")
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, shape = RoundedCornerShape(50))
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AsteroidItem(asteroid: Asteroid, onClick: () -> Unit) {
    val dangerColor = if (asteroid.isPotentiallyHazardous) DangerRed else SafeGreen
    val cardGradient = if (asteroid.isPotentiallyHazardous) {
        listOf(DangerRed.copy(alpha = 0.15f), SpaceSurface)
    } else {
        listOf(SpaceSurface, SpaceSurface)
    }

    SpaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        gradientColors = cardGradient
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = asteroid.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Close Approach: ${asteroid.closeApproachDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (asteroid.isPotentiallyHazardous) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = "Hazardous",
                    tint = DangerRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AsteroidStat(label = "Speed", value = "${"%,.0f".format(asteroid.relativeVelocityKmH)} km/h")
            AsteroidStat(label = "Distance", value = "${"%,.0f".format(asteroid.missDistanceKm)} km")
            AsteroidStat(label = "Diameter", value = "${"%.3f".format(asteroid.estimatedDiameterMinKm)}–${"%.3f".format(asteroid.estimatedDiameterMaxKm)} km")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dangerColor, RoundedCornerShape(50))
            )
            Text(
                text = if (asteroid.isPotentiallyHazardous) "Potentially Hazardous" else "No Immediate Threat",
                style = MaterialTheme.typography.labelSmall,
                color = dangerColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun AsteroidStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
