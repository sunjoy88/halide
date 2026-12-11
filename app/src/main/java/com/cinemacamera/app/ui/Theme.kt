@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.cinemacamera.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemacamera.R

// =====================================================================
// Design System — "Tokyo Optical Spec Grid" (M-Film Camera)
//
// Core principles:
//   • OLED obsidian canvas (#060606) with high-precision 1dp hairline grids
//     (#242830) and compact 2dp optical instrument chamfers.
//   • Surface hierarchy: Void Black (#060606) -> Instrument Graphite (#0D0E10)
//     -> Spec Cell (#15171A) -> Active Pill (#1C1F24).
//   • Semantic restraint:
//       - #E60012 (Vermilion) strictly for shutter release & active REC.
//       - #E5A93C (FilmAmber) strictly for active optical/film selection & EV peak.
//       - #3DDC97 (LiveGreen) strictly for live telemetry/waveform/monitoring.
//       - #FF6E7A (SpecRedText) for readable red text labels on dark graphite.
//   • Barlow / Barlow Condensed for UI chrome; JetBrains Mono strictly for
//     tabular numeric telemetry. Contrast >= 4.5:1 across all body/meta text.
// =====================================================================

// --- Surface & Border Tokens ------------------------------------------

val Viewfinder = Color(0xFF060606)
val DarkroomSurface = Color(0xFF0D0E10)
val CardSurface = Color(0xBD15171A)
val ElevatedSurface = Color(0xCF1C1F24)
val HairlineRule = Color(0xFF2E333D)
val HairlineSubtle = Color(0x1AFFFFFF)

// --- Accent & Semantic Tokens -----------------------------------------

val FilmAmber = Color(0xFFE5A93C)
val FilmVermilion = Color(0xFFE60012)
val SpecRedText = Color(0xFFFF6E7A)
val LiveGreen = Color(0xFF3DDC97)
val WarnAmber = Color(0xFFE5A93C)
val CriticalRed = Color(0xFFE60012)

// --- Typography Tokens -------------------------------------------------

val TextPrimary = Color(0xFFF4F4F2)
val TextDim = Color(0xFFB0B6C0)
val TextFaint = Color(0xFF88909D)

// --- Smoked Instrument Glass ------------------------------------------

val GlassFill = Color(0xFF0D0E10).copy(alpha = 0.62f)
val GlassBorder = HairlineRule
val ScrimHud = Color(0x940D0E10)
val ScrimDock = Color(0xA60D0E10)
val ScrimRail = Color(0xAD0D0E10)
val HairlineScrim = Color(0xFF424957)
val DeckFill = Color(0xFF0D0E10).copy(alpha = 0.56f)
val DeckBorder = HairlineScrim

// --- Selection Emphasis ------------------------------------------------

val SelectedFill = ElevatedSurface
val SelectedBorder = FilmAmber.copy(alpha = 0.85f)

// --- Radius & Spec Constants ------------------------------------------

val SpecCellRadius = 3.dp
val SpecPillRadius = 6.dp
val SheetTopRadius = 12.dp

// --- Type Families -----------------------------------------------------

val Barlow = FontFamily(
    Font(R.font.barlow_medium, weight = FontWeight.Normal),
    Font(R.font.barlow_medium, weight = FontWeight.Medium),
    Font(R.font.barlow_semibold, weight = FontWeight.SemiBold),
    Font(R.font.barlow_bold, weight = FontWeight.Bold),
)

val BarlowCondensed = FontFamily(
    Font(R.font.barlow_condensed_medium, weight = FontWeight.Medium),
    Font(R.font.barlow_condensed_semibold, weight = FontWeight.SemiBold),
)

val Manrope = Barlow

val JetBrainsMono = FontFamily(
    Font(
        R.font.jetbrains_mono_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.jetbrains_mono_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.jetbrains_mono_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
)

// --- Text Primitives ---------------------------------------------------

/** Clean sans display & micro-label text using Barlow. */
@Composable
fun LabelText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    size: Int = 12,
    weight: FontWeight = FontWeight.Medium,
    maxLines: Int = 2,
) {
    Text(
        text = text,
        color = color,
        fontSize = size.sp,
        fontFamily = Barlow,
        fontWeight = weight,
        letterSpacing = 0.35.sp,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Condensed typographic badge text styled after vintage 35mm film cassettes. */
@Composable
fun FilmTitleText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    size: Int = 14,
    weight: FontWeight = FontWeight.SemiBold,
    maxLines: Int = 1,
) {
    Text(
        text = text,
        color = color,
        fontSize = size.sp,
        fontFamily = BarlowCondensed,
        fontWeight = weight,
        letterSpacing = 0.7.sp,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Tabular JetBrains Mono text — STRICTLY numeric telemetry & spec values. */
@Composable
fun MonoText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    size: Int = 12,
    weight: FontWeight = FontWeight.Normal,
    maxLines: Int = 1,
) {
    Text(
        text = text,
        color = color,
        fontSize = size.sp,
        fontFamily = JetBrainsMono,
        fontWeight = weight,
        style = TextStyle(fontFeatureSettings = "tnum"),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Returns high-contrast ink (`#0B0C0E` or `#F4F4F2`) over arbitrary badge colors. */
fun contrastForegroundFor(background: Color): Color =
    if (background.luminance() > 0.179f) Color(0xFF0B0C0E) else Color(0xFFF4F4F2)

// --- Surface & Glass Modifiers ----------------------------------------

/** Hairline darkroom panel surface. */
fun Modifier.glass(shape: Shape = RoundedCornerShape(SpecPillRadius)): Modifier =
    this.clip(shape)
        .background(GlassFill)
        .border(width = 1.dp, color = GlassBorder, shape = shape)

/** Precision instrument cell with 1dp border and configurable corner radius. */
fun Modifier.glassPill(radius: Dp = 999.dp): Modifier = glass(RoundedCornerShape(radius))

/** High-density spec grid cell modifier. */
fun Modifier.specCell(
    bg: Color = CardSurface,
    border: Color = HairlineRule,
    radius: Dp = SpecCellRadius,
): Modifier {
    val shape = RoundedCornerShape(radius)
    return this.clip(shape)
        .background(bg)
        .border(width = 1.dp, color = border, shape = shape)
}

/** Green -> Amber -> Red level gradient for stereo audio telemetry. */
val AudioLevelBrush: Brush = Brush.horizontalGradient(
    0.0f to LiveGreen,
    0.7f to WarnAmber,
    1.0f to CriticalRed,
)
