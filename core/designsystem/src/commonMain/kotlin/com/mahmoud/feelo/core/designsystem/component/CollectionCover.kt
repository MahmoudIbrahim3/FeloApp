package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.feelo.core.designsystem.icon.FeeloIcons
import com.mahmoud.feelo.core.designsystem.preview.FeeloPreview
import com.mahmoud.feelo.core.designsystem.preview.ShowcaseColumn
import com.mahmoud.feelo.core.designsystem.resources.Res
import com.mahmoud.feelo.core.designsystem.resources.showcase_glyph_letters
import com.mahmoud.feelo.core.designsystem.resources.showcase_glyph_long
import com.mahmoud.feelo.core.designsystem.resources.showcase_letters
import com.mahmoud.feelo.core.designsystem.resources.showcase_manners
import com.mahmoud.feelo.core.designsystem.resources.showcase_numbers
import com.mahmoud.feelo.core.designsystem.resources.showcase_quran
import com.mahmoud.feelo.core.designsystem.resources.showcase_science
import com.mahmoud.feelo.core.designsystem.resources.showcase_stories
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.designsystem.theme.CoverColors
import com.mahmoud.feelo.core.designsystem.theme.CoverPalettes
import com.mahmoud.feelo.core.model.CoverMark
import com.mahmoud.feelo.core.model.CoverStyle
import org.jetbrains.compose.resources.stringResource

/**
 * Collection cover: unified color tile with a glyph or an icon — never a thumbnail.
 * The tile is [size] square (84dp default, ≥ 56dp child touch target) with the title under it.
 * The whole cover is exactly [size] wide, so a row of covers is evenly spaced whatever the
 * titles. A title takes up to two lines, then ends with "…"; the room for both lines is always kept,
 * so the row's height does not change while it scrolls. [isNew] puts a "جديد" badge on the tile.
 */
@Composable
fun CollectionCover(
    style: CoverStyle,
    title: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = FeeloTheme.sizes.collectionCover,
    tileShape: Shape = FeeloTheme.shapes.cardSmall,
    titleStyle: TextStyle = FeeloTheme.typography.labelLarge,
    isNew: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .width(size)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            CoverTile(style = style, size = size, shape = tileShape)
            if (isNew) NewBadge(Modifier.align(Alignment.TopStart).padding(FeeloTheme.spacing.xxs))
        }
        if (title != null) {
            Spacer(Modifier.height(FeeloTheme.spacing.xs))
            Text(
                text = title,
                style = titleStyle,
                color = FeeloTheme.colors.ink,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * The colored tile alone (also used by the parent dashboard). A short glyph ("أ ب") is 36% of the
 * tile; a whole word ("رمضان") shrinks until it fits on one line, never cut.
 */
@Composable
fun CoverTile(style: CoverStyle, size: Dp, modifier: Modifier = Modifier, shape: Shape = FeeloTheme.shapes.cardSmall) {
    val fg = Color(style.fg)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(style.bg)),
        contentAlignment = Alignment.Center,
    ) {
        when (val mark = style.mark) {
            is CoverMark.Glyph -> with(LocalDensity.current) {
                // From dp, not sp: the tile does not grow with the system font size, so neither does the glyph.
                val fontSize = (size * 0.36f).toSp()
                Text(
                    text = mark.text,
                    style = FeeloTheme.typography.displayLarge.merge(
                        TextStyle(fontSize = fontSize, lineHeight = (size * 0.5f).toSp()),
                    ),
                    color = fg,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = (size * 0.14f).toSp(),
                        maxFontSize = fontSize,
                        stepSize = 0.5.sp,
                    ),
                    modifier = Modifier.padding(horizontal = size * 0.08f),
                )
            }

            is CoverMark.Icon -> Icon(
                icon = FeeloIcons.forCoverKey(mark.key),
                contentDescription = null,
                tint = fg,
                size = size * 0.42f,
            )
        }
    }
}

/** Builds a [CoverStyle] from one of the [CoverPalettes]. */
fun CoverColors.toCoverStyle(mark: CoverMark): CoverStyle =
    CoverStyle(bg = bg.toArgbLong(), fg = fg.toArgbLong(), mark = mark)

private fun Color.toArgbLong(): Long {
    fun channel(v: Float) = (v * 255f + 0.5f).toLong()
    return (channel(alpha) shl 24) or (channel(red) shl 16) or (channel(green) shl 8) or channel(blue)
}

// region Showcase

@Composable
fun CollectionCoverShowcase() {
    val covers = listOf(
        CoverPalettes.Letters.toCoverStyle(CoverMark.Glyph(stringResource(Res.string.showcase_glyph_letters))) to
            stringResource(Res.string.showcase_letters),
        CoverPalettes.Numbers.toCoverStyle(CoverMark.Glyph("123")) to
            stringResource(Res.string.showcase_numbers),
        // A whole word: it must shrink to fit the tile.
        CoverPalettes.QuranAndDuas.toCoverStyle(CoverMark.Glyph(stringResource(Res.string.showcase_glyph_long))) to
            stringResource(Res.string.showcase_glyph_long),
        CoverPalettes.QuranAndDuas.toCoverStyle(CoverMark.Icon("book")) to stringResource(Res.string.showcase_quran),
        CoverPalettes.Manners.toCoverStyle(CoverMark.Icon("heart")) to stringResource(Res.string.showcase_manners),
        CoverPalettes.Science.toCoverStyle(CoverMark.Icon("leaf")) to stringResource(Res.string.showcase_science),
        CoverPalettes.Stories.toCoverStyle(CoverMark.Icon("moon")) to stringResource(Res.string.showcase_stories),
    )
    ShowcaseColumn {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(covers.size) { i ->
                val (style, title) = covers[i]
                CollectionCover(style = style, title = title, onClick = {})
            }
        }
    }
}

@Preview
@Composable
private fun CollectionCoverPreview() = FeeloPreview { CollectionCoverShowcase() }

// endregion
