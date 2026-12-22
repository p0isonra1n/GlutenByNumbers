package com.glutenbynumbers.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.glutenbynumbers.app.model.GlutenRisk

@Immutable
data class RiskColors(
    val foreground: Color,
    val background: Color,
    val border: Color
)

@Immutable
data class ExtendedColors(
    val highRisk: RiskColors,
    val checkLabel: RiskColors,
    val glutenFree: RiskColors,
    val mythFg: Color,
    val mythBg: Color
) {
    fun forRisk(risk: GlutenRisk): RiskColors = when (risk) {
        GlutenRisk.HIGH_RISK -> highRisk
        GlutenRisk.CHECK_LABEL -> checkLabel
        GlutenRisk.GLUTEN_FREE -> glutenFree
    }
}

private val LightExtendedColors = ExtendedColors(
    highRisk = RiskColors(HighRiskFgLight, HighRiskBgLight, HighRiskBorderLight),
    checkLabel = RiskColors(CheckLabelFgLight, CheckLabelBgLight, CheckLabelBorderLight),
    glutenFree = RiskColors(SafeFgLight, SafeBgLight, SafeBorderLight),
    mythFg = MythFgLight,
    mythBg = MythBgLight
)

private val DarkExtendedColors = ExtendedColors(
    highRisk = RiskColors(HighRiskFgDark, HighRiskBgDark, HighRiskBorderDark),
    checkLabel = RiskColors(CheckLabelFgDark, CheckLabelBgDark, CheckLabelBorderDark),
    glutenFree = RiskColors(SafeFgDark, SafeBgDark, SafeBorderDark),
    mythFg = MythFgDark,
    mythBg = MythBgDark
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColors = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight
)

private val DarkColors = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark
)

@Composable
fun GlutenByNumbersTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
