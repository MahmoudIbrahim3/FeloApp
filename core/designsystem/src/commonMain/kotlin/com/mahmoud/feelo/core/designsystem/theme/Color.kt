package com.mahmoud.feelo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Feelo color tokens. Raw values come from CLAUDE.md; the few derived tokens
 * (marked "derived") are alpha variants of those values, not new colors.
 */
@Immutable
data class FeeloColors(
    val ink: Color = Color(0xFF17243A),
    val muted: Color = Color(0xFF56657A),
    val background: Color = Color(0xFFF4F7FB),
    val surface: Color = Color(0xFFFFFFFF),
    val primary: Color = Color(0xFF2563D9),
    val primaryDark: Color = Color(0xFF1A4FB5),
    val onPrimary: Color = Color(0xFFFFFFFF),
    val accent: Color = Color(0xFFFFB627),
    val onAccent: Color = Color(0xFF17243A),
    /** Light yellow fill of soft buttons (+1 / +3), navy text on it. Same value as the Letters cover bg. */
    val accentSoft: Color = Color(0xFFFFE6B0),
    /** Thin border of cream buttons on [celebrate] (dashboard +1 / +3). */
    val accentBorder: Color = Color(0xFFF5D58A),
    /** Muted brown text on [accentSoft] (Up Next: "اللي بعده في …"). */
    val onAccentSoftMuted: Color = Color(0xFF6B5326),
    val border: Color = Color(0xFFC9D3E0),
    val divider: Color = Color(0xFFE3E9F1),
    val success: Color = Color(0xFF1F7A4A),
    val danger: Color = Color(0xFFB23A26),
    /** Favorite heart red (filled hearts on Favorites and the empty state). Brighter than [danger]. */
    val heart: Color = Color(0xFFE2604A),
    /** Dark amber text on [accentSoft] (the Favorites count pill). */
    val accentDeep: Color = Color(0xFF7A4E00),
    /** Soft red fill of a small destructive button (Activity "اخفيه"), [danger] text on it. */
    val dangerSoft: Color = Color(0xFFFDF0EE),
    /** Border of a [dangerSoft] button. */
    val dangerBorder: Color = Color(0xFFF2C9C2),
    val celebrate: Color = Color(0xFFFFF4D6),
    /** Warm background of the child tabs (Home, Favorites). */
    val childBackground: Color = Color(0xFFFFF8EC),

    /** Player / post-video background. */
    val darkBackground: Color = Color(0xFF0F1724),
    /** Parental gate background. */
    val darkBackgroundAlt: Color = Color(0xFF17243A),
    val darkSurface: Color = Color(0xFF1E2B40),
    val darkSurfaceHigh: Color = Color(0xFF24364F),
    val onDark: Color = Color(0xFFFFFFFF),
    /** derived: secondary text on dark surfaces. */
    val onDarkMuted: Color = Color(0xFFFFFFFF).copy(alpha = 0.64f),
    /** Solid secondary text on dark screens (Up Next); passes WCAG AA on [darkBackground]. */
    val onDarkSecondary: Color = Color(0xFFB8C2D3),
    /** Soft green on dark screens ("خلّصته!" on Up Next). */
    val successOnDark: Color = Color(0xFFA8E6BF),

    /** derived: scrim behind badges drawn on thumbnails. */
    val badgeScrim: Color = Color(0xFF17243A).copy(alpha = 0.85f),
    /** derived: thumbnail background while the image loads. */
    val thumbnailPlaceholder: Color = Color(0xFFC9D3E0),

    /** Warm border on the cream intro screens: page dots, outlined pills. */
    val borderWarm: Color = Color(0xFFE3D8C2),
    /** Warm container on cream screens (e.g. a segmented control's track). */
    val surfaceWarm: Color = Color(0xFFF3ECDD),
    /** Outline of an empty dot on cream screens (PIN dots in the intro). */
    val outlineWarm: Color = Color(0xFFD9CCB2),
    /** Purple emphasis line on the intro ("وكل الفيديوهات مجانية للكل"). Not a link color. */
    val highlightPurple: Color = Color(0xFF6B4FD8),
)

/**
 * Colors used only inside illustrations (onboarding vectors, DoneToday confetti), never for UI roles.
 * The yellows of the illustrations reuse [FeeloColors.accent] and [FeeloColors.accentSoft].
 */
object IllustrationPalette {
    val purple = Color(0xFF7B5CE0)
    val purpleLight = Color(0xFF9B82EC)
    val lavender = Color(0xFFB9A6F5)
    val lavenderPale = Color(0xFFDCD3FA)
    val mint = Color(0xFFCFE9DA)
    val yellowMid = Color(0xFFFFDD8A)
    val cardLine = Color(0xFFEDE5D3)
    val ringTrack = Color(0xFFF1E6CE)

    /** DoneToday confetti (with [purple]). */
    val confettiBlue = Color(0xFF7EC3F0)
    val confettiRed = Color(0xFFE2604A)
    val confettiGreen = Color(0xFF3DAA6E)

    /** The app icon's purple (`feelo_logo.xml`): only behind the elephant on intro page 1. */
    val logoPurple = Color(0xFF7A61D9)
    /** The elephant's ground shadow on [logoPurple]. */
    val logoPurpleDark = Color(0xFF6A52C8)

    /** The Feelo elephant (same values as the app logo, `feelo_logo.xml`). */
    val elephantBlue = Color(0xFF8DCDF1)
    val elephantBlueDark = Color(0xFF5DAFDF)
    val elephantEar = Color(0xFFFBD5C0)
    val elephantBrow = Color(0xFF24446B)
}

/** Background / foreground pair of a collection cover. */
@Immutable
data class CoverColors(val bg: Color, val fg: Color)

/** The six collection cover palettes from CLAUDE.md. */
object CoverPalettes {
    val Letters = CoverColors(bg = Color(0xFFFFE6B0), fg = Color(0xFF8A5A00))
    val Numbers = CoverColors(bg = Color(0xFFD6E8FF), fg = Color(0xFF1A4FB5))
    val QuranAndDuas = CoverColors(bg = Color(0xFFD9F2E4), fg = Color(0xFF1F7A4A))
    val Manners = CoverColors(bg = Color(0xFFFFDCD6), fg = Color(0xFFB23A26))
    val Science = CoverColors(bg = Color(0xFFE6DEFF), fg = Color(0xFF5B3DC4))
    val Stories = CoverColors(bg = Color(0xFFFFE3C7), fg = Color(0xFFA3530E))

    val all: List<CoverColors> = listOf(Letters, Numbers, QuranAndDuas, Manners, Science, Stories)
}

/** Whether a component sits on a light screen or on a dark (player / gate) screen. */
enum class SurfaceTone { Light, Dark }

internal val LocalFeeloColors = staticCompositionLocalOf { FeeloColors() }
