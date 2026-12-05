package com.joegodwin.taskflow.ui.theme

import androidx.compose.ui.unit.dp

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlow Spacing Scale
//
// A consistent 4 dp base unit grid.
// Usage: Spacing.md for padding, Spacing.sm for gaps between items.
// ─────────────────────────────────────────────────────────────────────────────
object Spacing {
    /** 2 dp — icon-to-text micro-gap, badge padding. */
    val xxs = 2.dp

    /** 4 dp — icon internal padding, tight chip padding. */
    val xs  = 4.dp

    /** 8 dp — item gap within a row, small content padding. */
    val sm  = 8.dp

    /** 12 dp — inner card padding (tight), between grouped elements. */
    val smMd = 12.dp

    /** 16 dp — standard screen horizontal margin, card content padding. */
    val md  = 16.dp

    /** 20 dp — larger section gap. */
    val mdLg = 20.dp

    /** 24 dp — section-to-section gap, bottom of a card. */
    val lg  = 24.dp

    /** 32 dp — major section separation, top of a screen content area. */
    val xl  = 32.dp

    /** 48 dp — illustration / hero vertical spacing. */
    val xxl = 48.dp

    /** 64 dp — full-screen empty state spacing. */
    val xxxl = 64.dp

    /** 48 dp — minimum accessible touch target dimension. */
    val minTouchTarget = 48.dp

    /** 20 dp — standard horizontal page margin from Paper Editorial prototype. */
    val screenHorizontal = 20.dp
}
