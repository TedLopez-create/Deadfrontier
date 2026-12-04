package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DfDarkColorScheme = darkColorScheme(
    primary = HazardAmber,
    onPrimary = Color(0xFF140900),
    primaryContainer = HazardAmberContainer,
    onPrimaryContainer = OnHazardAmberContainer,
    secondary = RadarGreen,
    onSecondary = Color(0xFF042116),
    secondaryContainer = RadarGreenContainer,
    onSecondaryContainer = OnRadarGreenContainer,
    tertiary = FlareCrimson,
    onTertiary = Color.White,
    tertiaryContainer = FlareCrimsonContainer,
    onTertiaryContainer = OnFlareCrimsonContainer,
    background = ObsidianBg,
    onBackground = BoneSteel,
    surface = BunkerSurface,
    onSurface = BoneSteel,
    surfaceVariant = SlateCard,
    onSurfaceVariant = MutedSteel,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = BunkerSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = Color(0xFF2D353F),
    outline = SteelBorder,
    outlineVariant = Color(0xFF242B33),
    error = FlareCrimson,
    onError = Color.White,
    errorContainer = FlareCrimsonContainer,
    onErrorContainer = OnFlareCrimsonContainer
)

private val DfLightColorScheme = lightColorScheme(
    primary = HazardAmberDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBC9),
    onPrimaryContainer = Color(0xFF331200),
    secondary = Color(0xFF0E7A50),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC5F4DD),
    onSecondaryContainer = Color(0xFF002113),
    tertiary = Color(0xFFB91C1C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDAD6),
    onTertiaryContainer = Color(0xFF410002),
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightMuted,
    outline = Color(0xFFC7C2B8)
)

val DfShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun DfTacticalTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DfDarkColorScheme else DfLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DfTypography,
        shapes = DfShapes,
        content = content
    )
}
