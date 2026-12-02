package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RajputanaColorScheme = darkColorScheme(
    primary = ImperialGold,
    onPrimary = MidnightNavy,
    primaryContainer = ElevatedNavy,
    onPrimaryContainer = BrightGold,
    secondary = WarmAmber,
    onSecondary = MidnightNavy,
    secondaryContainer = RoyalSlate,
    onSecondaryContainer = IvoryParchment,
    tertiary = RoyalEmerald,
    onTertiary = MidnightNavy,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = RoyalEmerald,
    background = MidnightNavy,
    onBackground = IvoryParchment,
    surface = ObsidianIndigo,
    onSurface = IvoryParchment,
    surfaceVariant = RoyalSlate,
    onSurfaceVariant = SandstoneMuted,
    outline = GoldBorderSubtle,
    outlineVariant = AntiqueBronze,
    error = RubyCrimson,
    onError = IvoryParchment,
    errorContainer = CrimsonContainer,
    onErrorContainer = RubyCrimson
)

private val RajputanaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AZStudyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RajputanaColorScheme,
        typography = AZStudyTypography,
        shapes = RajputanaShapes,
        content = content
    )
}
