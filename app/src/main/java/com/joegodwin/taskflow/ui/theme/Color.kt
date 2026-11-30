package com.joegodwin.taskflow.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlow Android Colour Palette
//
// Design intent: deep navy / near-black foundation, purple/lavender accent,
// white primary text, muted grey supporting text, subtle borders.
// Calibrated to feel calm, premium and human — not an "AI dashboard".
// ─────────────────────────────────────────────────────────────────────────────

// ── Backgrounds ──────────────────────────────────────────────────────────────
/** True app background — deepest layer, almost black with a navy tint. */
val BackgroundDeep    = Color(0xFF0B0D14)

/** Default screen background. */
val BackgroundDefault = Color(0xFF0F1120)

/** Slightly elevated background — used for bottom sheets, drawers. */
val BackgroundElevated = Color(0xFF141728)

// ── Surfaces / Cards ─────────────────────────────────────────────────────────
/** Default card / list-item surface. */
val SurfaceDefault    = Color(0xFF1A1D2E)

/** Slightly lighter surface — nested cards, input fills. */
val SurfaceVariant    = Color(0xFF1F2235)

/** Highest surface elevation — dialogs, menus. */
val SurfaceHighest    = Color(0xFF252840)

// ── Primary accent — purple/lavender ─────────────────────────────────────────
/** Primary interactive colour. */
val PrimaryPurple     = Color(0xFF7C6FF7)

/** Lighter tint — pressed/hover state, icons on dark surfaces. */
val PrimaryPurpleLight = Color(0xFF9D93FF)

/** Dimmed variant — subtle highlights, selected tab indicators. */
val PrimaryPurpleDim  = Color(0xFF4A4299)

/** Container fill for primary buttons/chips. */
val PrimaryContainer  = Color(0xFF2E2A5E)

/** On-container text/icon (must contrast against PrimaryContainer). */
val OnPrimaryContainer = Color(0xFFCBC4FF)

// ── Text ─────────────────────────────────────────────────────────────────────
/** Main body text — full white. */
val TextPrimary       = Color(0xFFFFFFFF)

/** Secondary labels, subtitles — softer white. */
val TextSecondary     = Color(0xFFB0B3C6)

/** Disabled / hint / caption — muted grey. */
val TextMuted         = Color(0xFF6B6F84)

/** Inverse — for text on light/primary surfaces. */
val TextInverse       = Color(0xFF0F1120)

// ── Borders / Dividers ───────────────────────────────────────────────────────
/** Subtle card border — barely visible on dark surfaces. */
val BorderSubtle      = Color(0xFF252840)

/** Stronger divider — separating list sections. */
val BorderDefault     = Color(0xFF2E3150)

/** Active / focused border — e.g. focused text field ring. */
val BorderActive      = Color(0xFF7C6FF7)

// ── Status colours ───────────────────────────────────────────────────────────
val StatusSuccess     = Color(0xFF4CAF82)
val StatusWarning     = Color(0xFFFFB74D)
val StatusError       = Color(0xFFFF6B6B)
val StatusInfo        = Color(0xFF64B5F6)

val OnStatusSuccess   = Color(0xFF0B2C1E)
val OnStatusError     = Color(0xFF3B0000)

// ── Priority colours (used by Tasks, Goals) ──────────────────────────────────
val PriorityHigh      = Color(0xFFFF6B6B)
val PriorityMedium    = Color(0xFFFFB74D)
val PriorityLow       = Color(0xFF4CAF82)

// ── Analytics accent palette (preserved for the Analytics screen) ─────────────
// These are intentionally NOT used as generic UI colours — they live here so
// the Analytics implementation phase can reference the correct values without
// improvising.
val ChartPurple       = Color(0xFF7C6FF7)
val ChartTeal         = Color(0xFF26C6DA)
val ChartAmber        = Color(0xFFFFB74D)
val ChartRose         = Color(0xFFFF6B6B)
val ChartGreen        = Color(0xFF4CAF82)

// ── Stitch "TaskFlow Enterprise Mobile" design-system tokens ──────────────────
// These mirror the approved Stitch dark-mode palette used by the Home Dashboard
// and are sourced directly from the projects/13751830242441259764 design system.
// Named with the "St" prefix so they do not clash with the existing purple tokens.

/** Base background — deep navy/charcoal for OLED screens. */
val StSurface                = Color(0xFF0B1326)

/** Lowest surface level — deepest layer, no interactive content. */
val StSurfaceContainerLowest = Color(0xFF060E20)

/** Low elevation — card / list-row fill. */
val StSurfaceContainerLow    = Color(0xFF131B2E)

/** Standard container surface — section panels. */
val StSurfaceContainer       = Color(0xFF171F33)

/** High container — elevated panels, focus banner. */
val StSurfaceContainerHigh   = Color(0xFF222A3D)

/** Highest container — active segmented control, tooltip backgrounds. */
val StSurfaceContainerHighest = Color(0xFF2D3449)

/** On-surface primary text. */
val StOnSurface              = Color(0xFFDAE2FD)

/** On-surface secondary / subdued text. */
val StOnSurfaceVariant       = Color(0xFFC3C6D7)

/** 1 dp hairline border (full opacity reference; apply with copy(alpha)). */
val StOutline                = Color(0xFF8D90A0)

/** Subtle card border. */
val StOutlineVariant         = Color(0xFF434655)

/** Primary — Enterprise Cobalt Blue (buttons, active states, primary actions). */
val StPrimary                = Color(0xFF2563EB)

/** On-primary text (white-on-blue). */
val StOnPrimary              = Color(0xFF002A78)

/** Primary container fill. */
val StPrimaryContainer       = Color(0xFF2563EB)

/** Secondary — Sky Blue (informational callouts, links). */
val StSecondary              = Color(0xFF7BD0FF)

/** Secondary container. */
val StSecondaryContainer     = Color(0xFF00A6E0)

/** Tertiary — Emerald Green (completions, streaks, health indicators). */
val StTertiary               = Color(0xFF4EDEA3)

/** Tertiary container. */
val StTertiaryContainer      = Color(0xFF007D55)

/** On-tertiary text. */
val StOnTertiary             = Color(0xFF003824)

/** Error / destructive. */
val StError                  = Color(0xFFFFB4AB)

/** Error container. */
val StErrorContainer         = Color(0xFF93000A)

/** Muted placeholder / disabled text. */
val StTextMuted              = Color(0xFF64748B)

/** Secondary metadata text. */
val StTextSecondary          = Color(0xFF94A3B8)
