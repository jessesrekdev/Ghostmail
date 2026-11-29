package com.jessedev.ghostmail.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GhostMailColorScheme = darkColorScheme(
    primary = GhostViolet,
    onPrimary = GhostTextPrimary,
    primaryContainer = GhostBgSurfaceVariant,
    onPrimaryContainer = GhostCyan,
    secondary = GhostCyan,
    onSecondary = GhostBgVoid,
    secondaryContainer = GhostBgCard,
    onSecondaryContainer = GhostTextPrimary,
    background = GhostBgVoid,
    onBackground = GhostTextPrimary,
    surface = GhostBgSurface,
    onSurface = GhostTextPrimary,
    surfaceVariant = GhostBgSurfaceVariant,
    onSurfaceVariant = GhostTextSecondary,
    outline = GhostBorder,
    error = GhostRed,
    onError = GhostTextPrimary
)

@Composable
fun GhostMailTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GhostMailColorScheme,
        content = content
    )
}
