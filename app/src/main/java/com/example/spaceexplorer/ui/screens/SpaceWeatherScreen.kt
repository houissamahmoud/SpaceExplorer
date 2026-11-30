package com.example.spaceexplorer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spaceexplorer.ui.model.SpaceEvent
import com.example.spaceexplorer.ui.model.SpaceEventType
import com.example.spaceexplorer.ui.state_holder.SpaceWeatherViewModel
import com.example.spaceexplorer.ui.theme.*
import com.example.spaceexplorer.ui.ui_elements.ErrorCard
import com.example.spaceexplorer.ui.ui_elements.LoadingView
import com.example.spaceexplorer.ui.ui_elements.SpaceCard

@Composable
fun SpaceWeatherScreen(
    viewModel: SpaceWeatherViewModel = hiltViewModel()
) {
    var selectedFilter by remember { mutableStateOf<SpaceEventType?>(null) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    val filteredEvents = remember(state.events, selectedFilter) {
        if (selectedFilter == null) {
            state.events
        } else {
            state.events.filter { it.type == selectedFilter }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Text(
            text = "🌞  Space Weather",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Solar activity & geomagnetic events from NASA DONKI",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Summary chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryChip("All", null, selectedFilter, SpacePurple) { selectedFilter = null }
            SummaryChip("Flares", SpaceEventType.SOLAR_FLARE, selectedFilter, WarningOrange) { selectedFilter = SpaceEventType.SOLAR_FLARE }
            SummaryChip("CME", SpaceEventType.CME, selectedFilter, SpaceBlue) { selectedFilter = SpaceEventType.CME }
            SummaryChip("Storms", SpaceEventType.GEOMAGNETIC_STORM, selectedFilter, DangerRed) { selectedFilter = SpaceEventType.GEOMAGNETIC_STORM }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLoading && state.events.isEmpty()) {
            LoadingView(message = "Analyse de la météo spatiale (DONKI)...")
        } else {
            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
            }
            state.errorMessage?.let { error ->
                ErrorCard(message = error, onRetry = { viewModel.loadEvents() })
                Spacer(modifier = Modifier.height(12.dp))
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredEvents, key = { it.id }) { event ->
                    SpaceEventCard(event = event)
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SummaryChip(
    label: String,
    type: SpaceEventType?,
    selected: SpaceEventType?,
    activeColor: Color,
    onClick: () -> Unit
) {
    val isSelected = type == selected
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = activeColor.copy(alpha = 0.3f),
            selectedLabelColor = activeColor,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
private fun SpaceEventCard(event: SpaceEvent) {
    val (emoji, color) = when (event.type) {
        SpaceEventType.SOLAR_FLARE       -> "☀️" to WarningOrange
        SpaceEventType.CME               -> "💨" to SpaceBlue
        SpaceEventType.GEOMAGNETIC_STORM -> "🌍" to DangerRed
    }

    SpaceCard(
        modifier = Modifier.fillMaxWidth(),
        gradientColors = listOf(color.copy(alpha = 0.12f), SpaceSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
                Column {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = event.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = color.copy(alpha = 0.2f)
            ) {
                Text(
                    text = event.intensity,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = event.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
