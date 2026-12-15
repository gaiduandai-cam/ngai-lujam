package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkCrimsonPrimary,
    onPrimary = DarkOnCrimson,
    primaryContainer = DarkCrimsonContainer,
    onPrimaryContainer = DarkOnCrimsonContainer,
    secondary = DarkGold,
    onSecondary = DarkOnGold,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkOnGoldContainer,
    tertiary = DarkOlive,
    onTertiary = DarkOnOlive,
    tertiaryContainer = DarkOliveContainer,
    onTertiaryContainer = DarkOnOliveContainer,
    background = NightBg,
    onBackground = InkLight,
    surface = NightSurface,
    onSurface = InkLight,
    surfaceVariant = NightSurfaceContainer,
    onSurfaceVariant = InkLightMuted,
    surfaceContainerLowest = NightBg,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurfaceContainer,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = OnCrimson,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = OnCrimsonContainer,
    secondary = BurnishedGold,
    onSecondary = OnBurnishedGold,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = OliveHeritage,
    onTertiary = OnOliveHeritage,
    tertiaryContainer = OliveContainer,
    onTertiaryContainer = OnOliveContainer,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurfaceContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentBg,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentSurfaceContainer,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant
)

val LujamShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NgaiLujamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LujamShapes,
        content = content
    )
}
