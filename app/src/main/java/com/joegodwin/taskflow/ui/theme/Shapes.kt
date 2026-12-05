package com.joegodwin.taskflow.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlow Shape System
//
// Based on Material 3 shape tokens, tuned to match the Stitch design language:
// moderate rounding — not pill-shaped, not square.
// ─────────────────────────────────────────────────────────────────────────────

val TaskFlowShapes = Shapes(
    /** Checkboxes, badges, paper report preview card. */
    extraSmall = RoundedCornerShape(6.dp),

    /** Text fields, stacked chart columns, inline alert banners. */
    small      = RoundedCornerShape(12.dp),

    /** Flat Paper Editorial cards, KPI boxes, snackbars. */
    medium     = RoundedCornerShape(14.dp),

    /** Squircle FAB (54 dp) and prominent rounded containers. */
    large      = RoundedCornerShape(18.dp),

    /** Modal bottom sheets with top 26 dp rounding. */
    extraLarge = RoundedCornerShape(
        topStart = 26.dp,
        topEnd = 26.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
)
