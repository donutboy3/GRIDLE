package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GridleColors(
    val canvas: Color,
    val tileSurface: Color,
    val tileBorder: Color,
    val gridFrame: Color,
    val blackSquare: Color,
    val activeWordBg: Color,
    val activeCellBg: Color,
    val activeCellBorder: Color,
    val wordleGreen: Color,
    val wordleYellow: Color,
    val wordleAbsent: Color,
    val wordleGreenSoft: Color,
    val wordleYellowSoft: Color,
    val onFeedback: Color,
    val keyBg: Color,
    val onKey: Color,
    val mutedInk: Color,
    val warning: Color,
    val hintGold: Color
)

private val LightGridleColors = GridleColors(
    canvas = NewsprintCanvas,
    tileSurface = CrispPaper,
    tileBorder = TileBorderLight,
    gridFrame = GridLineLight,
    blackSquare = BlackSquareLight,
    activeWordBg = ActiveWordSkyLight,
    activeCellBg = ActiveCellBlueLight,
    activeCellBorder = ActiveCellBorderLight,
    wordleGreen = WordleGreenLight,
    wordleYellow = WordleYellowLight,
    wordleAbsent = WordleAbsentLight,
    wordleGreenSoft = WordleGreenSoftLight,
    wordleYellowSoft = WordleYellowSoftLight,
    onFeedback = Color.White,
    keyBg = KeySurfaceLight,
    onKey = KeyOnSurfaceLight,
    mutedInk = EditorialMutedInk,
    warning = DangerCrimson,
    hintGold = AmberBadge
)

val LocalGridleColors = staticCompositionLocalOf { LightGridleColors }

private val LightColorScheme = lightColorScheme(
    primary = WordleGreenLight,
    onPrimary = Color.White,
    primaryContainer = WordleGreenSoftLight,
    onPrimaryContainer = EditorialInk,
    secondary = WordleYellowLight,
    onSecondary = Color.White,
    secondaryContainer = ActiveWordSkyLight,
    onSecondaryContainer = EditorialInk,
    background = NewsprintCanvas,
    onBackground = EditorialInk,
    surface = CrispPaper,
    onSurface = EditorialInk,
    surfaceVariant = PaperElevated,
    onSurfaceVariant = EditorialMutedInk,
    outline = TileBorderLight,
    outlineVariant = Color(0xFFE5E2DA),
    error = DangerCrimson,
    onError = Color.White
)

private val GridleShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun GridleTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalGridleColors provides LightGridleColors) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = GridleTypography,
            shapes = GridleShapes,
            content = content
        )
    }
}
