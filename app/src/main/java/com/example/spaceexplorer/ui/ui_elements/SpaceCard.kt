package com.example.spaceexplorer.ui.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.spaceexplorer.ui.theme.SpacePurple
import com.example.spaceexplorer.ui.theme.SpaceSurface

@Composable
fun SpaceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    gradientColors: List<Color> = listOf(SpaceSurface, SpaceSurface),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(gradientColors),
                    shape = RoundedCornerShape(cornerRadius)
                )
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun GradientCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    SpaceCard(
        modifier = modifier,
        cornerRadius = cornerRadius,
        gradientColors = listOf(
            SpacePurple.copy(alpha = 0.4f),
            MaterialTheme.colorScheme.surface
        ),
        content = content
    )
}
