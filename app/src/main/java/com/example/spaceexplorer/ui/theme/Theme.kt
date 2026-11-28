package com.example.spaceexplorer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SpaceColorScheme = darkColorScheme(
    primary = SpacePurple,
    secondary = SpaceBlue,
    background = SpaceBackground,
    surface = SpaceBlue
)

@Composable
fun SpaceExplorerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpaceColorScheme,
        content = content
    )
}
