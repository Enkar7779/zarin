package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Luxury Gold & Obsidian Palette
val ObsidianVoid = Color(0xFF0A0A0C)
val ObsidianDeep = Color(0xFF0F0F13)
val CarbonSlate = Color(0xFF15151A)
val GraphiteSurface = Color(0xFF1E1E25)
val ElevatedCharcoal = Color(0xFF26262F)

val ChampionshipGold = Color(0xFFD4AF37)
val ChampagneGold = Color(0xFFF2D06B)
val AntiqueGold = Color(0xFFA67C1E)
val BronzeContainer = Color(0xFF2A220F)
val GoldBorderSubtle = Color(0x38D4AF37)
val GoldBorderStrong = Color(0x88F2D06B)

val IvoryText = Color(0xFFF5F2EB)
val WarmMutedText = Color(0xFFA4A096)
val SubtleDivider = Color(0xFF2A2A32)

val EmeraldSuccess = Color(0xFF4ADE80)
val EmeraldContainer = Color(0xFF102A1A)
val AmberWarning = Color(0xFFFBBF24)
val CrimsonError = Color(0xFFF87171)
val CrimsonContainer = Color(0xFF2E1214)
val InfoBlueGold = Color(0xFF60A5FA)

val GoldGradientBrush = Brush.linearGradient(
    colors = listOf(ChampagneGold, ChampionshipGold, AntiqueGold)
)

val GoldSoftGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0x33F2D06B), Color(0x14D4AF37))
)

val ObsidianCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF1C1C22), Color(0xFF131317))
)

val ObsidianHeroScrim = Brush.verticalGradient(
    colors = listOf(Color(0x330A0A0C), Color(0xAA0A0A0C), Color(0xF50A0A0C))
)
