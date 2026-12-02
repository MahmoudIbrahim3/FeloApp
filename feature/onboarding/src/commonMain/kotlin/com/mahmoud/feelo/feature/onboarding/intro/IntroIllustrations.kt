package com.mahmoud.feelo.feature.onboarding.intro

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.feelo.core.designsystem.component.Text
import com.mahmoud.feelo.core.designsystem.preview.FeeloPreview
import com.mahmoud.feelo.core.designsystem.theme.FeeloColors
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.designsystem.theme.IllustrationPalette
import com.mahmoud.feelo.feature.onboarding.resources.Res
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_age_range
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_age_years
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_by_count
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_by_time
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_minutes_today
import org.jetbrains.compose.resources.stringResource

/** Gap between a vector and the small UI part under it (pills, segment, PIN dots). */
private val PartGap = 28.dp

/** The minutes shown in the middle of the page-3 ring. */
private const val SAMPLE_MINUTES = 30

/**
 * The illustration of intro page [page] (0-based). Decorative: hidden from screen readers and
 * not clickable. It keeps its design size and scales down (never up) to fit the space it gets,
 * so short phones and large font scales keep the text whole.
 */
@Composable
internal fun IntroIllustration(page: Int, modifier: Modifier = Modifier) {
    ScaleDownToFit(modifier.clearAndSetSemantics { }) {
        when (page) {
            0 -> ElephantIllustration()
            1 -> CuratedIllustration()
            2 -> LimitIllustration()
            else -> ParentLockIllustration()
        }
    }
}

// region Pages

/** Page 1: the Feelo elephant on the app icon's purple, like the icon on the store. */
@Composable
private fun ElephantIllustration() {
    val colors = FeeloTheme.colors
    val vector = remember(colors) { elephantVector(colors) }
    Image(vector, contentDescription = null, modifier = Modifier.size(300.dp))
}

/** Page 2: stacked video cards, then the three age bands. */
@Composable
private fun CuratedIllustration() {
    val colors = FeeloTheme.colors
    val vector = remember(colors) { videoCardsVector(colors) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(vector, contentDescription = null, modifier = Modifier.size(width = 280.dp, height = 230.dp))
        Spacer(Modifier.height(PartGap))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AgePill(stringResource(Res.string.onb_intro_age_years, 3.toString(), 5.toString()), selected = true)
            AgePill(stringResource(Res.string.onb_intro_age_range, 6.toString(), 8.toString()), selected = false)
            AgePill(stringResource(Res.string.onb_intro_age_range, 9.toString(), 12.toString()), selected = false)
        }
    }
}

/** Page 3: the daily-limit ring with "30 دقيقة النهارده", then videos / time. */
@Composable
private fun LimitIllustration() {
    val colors = FeeloTheme.colors
    val vector = remember(colors) { limitRingVector(colors) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
            Image(vector, contentDescription = null, modifier = Modifier.size(260.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = SAMPLE_MINUTES.toString(),
                    style = FeeloTheme.typography.displayLarge.copy(fontSize = 56.sp, lineHeight = 64.sp, fontWeight = FontWeight.Bold),
                    color = colors.ink,
                )
                Spacer(Modifier.height(6.dp))
                Text(stringResource(Res.string.onb_intro_minutes_today), style = FeeloTheme.typography.bodyMedium, color = colors.muted)
            }
        }
        Spacer(Modifier.height(PartGap))
        Row(Modifier.background(colors.surfaceWarm, FeeloTheme.shapes.pill).padding(4.dp)) {
            Segment(stringResource(Res.string.onb_intro_by_count), selected = false)
            Segment(stringResource(Res.string.onb_intro_by_time), selected = true)
        }
    }
}

/** Page 4: the padlock, then a half-typed PIN. */
@Composable
private fun ParentLockIllustration() {
    val colors = FeeloTheme.colors
    // The keyhole shows the screen's background through the lock.
    val vector = remember(colors) { padlockVector(colors, keyhole = colors.childBackground) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(vector, contentDescription = null, modifier = Modifier.size(width = 260.dp, height = 250.dp))
        Spacer(Modifier.height(PartGap))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(4) { index ->
                val dot = Modifier.size(14.dp)
                if (index < 2) {
                    Box(dot.background(colors.accent, FeeloTheme.shapes.pill))
                } else {
                    Box(dot.border(2.dp, colors.outlineWarm, FeeloTheme.shapes.pill))
                }
            }
        }
    }
}

// endregion

// region Small UI parts (illustration only)

@Composable
private fun AgePill(text: String, selected: Boolean) {
    val colors = FeeloTheme.colors
    val shape = FeeloTheme.shapes.pill
    val base = if (selected) {
        Modifier.background(colors.accent, shape)
    } else {
        Modifier.background(colors.surface, shape).border(1.5.dp, colors.borderWarm, shape)
    }
    Text(
        text = text,
        modifier = base.padding(vertical = 9.dp, horizontal = 16.dp),
        style = pillTextStyle(selected),
        color = if (selected) colors.onAccent else colors.muted,
    )
}

@Composable
private fun Segment(text: String, selected: Boolean) {
    val colors = FeeloTheme.colors
    Text(
        text = text,
        modifier = (if (selected) Modifier.background(colors.surface, FeeloTheme.shapes.pill) else Modifier)
            .padding(vertical = 8.dp, horizontal = 18.dp),
        style = pillTextStyle(selected),
        color = if (selected) colors.ink else colors.muted,
    )
}

/** 14sp: SemiBold when selected (Cairo has no 500), regular otherwise. */
@Composable
private fun pillTextStyle(selected: Boolean) =
    if (selected) FeeloTheme.typography.labelMedium else FeeloTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal)

// endregion

/**
 * Measures its single child at its own size and scales it down (around its center) when the
 * space is smaller, in width or height. Never scales up.
 */
@Composable
private fun ScaleDownToFit(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val placeable = measurables.first().measure(Constraints())
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else placeable.height
        val scale = minOf(
            1f,
            width.toFloat() / placeable.width.coerceAtLeast(1),
            height.toFloat() / placeable.height.coerceAtLeast(1),
        )
        layout(width, height) {
            placeable.placeWithLayer((width - placeable.width) / 2, (height - placeable.height) / 2) {
                scaleX = scale
                scaleY = scale
            }
        }
    }
}

// region Vectors (converted 1:1 from the design SVGs; one viewBox unit = 1dp)

private fun elephantVector(colors: FeeloColors): ImageVector =
    ImageVector.Builder("IntroElephant", 300.dp, 300.dp, 300f, 300f).apply {
        // The app icon's purple, so the first page looks like the icon on the store.
        circle(IllustrationPalette.logoPurple, 150f, 150f, 128f)
        // Sparkles on the cream background, outside the circle (they get lost on purple).
        circle(colors.accent, 30f, 40f, 5f)
        circle(IllustrationPalette.lavender, 272f, 60f, 4f)
        circle(colors.accent, 262f, 262f, 6f, alpha = 0.6f)
        // Ground shadow under the trunk.
        ellipse(IllustrationPalette.logoPurpleDark, 150f, 232f, 70f, 10f)
        // The Feelo logo's elephant without its purple tile (feelo_logo.xml, 180×180 viewport),
        // scaled 1.3× and centered in the circle.
        group(scaleX = 1.3f, scaleY = 1.3f, translationX = 33f, translationY = 18f) {
            logoElephant(colors)
        }
    }.build()

/** The paths of `feelo_logo.xml`, minus the background square. */
private fun ImageVector.Builder.logoElephant(colors: FeeloColors) {
    val palette = IllustrationPalette
    // Ears: outer, then inner.
    addPath(
        addPathNodes("M13.1,80a23.6,33.75 0 1,0 47.2,0a23.6,33.75 0 1,0 -47.2,0zM119.7,80a23.6,33.75 0 1,0 47.2,0a23.6,33.75 0 1,0 -47.2,0z"),
        fill = SolidColor(palette.elephantBlueDark),
    )
    addPath(
        addPathNodes("M20.5,81.6a15,23.9 0 1,0 30,0a15,23.9 0 1,0 -30,0zM129.5,81.6a15,23.9 0 1,0 30,0a15,23.9 0 1,0 -30,0z"),
        fill = SolidColor(palette.elephantEar),
    )
    // Trunk, outlined.
    addPath(
        addPathNodes(
            "M81.8,118L82,126C83,139 92,151.2 107.5,151.2C118,151.2 126,146 128.8,140.5C131.5,134.5 127.5,128.2 121.5,128.2" +
                "C116.5,128.2 114,131 111,132.8C106,135.6 100.5,134 99.2,129L98,118z",
        ),
        fill = SolidColor(palette.elephantBlue),
        stroke = SolidColor(palette.elephantBlueDark),
        strokeLineWidth = 2.6f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Round,
    )
    // Head.
    addPath(
        addPathNodes("M46.75,86.55a43.25,40.3 0 1,0 86.5,0a43.25,40.3 0 1,0 -86.5,0z"),
        fill = SolidColor(palette.elephantBlue),
    )
    // Brows.
    addPath(
        addPathNodes("M65.6,68.9Q72.1,64.3 78.6,68.9M101.4,68.9Q107.9,64.3 114.4,68.9"),
        stroke = SolidColor(palette.elephantBrow),
        strokeLineWidth = 2.6f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
    // Eyes and their shine.
    addPath(
        addPathNodes("M65,83.25a7.25,7.25 0 1,0 14.5,0a7.25,7.25 0 1,0 -14.5,0zM100.5,83.25a7.25,7.25 0 1,0 14.5,0a7.25,7.25 0 1,0 -14.5,0z"),
        fill = SolidColor(colors.ink),
    )
    addPath(
        addPathNodes("M72.2,80.9a2.4,2.4 0 1,0 4.8,0a2.4,2.4 0 1,0 -4.8,0zM107.85,80.9a2.4,2.4 0 1,0 4.8,0a2.4,2.4 0 1,0 -4.8,0z"),
        fill = SolidColor(colors.surface),
    )
}

private fun videoCardsVector(colors: FeeloColors): ImageVector =
    ImageVector.Builder("IntroVideoCards", 280.dp, 230.dp, 280f, 230f).apply {
        circle(colors.accentSoft, 140f, 115f, 112f)
        group(rotate = -8f, pivotX = 133f, pivotY = 86f) {
            roundRect(IllustrationPalette.lavenderPale, 58f, 34f, 150f, 104f, 20f)
        }
        group(rotate = 6f, pivotX = 147f, pivotY = 92f) {
            roundRect(IllustrationPalette.mint, 72f, 40f, 150f, 104f, 20f)
        }
        roundRect(colors.surface, 52f, 62f, 176f, 122f, 22f)
        roundRect(IllustrationPalette.yellowMid, 64f, 74f, 152f, 82f, 14f)
        circle(colors.surface, 140f, 115f, 24f)
        path(fill = SolidColor(IllustrationPalette.purple)) {
            moveTo(134f, 104f)
            lineTo(134f, 126f)
            lineTo(152f, 115f)
            close()
        }
        roundRect(IllustrationPalette.cardLine, 64f, 166f, 90f, 8f, 4f)
        circle(IllustrationPalette.lavender, 30f, 60f, 5f)
        circle(colors.accent, 254f, 190f, 5f)
    }.build()

private fun limitRingVector(colors: FeeloColors): ImageVector =
    ImageVector.Builder("IntroLimitRing", 260.dp, 260.dp, 260f, 260f).apply {
        circle(colors.accentSoft, 130f, 130f, 124f)
        circle(colors.surface, 130f, 130f, 92f)
        path(stroke = SolidColor(IllustrationPalette.ringTrack), strokeLineWidth = 16f) {
            ellipseOutline(130f, 130f, 92f, 92f)
        }
        // 70% of the ring, clockwise from 12 o'clock: ends at 252°.
        path(stroke = SolidColor(colors.accent), strokeLineWidth = 16f, strokeLineCap = StrokeCap.Round) {
            moveTo(130f, 38f)
            arcTo(92f, 92f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 42.50f, y1 = 158.43f)
        }
        circle(IllustrationPalette.lavender, 236f, 58f, 5f)
        circle(colors.accent, 22f, 200f, 5f)
    }.build()

private fun padlockVector(colors: FeeloColors, keyhole: Color): ImageVector =
    ImageVector.Builder("IntroPadlock", 260.dp, 250.dp, 260f, 250f).apply {
        circle(colors.accentSoft, 130f, 125f, 118f)
        // Shackle.
        path(stroke = SolidColor(IllustrationPalette.purpleLight), strokeLineWidth = 16f, strokeLineCap = StrokeCap.Round) {
            moveTo(96f, 112f)
            verticalLineTo(88f)
            arcToRelative(34f, 34f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = 68f, dy1 = 0f)
            verticalLineTo(112f)
        }
        roundRect(IllustrationPalette.purple, 72f, 104f, 116f, 96f, 24f)
        circle(keyhole, 130f, 144f, 12f)
        roundRect(keyhole, 125f, 148f, 10f, 24f, 5f)
        circle(colors.accent, 226f, 64f, 6f)
        circle(IllustrationPalette.lavender, 34f, 186f, 5f)
    }.build()

private fun ImageVector.Builder.circle(color: Color, cx: Float, cy: Float, r: Float, alpha: Float = 1f) =
    ellipse(color, cx, cy, r, r, alpha)

private fun ImageVector.Builder.ellipse(color: Color, cx: Float, cy: Float, rx: Float, ry: Float, alpha: Float = 1f) =
    path(fill = SolidColor(color), fillAlpha = alpha) { ellipseOutline(cx, cy, rx, ry) }

private fun ImageVector.Builder.roundRect(color: Color, x: Float, y: Float, w: Float, h: Float, r: Float) =
    path(fill = SolidColor(color)) {
        moveTo(x + r, y)
        lineTo(x + w - r, y)
        arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + w, y1 = y + r)
        lineTo(x + w, y + h - r)
        arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + w - r, y1 = y + h)
        lineTo(x + r, y + h)
        arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x, y1 = y + h - r)
        lineTo(x, y + r)
        arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + r, y1 = y)
        close()
    }

/** A full ellipse as two half arcs. */
private fun PathBuilder.ellipseOutline(cx: Float, cy: Float, rx: Float, ry: Float) {
    moveTo(cx - rx, cy)
    arcToRelative(rx, ry, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 2 * rx, dy1 = 0f)
    arcToRelative(rx, ry, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -2 * rx, dy1 = 0f)
    close()
}

// endregion

@Preview
@Composable
private fun IntroIllustrationsPreview() = FeeloPreview {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        repeat(INTRO_PAGE_COUNT) { IntroIllustration(it) }
    }
}
