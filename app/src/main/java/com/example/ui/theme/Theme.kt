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
data class VitalBrandColors(
    val emeraldAccent: Color,
    val deepNavy: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroSubtitle: Color,
    val emeraldGradientStart: Color,
    val emeraldGradientEnd: Color,
    val emeraldGradientSubtitle: Color,
    val cardElevated: Color,
    val trackGray: Color,
    val amberLed: Color,
    val coralLed: Color,
    val finishButtonBg: Color,
    val finishButtonFg: Color
)

private val LightBrandColors = VitalBrandColors(
    emeraldAccent = EmeraldGreen,
    deepNavy = DeepNavy,
    heroStart = DeepNavy,
    heroEnd = ElectricBlue,
    heroSubtitle = LightInversePrimary,
    emeraldGradientStart = DarkOnSecondary,
    emeraldGradientEnd = LightSecondary,
    emeraldGradientSubtitle = DarkOnSecondaryContainer,
    cardElevated = PureWhite,
    trackGray = LightSurfaceContainerHigh,
    amberLed = AmberLed,
    coralLed = CoralLed,
    finishButtonBg = DeepNavy,
    finishButtonFg = PureWhite
)

private val DarkBrandColors = VitalBrandColors(
    emeraldAccent = DarkSecondary,
    deepNavy = DarkSurfaceDim,
    heroStart = DarkSurfaceDim,
    heroEnd = DarkPrimaryContainer,
    heroSubtitle = DarkOnPrimaryContainer,
    emeraldGradientStart = DarkOnSecondary,
    emeraldGradientEnd = LightSecondary,
    emeraldGradientSubtitle = DarkOnSecondaryContainer,
    cardElevated = DarkSurfaceContainerLow,
    trackGray = DarkSurfaceContainerHigh,
    amberLed = AmberLed,
    coralLed = CoralLed,
    finishButtonBg = DarkSurfaceContainerHigh,
    finishButtonFg = DarkOnSurface
)

val LocalVitalColors = staticCompositionLocalOf { LightBrandColors }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary
)

val VitalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ReaccionVitalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val brandColors = if (darkTheme) DarkBrandColors else LightBrandColors

    CompositionLocalProvider(LocalVitalColors provides brandColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = VitalShapes,
            content = content
        )
    }
}
