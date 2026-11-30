package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoseCrimson,
    onPrimary = OnRoseCrimson,
    primaryContainer = RoseContainer,
    onPrimaryContainer = OnRoseContainer,
    secondary = WarmPlum,
    onSecondary = OnWarmPlum,
    secondaryContainer = PlumContainer,
    onSecondaryContainer = OnPlumContainer,
    tertiary = ChampagneGold,
    onTertiary = OnChampagneGold,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = OnGoldContainer,
    background = BlushCream,
    onBackground = WarmInk,
    surface = BlushCreamSurface,
    onSurface = WarmInk,
    surfaceVariant = SoftPetal,
    onSurfaceVariant = WarmMutedInk,
    surfaceContainerLowest = BlushCreamSurface,
    surfaceContainerLow = BlushCream,
    surfaceContainer = SoftPetal,
    surfaceContainerHigh = SoftPetalHigh,
    outline = SoftOutline,
    outlineVariant = SoftOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = RoseCrimsonDark,
    onPrimary = OnRoseCrimsonDark,
    primaryContainer = RoseContainerDark,
    onPrimaryContainer = OnRoseContainerDark,
    secondary = WarmPlumDark,
    onSecondary = OnWarmPlumDark,
    secondaryContainer = PlumContainerDark,
    onSecondaryContainer = OnPlumContainerDark,
    tertiary = ChampagneGoldDark,
    onTertiary = OnChampagneGoldDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = OnGoldContainerDark,
    background = DeepWineBg,
    onBackground = CreamInkDark,
    surface = DeepWineSurface,
    onSurface = CreamInkDark,
    surfaceVariant = DeepWineSurfaceHigh,
    onSurfaceVariant = MutedCreamDark,
    surfaceContainerLowest = DeepWineBg,
    surfaceContainerLow = DeepWineSurface,
    surfaceContainer = DeepWineSurfaceHigh,
    outline = WineOutlineDark,
    outlineVariant = WineOutlineDark,
)

val DatingShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun DatingAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkDatingExtendedColors else LightDatingExtendedColors

    CompositionLocalProvider(LocalDatingExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = DatingShapes,
            content = content,
        )
    }
}

object DatingTheme {
    val extendedColors: DatingExtendedColors
        @Composable
        get() = LocalDatingExtendedColors.current
}
