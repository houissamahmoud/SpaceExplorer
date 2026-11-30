package com.example.spaceexplorer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.example.spaceexplorer.domain.model.Apod
import com.example.spaceexplorer.ui.state_holder.HomeViewModel
import com.example.spaceexplorer.ui.theme.*
import com.example.spaceexplorer.ui.ui_elements.ErrorCard
import com.example.spaceexplorer.ui.ui_elements.GradientCard
import com.example.spaceexplorer.ui.ui_elements.LoadingView
import com.example.spaceexplorer.ui.ui_elements.SectionHeader
import com.example.spaceexplorer.ui.ui_elements.SpaceCard

@Composable
fun HomeScreen(
    onNavigateToAsteroids: () -> Unit,
    onNavigateToWeather: () -> Unit,
    onNavigateToPlanets: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val apodState by viewModel.apodState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────
        HeaderBanner()

        // ── APOD card ─────────────────────────────────────────────────────
        SectionHeader(title = "Astronomy Picture of the Day", icon = Icons.Filled.Star)

        if (apodState.isLoading && apodState.apod == null) {
            LoadingView(message = "Chargement de l'APOD NASA...")
        } else {
            if (apodState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            apodState.errorMessage?.let { error ->
                ErrorCard(message = error, onRetry = { viewModel.loadApod() })
            }
            apodState.apod?.let { apod ->
                ApodCard(apod = apod)
            }
        }

        // ── Quick access cards ────────────────────────────────────────────
        SectionHeader(title = "Explore", icon = Icons.Filled.GridView)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickAccessCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                icon = Icons.Filled.Star,
                title = "Asteroids",
                subtitle = "Near-Earth objects",
                gradient = listOf(SpaceBlue.copy(alpha = 0.5f), SpaceSurface),
                onClick = onNavigateToAsteroids
            )
            QuickAccessCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                icon = Icons.Filled.Thunderstorm,
                title = "Space Weather",
                subtitle = "Solar activity",
                gradient = listOf(SpacePurple.copy(alpha = 0.5f), SpaceSurface),
                onClick = onNavigateToWeather
            )
        }
        QuickAccessCard(
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Filled.Public,
            title = "Planets",
            subtitle = "Explore the 8 planets of our Solar System",
            gradient = listOf(SpaceCyan.copy(alpha = 0.4f), SpaceSurface),
            onClick = onNavigateToPlanets
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun HeaderBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(SpacePurple, SpaceBlue, SpaceCyan)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🚀",
                fontSize = 36.sp
            )
            Text(
                text = "Space Explorer",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Discover the Universe",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun ApodCard(apod: Apod) {
    GradientCard(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.radialGradient(
                        listOf(SpaceBlue.copy(alpha = 0.6f), SpaceBackground)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (apod.url.isNotBlank() && apod.mediaType != "video") {
                SubcomposeAsyncImage(
                    model = apod.url,
                    contentDescription = apod.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🌌", fontSize = 48.sp)
                                Text(
                                    text = apod.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🌌", fontSize = 48.sp)
                    Text(
                        text = apod.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = apod.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = apod.date,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = apod.explanation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        apod.copyright?.let { copyright ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "© $copyright",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickAccessCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    SpaceCard(
        modifier = modifier.clickable { onClick() },
        gradientColors = gradient
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}
