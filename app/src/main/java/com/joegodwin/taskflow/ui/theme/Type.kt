package com.joegodwin.taskflow.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.joegodwin.taskflow.R

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlow — Paper Editorial Refined Typography
//
// Serif display/headlines: Fraunces (600/700 for editorial authority)
// Sans body/UI/labels:     Figtree  (400/500/600 for calm readability)
// ─────────────────────────────────────────────────────────────────────────────

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

private val FrauncesGoogleFont = GoogleFont("Fraunces")
private val FigtreeGoogleFont = GoogleFont("Figtree")

val FrauncesFontFamily = FontFamily(
    Font(googleFont = FrauncesGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = FrauncesGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = FrauncesGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
)

val FigtreeFontFamily = FontFamily(
    Font(googleFont = FigtreeGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = FigtreeGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = FigtreeGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
)

val TaskFlowTypography = Typography(

    // ── Display (Fraunces — KPI heroes & timer numerals) ─────────────────────
    displayLarge = TextStyle(
        fontFamily          = FrauncesFontFamily,
        fontWeight          = FontWeight.SemiBold,
        fontSize            = 56.sp,
        lineHeight          = 58.sp,
        letterSpacing       = (-1.5).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontFamily          = FrauncesFontFamily,
        fontWeight          = FontWeight.SemiBold,
        fontSize            = 44.sp,
        lineHeight          = 48.sp,
        letterSpacing       = (-1.0).sp,
        fontFeatureSettings = "tnum"
    ),
    displaySmall = TextStyle(
        fontFamily          = FrauncesFontFamily,
        fontWeight          = FontWeight.SemiBold,
        fontSize            = 34.sp,
        lineHeight          = 38.sp,
        letterSpacing       = (-0.75).sp,
        fontFeatureSettings = "tnum"
    ),

    // ── Headline (Fraunces — screen titles & section headings) ───────────────
    headlineLarge = TextStyle(
        fontFamily    = FrauncesFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 30.sp,
        lineHeight    = 33.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineMedium = TextStyle(
        fontFamily    = FrauncesFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 24.sp,
        lineHeight    = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily    = FrauncesFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 18.sp,
        lineHeight    = 24.sp,
        letterSpacing = 0.sp
    ),

    // ── Title (Fraunces / Figtree mix for cards & task rows) ─────────────────
    titleLarge = TextStyle(
        fontFamily    = FrauncesFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 20.sp,
        lineHeight    = 26.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.Medium,
        fontSize      = 15.5.sp,
        lineHeight    = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 14.sp,
        lineHeight    = 20.sp,
        letterSpacing = 0.1.sp
    ),

    // ── Body (Figtree — readable prose & metadata) ───────────────────────────
    bodyLarge = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 15.sp,
        lineHeight    = 22.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 14.sp,
        lineHeight    = 20.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 13.sp,
        lineHeight    = 18.sp,
        letterSpacing = 0.2.sp
    ),

    // ── Label (Figtree — buttons, eyebrows, group headers, bottom nav) ───────
    labelLarge = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 14.sp,
        lineHeight    = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 12.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.96.sp
    ),
    labelSmall = TextStyle(
        fontFamily    = FigtreeFontFamily,
        fontWeight    = FontWeight.Medium,
        fontSize      = 11.5.sp,
        lineHeight    = 15.sp,
        letterSpacing = 0.2.sp
    )
)
