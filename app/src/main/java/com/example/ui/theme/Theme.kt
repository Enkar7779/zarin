package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ZarrinColorScheme = darkColorScheme(
    primary = ChampionshipGold,
    onPrimary = ObsidianVoid,
    primaryContainer = BronzeContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = ChampagneGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = ElevatedCharcoal,
    onSecondaryContainer = IvoryText,
    tertiary = EmeraldSuccess,
    onTertiary = ObsidianVoid,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldSuccess,
    background = ObsidianVoid,
    onBackground = IvoryText,
    surface = CarbonSlate,
    onSurface = IvoryText,
    surfaceVariant = GraphiteSurface,
    onSurfaceVariant = WarmMutedText,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianDeep,
    surfaceContainer = CarbonSlate,
    surfaceContainerHigh = GraphiteSurface,
    surfaceContainerHighest = ElevatedCharcoal,
    outline = SubtleDivider,
    outlineVariant = GoldBorderSubtle,
    error = CrimsonError,
    onError = ObsidianVoid,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

private val ZarrinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZarrinFitTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = ZarrinColorScheme,
            typography = AppTypography,
            shapes = ZarrinShapes,
            content = content
        )
    }
}
