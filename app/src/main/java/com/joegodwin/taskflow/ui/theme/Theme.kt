package com.joegodwin.taskflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * User-selectable Paper Editorial appearance mode. Defaults to [LIGHT] per design spec.
 */
enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

object TaskFlowThemePreferences {
    var mode by mutableStateOf(ThemeMode.LIGHT)
}

/**
 * Extended Paper Editorial colour tokens that sit alongside Material 3 roles
 * (e.g. subtle 12% accent tint, hairline border colour, and secondary/tertiary
 * chart & break-mode accents) so screens adapt automatically in Light and Dark mode.
 */
@Immutable
data class PaperEditorialColors(
    val tint: Color = PaperTintLight,
    val line: Color = PaperLineLight,
    val chartSecondary: Color = PaperChartSecondaryLight,
    val chartTertiary: Color = PaperChartTertiaryLight,
    val isDark: Boolean = false
)

val LocalPaperColors = staticCompositionLocalOf { PaperEditorialColors() }

val MaterialTheme.paperColors: PaperEditorialColors
    @Composable
    @ReadOnlyComposable
    get() = LocalPaperColors.current

private val PaperLightColorScheme = lightColorScheme(
    primary              = PaperAccentLight,
    onPrimary            = PaperOnAccentLight,
    primaryContainer     = PaperTintLight,
    onPrimaryContainer   = PaperInkLight,

    secondary            = PaperChartSecondaryLight,
    onSecondary          = PaperOnAccentLight,
    secondaryContainer   = PaperTintLight,
    onSecondaryContainer = PaperInkLight,

    tertiary             = PaperChartTertiaryLight,
    onTertiary           = PaperOnAccentLight,
    tertiaryContainer    = PaperTintLight,
    onTertiaryContainer  = PaperInkLight,

    background           = PaperBgLight,
    onBackground         = PaperInkLight,

    surface              = PaperSurfaceLight,
    onSurface            = PaperInkLight,
    surfaceVariant       = PaperTintLight,
    onSurfaceVariant     = PaperMutedLight,

    outline              = PaperMutedLight,
    outlineVariant       = PaperLineLight,

    error                = PaperErrorLight,
    onError              = PaperOnAccentLight,
    errorContainer       = PaperErrorLight.copy(alpha = 0.10f),
    onErrorContainer     = PaperErrorLight,

    inverseSurface       = PaperInkLight,
    inverseOnSurface     = PaperBgLight,
    inversePrimary       = PaperAccentDark,
    scrim                = PaperInkLight.copy(alpha = 0.40f)
)

private val PaperDarkColorScheme = darkColorScheme(
    primary              = PaperAccentDark,
    onPrimary            = PaperOnAccentDark,
    primaryContainer     = PaperTintDark,
    onPrimaryContainer   = PaperInkDark,

    secondary            = PaperChartSecondaryDark,
    onSecondary          = PaperOnAccentDark,
    secondaryContainer   = PaperTintDark,
    onSecondaryContainer = PaperInkDark,

    tertiary             = PaperChartTertiaryDark,
    onTertiary           = PaperOnAccentDark,
    tertiaryContainer    = PaperTintDark,
    onTertiaryContainer  = PaperInkDark,

    background           = PaperBgDark,
    onBackground         = PaperInkDark,

    surface              = PaperSurfaceDark,
    onSurface            = PaperInkDark,
    surfaceVariant       = PaperTintDark,
    onSurfaceVariant     = PaperMutedDark,

    outline              = PaperMutedDark,
    outlineVariant       = PaperLineDark,

    error                = PaperErrorDark,
    onError              = PaperOnAccentDark,
    errorContainer       = PaperErrorDark.copy(alpha = 0.14f),
    onErrorContainer     = PaperErrorDark,

    inverseSurface       = PaperInkDark,
    inverseOnSurface     = PaperBgDark,
    inversePrimary       = PaperAccentLight,
    scrim                = Color.Black.copy(alpha = 0.55f)
)

/**
 * Root theme for TaskFlow implementing Claude's **Paper Editorial Refined** direction.
 * Defaults to Light Paper Amber (`darkTheme = false`) while supporting Dark Paper Amber.
 */
@Composable
fun TaskFlowTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PaperDarkColorScheme else PaperLightColorScheme
    val paperExtras = if (darkTheme) {
        PaperEditorialColors(
            tint = PaperTintDark,
            line = PaperLineDark,
            chartSecondary = PaperChartSecondaryDark,
            chartTertiary = PaperChartTertiaryDark,
            isDark = true
        )
    } else {
        PaperEditorialColors(
            tint = PaperTintLight,
            line = PaperLineLight,
            chartSecondary = PaperChartSecondaryLight,
            chartTertiary = PaperChartTertiaryLight,
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        LaunchedEffect(darkTheme, colorScheme.background, colorScheme.surface) {
            val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalPaperColors provides paperExtras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = TaskFlowTypography,
            shapes      = TaskFlowShapes,
            content     = content
        )
    }
}
