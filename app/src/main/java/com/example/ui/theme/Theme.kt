package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class EarbudsSemanticColors(
    val oraimoAccent: Color,
    val oraimoContainer: Color,
    val oraimoOnContainer: Color,
    val qcyAccent: Color,
    val qcyContainer: Color,
    val qcyOnContainer: Color,
    val fridayOffAccent: Color,
    val fridayOffContainer: Color,
    val streakAccent: Color,
    val streakContainer: Color,
    val heroGradientStart: Color,
    val heroGradientMid: Color,
    val heroGradientEnd: Color,
    val isDark: Boolean,
)

private val LightSemanticColors = EarbudsSemanticColors(
    oraimoAccent = OraimoGreen,
    oraimoContainer = OraimoGreenContainerLight,
    oraimoOnContainer = OraimoGreenOnContainerLight,
    qcyAccent = QcyBlue,
    qcyContainer = QcyBlueContainerLight,
    qcyOnContainer = QcyBlueOnContainerLight,
    fridayOffAccent = FridayOffRedLight,
    fridayOffContainer = FridayOffContainerLight,
    streakAccent = AmberStreakLight,
    streakContainer = AmberStreakContainerLight,
    heroGradientStart = HeroGradientStartLight,
    heroGradientMid = HeroGradientMidLight,
    heroGradientEnd = HeroGradientEndLight,
    isDark = false,
)

private val DarkSemanticColors = EarbudsSemanticColors(
    oraimoAccent = OraimoGreenBright,
    oraimoContainer = OraimoGreenContainerDark,
    oraimoOnContainer = OraimoGreenOnContainerDark,
    qcyAccent = QcyBlueBright,
    qcyContainer = QcyBlueContainerDark,
    qcyOnContainer = QcyBlueOnContainerDark,
    fridayOffAccent = FridayOffRedDark,
    fridayOffContainer = FridayOffContainerDark,
    streakAccent = AmberStreakDark,
    streakContainer = AmberStreakContainerDark,
    heroGradientStart = HeroGradientStartDark,
    heroGradientMid = HeroGradientMidDark,
    heroGradientEnd = HeroGradientEndDark,
    isDark = true,
)

val LocalEarbudsColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = OraimoGreen,
    onPrimary = Color.White,
    primaryContainer = OraimoGreenContainerLight,
    onPrimaryContainer = OraimoGreenOnContainerLight,
    secondary = QcyBlue,
    onSecondary = Color.White,
    secondaryContainer = QcyBlueContainerLight,
    onSecondaryContainer = QcyBlueOnContainerLight,
    tertiary = AmberStreakLight,
    onTertiary = Color.White,
    tertiaryContainer = AmberStreakContainerLight,
    onTertiaryContainer = Color(0xFF5C3500),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = FridayOffRedLight,
    onError = Color.White,
    errorContainer = FridayOffContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
)

private val DarkColorScheme = darkColorScheme(
    primary = OraimoGreenBright,
    onPrimary = Color(0xFF042611),
    primaryContainer = OraimoGreenContainerDark,
    onPrimaryContainer = OraimoGreenOnContainerDark,
    secondary = QcyBlueBright,
    onSecondary = Color(0xFF081F4A),
    secondaryContainer = QcyBlueContainerDark,
    onSecondaryContainer = QcyBlueOnContainerDark,
    tertiary = AmberStreakDark,
    onTertiary = Color(0xFF3E2400),
    tertiaryContainer = AmberStreakContainerDark,
    onTertiaryContainer = Color(0xFFFDE68A),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = FridayOffRedDark,
    onError = Color(0xFF450A0A),
    errorContainer = FridayOffContainerDark,
    onErrorContainer = Color(0xFFFECACA),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun EarbudsSavingsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalEarbudsColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object EarbudsTheme {
    val colors: EarbudsSemanticColors
        @Composable get() = LocalEarbudsColors.current
}
