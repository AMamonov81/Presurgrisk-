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
data class ClinicalRiskColors(
    val lowContainer: Color,
    val onLowContainer: Color,
    val moderateContainer: Color,
    val onModerateContainer: Color,
    val highContainer: Color,
    val onHighContainer: Color,
    val veryHighContainer: Color,
    val onVeryHighContainer: Color
)

private val LightClinicalRiskColors = ClinicalRiskColors(
    lowContainer = RiskLowBgLight,
    onLowContainer = RiskLowTextLight,
    moderateContainer = RiskModerateBgLight,
    onModerateContainer = RiskModerateTextLight,
    highContainer = RiskHighBgLight,
    onHighContainer = RiskHighTextLight,
    veryHighContainer = RiskVeryHighBgLight,
    onVeryHighContainer = RiskVeryHighTextLight
)

private val DarkClinicalRiskColors = ClinicalRiskColors(
    lowContainer = RiskLowBgDark,
    onLowContainer = RiskLowTextDark,
    moderateContainer = RiskModerateBgDark,
    onModerateContainer = RiskModerateTextDark,
    highContainer = RiskHighBgDark,
    onHighContainer = RiskHighTextDark,
    veryHighContainer = RiskVeryHighBgDark,
    onVeryHighContainer = RiskVeryHighTextDark
)

val LocalClinicalRiskColors = staticCompositionLocalOf { LightClinicalRiskColors }

private val DarkColorScheme = darkColorScheme(
    primary = ClinicalTealDark,
    onPrimary = OnClinicalTealDark,
    primaryContainer = ClinicalTealContainerDark,
    onPrimaryContainer = OnClinicalTealContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = OnSlateSecondaryDark,
    secondaryContainer = SlateSecondaryContainerDark,
    onSecondaryContainer = OnSlateSecondaryContainerDark,
    tertiary = IndigoTertiaryDark,
    onTertiary = OnIndigoTertiaryDark,
    tertiaryContainer = IndigoTertiaryContainerDark,
    onTertiaryContainer = OnIndigoTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = ClinicalTealLight,
    onPrimary = OnClinicalTealLight,
    primaryContainer = ClinicalTealContainerLight,
    onPrimaryContainer = OnClinicalTealContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = OnSlateSecondaryLight,
    secondaryContainer = SlateSecondaryContainerLight,
    onSecondaryContainer = OnSlateSecondaryContainerLight,
    tertiary = IndigoTertiaryLight,
    onTertiary = OnIndigoTertiaryLight,
    tertiaryContainer = IndigoTertiaryContainerLight,
    onTertiaryContainer = OnIndigoTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val ClinicalShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun PreopRiskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val riskColors = if (darkTheme) DarkClinicalRiskColors else LightClinicalRiskColors

    CompositionLocalProvider(LocalClinicalRiskColors provides riskColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ClinicalShapes,
            content = content
        )
    }
}
