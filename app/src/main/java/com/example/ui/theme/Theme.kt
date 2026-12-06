package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ImmortalColorScheme = darkColorScheme(
    primary = ImperialGold,
    onPrimary = ObsidianInk,
    primaryContainer = BronzeRim,
    onPrimaryContainer = XuanParchment,
    secondary = SpiritualJade,
    onSecondary = ObsidianInk,
    secondaryContainer = DeepJadeSurface,
    onSecondaryContainer = JadeGlow,
    tertiary = MysticAzure,
    onTertiary = ObsidianInk,
    background = ObsidianInk,
    onBackground = XuanParchment,
    surface = DeepSlateInk,
    onSurface = XuanParchment,
    surfaceVariant = CharcoalScroll,
    onSurfaceVariant = MutedSilverInk,
    surfaceContainerHigh = ElevatedJadeInk,
    outline = SubtleInkBorder,
    error = CrimsonElixir,
    onError = XuanParchment
)

private val ImmortalShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ImmortalPathTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ImmortalColorScheme,
        typography = ImmortalTypography,
        shapes = ImmortalShapes,
        content = content
    )
}
