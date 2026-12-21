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
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val mutedText: Color,
    val cardBorder: Color
)

val LightSemanticColors = SemanticColors(
    success = SuccessGreen,
    successContainer = SuccessGreenContainer,
    onSuccessContainer = SuccessOnGreenContainer,
    warning = AmberSecondary,
    warningContainer = AmberContainer,
    onWarningContainer = AmberOnContainer,
    danger = AlertRed,
    dangerContainer = AlertRedContainer,
    onDangerContainer = AlertOnRedContainer,
    heroStart = EmeraldPrimary,
    heroEnd = EmeraldPrimaryDark,
    mutedText = InkMuted,
    cardBorder = WarmOutlineVariant
)

val DarkSemanticColors = SemanticColors(
    success = DarkSuccessGreen,
    successContainer = DarkSuccessGreenContainer,
    onSuccessContainer = DarkSuccessOnGreenContainer,
    warning = DarkAmberSecondary,
    warningContainer = DarkAmberContainer,
    onWarningContainer = DarkAmberOnContainer,
    danger = DarkAlertRed,
    dangerContainer = DarkAlertRedContainer,
    onDangerContainer = DarkAlertOnRedContainer,
    heroStart = Color(0xFF10593E),
    heroEnd = Color(0xFF0A3223),
    mutedText = DarkInkMuted,
    cardBorder = ObsidianOutlineVariant
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = AmberSecondary,
    onSecondary = AmberOnSecondary,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberOnContainer,
    tertiary = TealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = TealOnContainer,
    background = IvoryBackground,
    onBackground = InkOnSurface,
    surface = IvorySurface,
    onSurface = InkOnSurface,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertOnRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkEmeraldOnContainer,
    secondary = DarkAmberSecondary,
    onSecondary = DarkAmberOnSecondary,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = DarkAmberOnContainer,
    tertiary = DarkTealTertiary,
    onTertiary = Color(0xFF00323C),
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = DarkTealOnContainer,
    background = ObsidianBackground,
    onBackground = DarkInkOnSurface,
    surface = ObsidianSurface,
    onSurface = DarkInkOnSurface,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = DarkAlertRed,
    onError = Color(0xFF540000),
    errorContainer = DarkAlertRedContainer,
    onErrorContainer = DarkAlertOnRedContainer
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CapObjectifsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
