package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahmoud.feelo.core.designsystem.icon.FeeloIcons
import com.mahmoud.feelo.core.designsystem.preview.FeeloPreview
import com.mahmoud.feelo.core.designsystem.preview.ShowcaseColumn
import com.mahmoud.feelo.core.designsystem.resources.Res
import com.mahmoud.feelo.core.designsystem.resources.ds_age_years
import com.mahmoud.feelo.core.designsystem.resources.ds_age_years_ten_plus
import com.mahmoud.feelo.core.designsystem.resources.ds_avatar_color
import com.mahmoud.feelo.core.designsystem.resources.ds_by_time
import com.mahmoud.feelo.core.designsystem.resources.ds_hours_short
import com.mahmoud.feelo.core.designsystem.resources.ds_minutes_short
import com.mahmoud.feelo.core.designsystem.resources.showcase_child_1
import com.mahmoud.feelo.core.designsystem.resources.showcase_glyph_letters
import com.mahmoud.feelo.core.designsystem.resources.showcase_letters
import com.mahmoud.feelo.core.designsystem.resources.showcase_stories
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.designsystem.theme.CoverPalettes
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.CoverMark
import com.mahmoud.feelo.core.model.CoverStyle
import com.mahmoud.feelo.core.model.DailyLimit
import org.jetbrains.compose.resources.stringResource

/**
 * Avatar colors of ChildSetup.png, in order. Stored as ARGB on the profile, so this list can
 * grow without breaking saved profiles. Yellow and blue are the accent and primary tokens.
 */
object AvatarColors {
    val all: List<Long> = listOf(0xFFFFB627, 0xFF2563D9, 0xFF3DAA6E, 0xFF7B5CE0, 0xFFE2604A)
    val default: Long get() = all.first()
}

/** The first and last age of a band, e.g. 6 and 8. */
fun AgeBand.years(): Pair<Int, Int> = when (this) {
    AgeBand.A3_5 -> 3 to 5
    AgeBand.A6_8 -> 6 to 8
    AgeBand.A9_12 -> 9 to 12
}

/**
 * "6–8 سنين", or "9–12 سنة" (Arabic uses the singular after ten).
 * [isolated] wraps "6–8" in a left-to-right isolate, so next to Arabic text (e.g. after a name)
 * it always reads "6–8" and never merges with the words around it.
 */
@Composable
fun ageBandLabel(band: AgeBand, isolated: Boolean = false): String {
    val (from, to) = band.years()
    val res = if (to >= 10) Res.string.ds_age_years_ten_plus else Res.string.ds_age_years
    // The format is "%1$s–%2$s …": opening the isolate before "from" and closing it after "to"
    // isolates the whole range, dash included.
    return if (isolated) {
        stringResource(res, LTR_ISOLATE + from, "$to$POP_ISOLATE")
    } else {
        stringResource(res, from.toString(), to.toString())
    }
}

/** "6–8" without the unit, for sentences like "مناسبة لسن 6–8". [isolated]: see [ageBandLabel]. */
fun ageBandRange(band: AgeBand, isolated: Boolean = false): String {
    val (from, to) = band.years()
    return if (isolated) ltrIsolate("$from–$to") else "$from–$to"
}

/** Wraps [text] (numbers like "6–8" or "+3") in a left-to-right isolate for RTL sentences. */
fun ltrIsolate(text: String): String = "$LTR_ISOLATE$text$POP_ISOLATE"

/**
 * Wraps user text (a child's nickname) in a first-strong isolate: it takes the direction of its own
 * first letter, so a Latin name in an Arabic sentence ("لـ%1$s") never reorders the words around it.
 */
fun nameIsolate(text: String): String = "$FIRST_STRONG_ISOLATE$text$POP_ISOLATE"

/** Unicode LEFT-TO-RIGHT ISOLATE, FIRST STRONG ISOLATE and POP DIRECTIONAL ISOLATE. */
private const val LTR_ISOLATE = "\u2066"
private const val FIRST_STRONG_ISOLATE = "\u2068"
private const val POP_ISOLATE = "\u2069"

/**
 * Daily limit: 3 / 5 / 10 videos or "بالوقت". Choosing بالوقت shows a second row of minute
 * options, labelled "15 د" and, for whole hours, "1 س" / "2 س". Used in onboarding
 * (SetupCollections.png) and on the dashboard (Parent.png).
 */
@Composable
fun DailyLimitPicker(
    limit: DailyLimit,
    onChange: (DailyLimit) -> Unit,
    videoOptions: List<Int>,
    minuteOptions: List<Int>,
    defaultMinutes: Int,
    modifier: Modifier = Modifier,
) {
    val byTime = stringResource(Res.string.ds_by_time)
    val labels = videoOptions.map { it.toString() } + byTime
    val selected = when (limit) {
        is DailyLimit.Videos -> videoOptions.indexOf(limit.count).takeIf { it >= 0 } ?: -1
        is DailyLimit.Minutes -> videoOptions.size
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(FeeloTheme.spacing.sm)) {
        SegmentedControl(
            options = labels,
            selectedIndex = selected,
            onSelect = { index ->
                val next = if (index < videoOptions.size) {
                    DailyLimit.Videos(videoOptions[index])
                } else {
                    (limit as? DailyLimit.Minutes) ?: DailyLimit.Minutes(defaultMinutes)
                }
                if (next != limit) onChange(next)
            },
        )
        if (limit is DailyLimit.Minutes) {
            SegmentedControl(
                options = minuteOptions.map { minuteOptionLabel(it) },
                selectedIndex = minuteOptions.indexOf(limit.minutes),
                onSelect = { index -> onChange(DailyLimit.Minutes(minuteOptions[index])) },
            )
        }
    }
}

/** "15 د", or "1 س" / "2 س" for whole hours. */
@Composable
private fun minuteOptionLabel(minutes: Int): String =
    if (minutes >= MINUTES_PER_HOUR && minutes % MINUTES_PER_HOUR == 0) {
        stringResource(Res.string.ds_hours_short, (minutes / MINUTES_PER_HOUR).toString())
    } else {
        stringResource(Res.string.ds_minutes_short, minutes.toString())
    }

private const val MINUTES_PER_HOUR = 60

/**
 * Five rounded color squares, each showing the child's [initial] in white. The selected one has a
 * navy border and a navy check badge on its top-end corner.
 */
@Composable
fun AvatarColorPicker(
    selected: Long,
    onSelect: (Long) -> Unit,
    initial: String,
    modifier: Modifier = Modifier,
    colors: List<Long> = AvatarColors.all,
) {
    val tokens = FeeloTheme.colors
    val shape = FeeloTheme.shapes.cardSmall
    Row(
        modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        colors.forEachIndexed { index, argb ->
            val isSelected = argb == selected
            val description = stringResource(Res.string.ds_avatar_color, (index + 1).toString())
            // The badge sits outside the clipped tile, so the tile and the badge are siblings.
            Box(Modifier.size(56.dp)) {
                Box(
                    Modifier
                        .matchParentSize()
                        .clip(shape)
                        .background(Color(argb))
                        .then(if (isSelected) Modifier.border(3.dp, tokens.ink, shape) else Modifier)
                        .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(argb) })
                        .semantics { contentDescription = description },
                    contentAlignment = Alignment.Center,
                ) {
                    if (initial.isNotBlank()) {
                        Text(text = initial, style = FeeloTheme.typography.displayLarge, color = tokens.onPrimary)
                    }
                }
                if (isSelected) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            // Half outside the corner; offset follows the layout direction (left in RTL).
                            .offset(x = 7.dp, y = (-7).dp)
                            .size(22.dp)
                            .background(tokens.ink, FeeloTheme.shapes.pill)
                            .border(2.dp, tokens.background, FeeloTheme.shapes.pill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(FeeloIcons.Check, contentDescription = null, tint = tokens.onPrimary, size = 12.dp)
                    }
                }
            }
        }
    }
}

/**
 * One row of the three age bands as pills. Selected = navy fill with white text (ChildSetup);
 * the others are white with a border.
 */
@Composable
fun AgeBandPicker(
    selected: AgeBand?,
    onSelect: (AgeBand) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(FeeloTheme.spacing.sm),
    ) {
        AgeBand.entries.forEach { band ->
            AgeBandOption(ageBandLabel(band), band == selected, { onSelect(band) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AgeBandOption(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = FeeloTheme.colors
    val shape = FeeloTheme.shapes.pill
    val background by animateColorAsState(if (selected) colors.ink else colors.surface, label = "ageBg")
    val content by animateColorAsState(if (selected) colors.onDark else colors.ink, label = "ageText")
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .height(52.dp)
            .pressScale(interaction)
            .clip(shape)
            .background(background)
            .then(if (selected) Modifier else Modifier.border(1.5.dp, colors.border, shape))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = FeeloTheme.typography.titleMedium, color = content)
    }
}

/**
 * A collection to switch on or off during setup (step 4): always on its own cover color, name in
 * ink. On = navy 3dp border and a yellow check; off = a thin border and an empty white ring.
 */
@Composable
fun CollectionPickCard(
    title: String,
    style: CoverStyle,
    selected: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FeeloTheme.colors
    val shape = FeeloTheme.shapes.cardSmall
    Row(
        modifier
            .height(72.dp)
            .clip(shape)
            .background(Color(style.bg))
            .border(if (selected) 3.dp else 1.5.dp, if (selected) colors.ink else colors.border, shape)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = onToggle)
            .padding(horizontal = FeeloTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = FeeloTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Box(
                Modifier.size(24.dp).background(colors.accent, FeeloTheme.shapes.pill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(FeeloIcons.Check, contentDescription = null, tint = colors.onAccent, size = 16.dp)
            }
        } else {
            Box(
                Modifier
                    .size(24.dp)
                    .background(colors.surface, FeeloTheme.shapes.pill)
                    .border(1.5.dp, colors.border, FeeloTheme.shapes.pill),
            )
        }
    }
}

/** Rounded progress bar (Parent.png "النهارده" card). [fraction] is clamped to 0..1. */
@Composable
fun ProgressTrack(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = FeeloTheme.colors.accent,
    track: Color = FeeloTheme.colors.divider,
) {
    Box(modifier.fillMaxWidth().height(10.dp).background(track, FeeloTheme.shapes.pill)) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(10.dp)
                .background(color, FeeloTheme.shapes.pill),
        )
    }
}

// region Showcase

@Composable
fun SetupControlsShowcase() {
    var limit by remember { mutableStateOf<DailyLimit>(DailyLimit.Videos(3)) }
    var color by remember { mutableStateOf(AvatarColors.default) }
    var band by remember { mutableStateOf<AgeBand?>(AgeBand.A6_8) }
    var letters by remember { mutableStateOf(true) }
    ShowcaseColumn {
        DailyLimitPicker(limit, { limit = it }, listOf(3, 5, 10), listOf(15, 30, 45, 60, 120), 30)
        AvatarColorPicker(color, { color = it }, initial = stringResource(Res.string.showcase_child_1).take(1))
        AgeBandPicker(band, { band = it })
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CollectionPickCard(
                title = stringResource(Res.string.showcase_letters),
                style = CoverPalettes.Letters.toCoverStyle(CoverMark.Glyph(stringResource(Res.string.showcase_glyph_letters))),
                selected = letters,
                onToggle = { letters = it },
                modifier = Modifier.weight(1f),
            )
            CollectionPickCard(
                title = stringResource(Res.string.showcase_stories),
                style = CoverPalettes.Stories.toCoverStyle(CoverMark.Icon("moon")),
                selected = false,
                onToggle = {},
                modifier = Modifier.weight(1f),
            )
        }
        ProgressTrack(0.6f, Modifier.defaultMinSize(minHeight = 10.dp))
    }
}

@Preview
@Composable
private fun SetupControlsPreview() = FeeloPreview { SetupControlsShowcase() }

// endregion
