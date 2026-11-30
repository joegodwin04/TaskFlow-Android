package com.joegodwin.taskflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlow Material 3 Colour Scheme
//
// TaskFlow is a dark-first application. Dynamic colour (Material You) is
// intentionally disabled — it would override the carefully chosen palette
// and break the brand identity on Android 12+ devices.
//
// All M3 colour roles are mapped to the TaskFlow palette. Where a role has
// no natural TaskFlow equivalent, the closest visual match is used.
// ─────────────────────────────────────────────────────────────────────────────
private val TaskFlowDarkColorScheme = darkColorScheme(

    // ── Primary ──────────────────────────────────────────────────────────────
    primary          = PrimaryPurple,
    onPrimary        = TextInverse,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,

    // ── Secondary ────────────────────────────────────────────────────────────
    secondary        = PrimaryPurpleLight,
    onSecondary      = TextInverse,
    secondaryContainer = SurfaceHighest,
    onSecondaryContainer = TextSecondary,

    // ── Tertiary (used for accents / highlights) ───────────────────────────
    tertiary         = StatusInfo,
    onTertiary       = BackgroundDeep,
    tertiaryContainer = SurfaceVariant,
    onTertiaryContainer = TextSecondary,

    // ── Background ───────────────────────────────────────────────────────────
    background       = BackgroundDefault,
    onBackground     = TextPrimary,

    // ── Surface ──────────────────────────────────────────────────────────────
    surface          = SurfaceDefault,
    onSurface        = TextPrimary,
    surfaceVariant   = SurfaceVariant,
    onSurfaceVariant = TextSecondary,

    // ── Outline ──────────────────────────────────────────────────────────────
    outline          = BorderDefault,
    outlineVariant   = BorderSubtle,

    // ── Error ────────────────────────────────────────────────────────────────
    error            = StatusError,
    onError          = OnStatusError,
    errorContainer   = StatusError.copy(alpha = 0.15f),
    onErrorContainer = StatusError,

    // ── Inverse ──────────────────────────────────────────────────────────────
    inverseSurface   = TextPrimary,
    inverseOnSurface = BackgroundDefault,
    inversePrimary   = PrimaryPurpleDim,

    // ── Scrim ────────────────────────────────────────────────────────────────
    scrim            = BackgroundDeep.copy(alpha = 0.6f),
)

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlowTheme — root composable
//
// Always dark. Dynamic colour is disabled. Status bar colour is set to the
// background (not the primary accent) to keep the top of the screen clean.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TaskFlowTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Match status bar to the app background so it blends seamlessly.
            window.statusBarColor = BackgroundDefault.toArgb()
            // Light icons/text are readable on the dark background.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = TaskFlowDarkColorScheme,
        typography  = TaskFlowTypography,
        shapes      = TaskFlowShapes,
        content     = content
    )
}
