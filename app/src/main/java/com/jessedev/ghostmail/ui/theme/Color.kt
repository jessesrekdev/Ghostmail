package com.jessedev.ghostmail.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// GhostMail Nocturnal Cyber-Glass Palette
val GhostBgVoid = Color(0xFF090616)
val GhostBgDeep = Color(0xFF0D0A22)
val GhostBgSurface = Color(0xFF140F2E)
val GhostBgSurfaceVariant = Color(0xFF1B143D)
val GhostBgCard = Color(0xFF161033)
val GhostBgCardHover = Color(0xFF1E1644)

// Glowing Neon Borders
val GhostBorder = Color(0xFF2E2258)
val GhostBorderActive = Color(0xFF7B2CBF)
val GhostBorderCyan = Color(0xFF00D2FF)

// Accents & Neon Highlights
val GhostViolet = Color(0xFF8A3FFC)
val GhostVioletDark = Color(0xFF6929C4)
val GhostVioletLight = Color(0xFFA56EFF)
val GhostCyan = Color(0xFF00D2FF)
val GhostGreenActive = Color(0xFF00E676)
val GhostStarYellow = Color(0xFFFFB300)
val GhostRed = Color(0xFFFF3B30)

// Brand Avatars
val BrandSpotify = Color(0xFF1DB954)
val BrandDiscord = Color(0xFF5865F2)
val BrandGoogle = Color(0xFFEA4335)
val BrandGitHub = Color(0xFF24292E)
val BrandTwitter = Color(0xFF1DA1F2)

// Typography Colors
val GhostTextPrimary = Color(0xFFFFFFFF)
val GhostTextSecondary = Color(0xFF9E97C2)
val GhostTextMuted = Color(0xFF6C6393)
val GhostTextDim = Color(0xFF4E4770)

// Pill & Glass Surfaces
val GhostGlassCard = Color(0xCC161033)
val GhostPillActive = Color(0xFF7B2CBF)
val GhostPillInactive = Color(0x661F1746)

// Gradient Brushes
val GhostPrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF7B2CBF), Color(0xFF9D4EDD), Color(0xFF00D2FF))
)

val GhostCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF1A133D), Color(0xFF120C2B))
)

val GhostHeaderGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF19113B), Color(0xFF090616))
)

val GhostAccentGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF8A3FFC), Color(0xFF00D2FF))
)
