package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Editorial Romantic Light Palette
val RoseCrimson = Color(0xFFD82E52)
val OnRoseCrimson = Color(0xFFFFFFFF)
val RoseContainer = Color(0xFFFFD9DF)
val OnRoseContainer = Color(0xFF400012)

val WarmPlum = Color(0xFF7B4B5B)
val OnWarmPlum = Color(0xFFFFFFFF)
val PlumContainer = Color(0xFFFFD9E3)
val OnPlumContainer = Color(0xFF2F111B)

val ChampagneGold = Color(0xFF8C5B1A)
val OnChampagneGold = Color(0xFFFFFFFF)
val GoldContainer = Color(0xFFFFDFBA)
val OnGoldContainer = Color(0xFF2E1800)

val BlushCream = Color(0xFFFFF7F4)
val BlushCreamSurface = Color(0xFFFFFBF9)
val SoftPetal = Color(0xFFFCEEEB)
val SoftPetalHigh = Color(0xFFF6E3DF)
val WarmInk = Color(0xFF22161B)
val WarmMutedInk = Color(0xFF5D4B52)
val SoftOutline = Color(0xFFE3C8CE)
val SoftOutlineVariant = Color(0xFFF0DDE1)

// Editorial Romantic Dark Palette
val RoseCrimsonDark = Color(0xFFFF8A9D)
val OnRoseCrimsonDark = Color(0xFF660020)
val RoseContainerDark = Color(0xFF930E34)
val OnRoseContainerDark = Color(0xFFFFD9DF)

val WarmPlumDark = Color(0xFFE6BAC6)
val OnWarmPlumDark = Color(0xFF452330)
val PlumContainerDark = Color(0xFF5E3946)
val OnPlumContainerDark = Color(0xFFFFD9E3)

val ChampagneGoldDark = Color(0xFFF6BE73)
val OnChampagneGoldDark = Color(0xFF4A2C00)
val GoldContainerDark = Color(0xFF6A4304)
val OnGoldContainerDark = Color(0xFFFFDFBA)

val DeepWineBg = Color(0xFF1A1115)
val DeepWineSurface = Color(0xFF24181D)
val DeepWineSurfaceHigh = Color(0xFF2F2026)
val CreamInkDark = Color(0xFFF9ECEF)
val MutedCreamDark = Color(0xFFCBB6BC)
val WineOutlineDark = Color(0xFF533D45)

// Semantic Post-it Note & Cracked Glass Tokens
@Immutable
data class DatingExtendedColors(
    val postItPaperLight: Color,
    val postItPaperBase: Color,
    val postItPaperFold: Color,
    val postItAdhesiveBand: Color,
    val postItInk: Color,
    val postItInkMuted: Color,
    val postItTape: Color,
    val postItShadow: Color,
    val crackDarkLine: Color,
    val crackHighlight: Color,
    val crackShardGlint: Color,
    val crackScrim: Color,
    val crackImpactCore: Color,
    val warmGlow: Color,
    val goldSpark: Color,
)

val LightDatingExtendedColors = DatingExtendedColors(
    postItPaperLight = Color(0xFFFFF8A6),
    postItPaperBase = Color(0xFFFFEE6B),
    postItPaperFold = Color(0xFFEBD244),
    postItAdhesiveBand = Color(0xFFF4DC52),
    postItInk = Color(0xFF1B2B4B),
    postItInkMuted = Color(0xFF3E4E6E),
    postItTape = Color(0x99FFFDF2),
    postItShadow = Color(0x52170C10),
    crackDarkLine = Color(0xD9120D10),
    crackHighlight = Color(0xE6FFFFFF),
    crackShardGlint = Color(0x36FFFFFF),
    crackScrim = Color(0x47120A0E),
    crackImpactCore = Color(0xF5FFF8FA),
    warmGlow = Color(0x33D82E52),
    goldSpark = Color(0xFFF2B705),
)

val DarkDatingExtendedColors = LightDatingExtendedColors.copy(
    crackScrim = Color(0x66080406),
    warmGlow = Color(0x2EFF8A9D),
)

val LocalDatingExtendedColors = staticCompositionLocalOf { LightDatingExtendedColors }
