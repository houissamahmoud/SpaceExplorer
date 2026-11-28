package com.example.spaceexplorer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SpaceColorScheme = darkColorScheme(
    primary          = SpacePurple,
    onPrimary        = OnSpaceWhite,
    primaryContainer = SpaceSurface,
    secondary        = SpaceBlue,
    onSecondary      = OnSpaceWhite,
    tertiary         = SpaceCyan,
    background       = SpaceBackground,
    onBackground     = OnSpaceWhite,
    surface          = SpaceSurface,
    onSurface        = OnSpaceWhite,
    surfaceVariant   = SpaceSurfaceVar,
    onSurfaceVariant = OnSpaceMuted,
    error            = DangerRed
)

@Composable
fun SpaceExplorerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpaceColorScheme,
        typography  = Typography,
        content     = content
    )
}
