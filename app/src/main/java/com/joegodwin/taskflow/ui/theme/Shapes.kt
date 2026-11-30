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
    /** Chips, small badges, tags. */
    extraSmall = RoundedCornerShape(4.dp),

    /** Text fields, compact buttons, snackbars. */
    small      = RoundedCornerShape(8.dp),

    /** Standard cards, dialogs, bottom sheet handles. */
    medium     = RoundedCornerShape(12.dp),

    /** Primary action buttons, FABs, large cards. */
    large      = RoundedCornerShape(16.dp),

    /** Bottom sheets, full-bleed modals. */
    extraLarge = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp,
                                    bottomStart = 0.dp,  bottomEnd = 0.dp)
)
