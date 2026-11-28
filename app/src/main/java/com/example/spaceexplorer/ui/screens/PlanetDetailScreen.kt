package com.example.spaceexplorer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spaceexplorer.ui.state_holder.PlanetData
import com.example.spaceexplorer.ui.theme.*
import com.example.spaceexplorer.ui.ui_elements.GradientCard
import com.example.spaceexplorer.ui.ui_elements.InfoRow
import com.example.spaceexplorer.ui.ui_elements.SpaceCard

@Composable
fun PlanetDetailScreen(planetId: String, onBack: () -> Unit) {
    val planet = PlanetData.findById(planetId)

    if (planet == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Planet not found")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
        Spacer(modifier = Modifier.height(80.dp))
    }
}
