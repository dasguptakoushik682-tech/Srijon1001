package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Guitarverse Studio Palette (exact user specification)
val StudioBg = Color(0xFF080810)
val StudioBgSecondary = Color(0xFF121225)
val StudioCard = Color(0xFF19192B)
val StudioCardElevated = Color(0xFF212138)
val StudioOutline = Color(0xFF332D4F)
val StudioOutlineGlow = Color(0xFF7B3FB8)

val AccentPrimary = Color(0xFF9D4EDD)
val AccentNeon = Color(0xFFBF40FF)
val AccentSecondary = Color(0xFF6C2BD9)
val AccentGold = Color(0xFFF5C542)
val AccentGoldSoft = Color(0xFFFFE28A)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB8B8CC)
val TextMuted = Color(0xFF8383A0)

val StatusSuccess = Color(0xFF22C55E)
val StatusError = Color(0xFFEF4444)
val StatusWarning = Color(0xFFF59E0B)

object StudioGradients {
    val PurpleButton = Brush.horizontalGradient(
        listOf(AccentSecondary, AccentPrimary, AccentNeon)
    )
    val HeroOverlay = Brush.verticalGradient(
        colors = listOf(
            Color(0x55080810),
            Color(0xB8080810),
            StudioBg
        )
    )
    val GlassCard = Brush.linearGradient(
        colors = listOf(
            Color(0xE61E1B33),
            Color(0xCC121225)
        )
    )
    val SupremeBorder = Brush.linearGradient(
        colors = listOf(AccentNeon, AccentGold, AccentPrimary, AccentGoldSoft)
    )
    val SupremeSurface = Brush.linearGradient(
        colors = listOf(
            Color(0xFF26183D),
            Color(0xFF19192B),
            Color(0xFF241E22)
        )
    )
    val StudioAmbient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF140B29),
            StudioBg,
            StudioBgSecondary
        )
    )
}
