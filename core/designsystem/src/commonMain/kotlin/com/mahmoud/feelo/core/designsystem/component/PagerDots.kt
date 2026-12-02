package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahmoud.feelo.core.designsystem.preview.FeeloPreview
import com.mahmoud.feelo.core.designsystem.preview.ShowcaseColumn
import com.mahmoud.feelo.core.designsystem.resources.Res
import com.mahmoud.feelo.core.designsystem.resources.ds_page_of
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import org.jetbrains.compose.resources.stringResource

private val DotSize = 8.dp
private val ActiveDotWidth = 24.dp
private const val DOT_ANIMATION_MS = 250

/**
 * Page indicator of a pager: [pageCount] 8dp dots, the [currentPage] (0-based) stretched to 24dp
 * in the accent color. Dot 0 sits at the start edge (right in RTL), like the pager's first page.
 * Screen readers hear "الخطوة x من y" only.
 */
@Composable
fun PagerDots(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    val colors = FeeloTheme.colors
    val description = stringResource(Res.string.ds_page_of, (currentPage + 1).toString(), pageCount.toString())
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val active = index == currentPage
            val width by animateDpAsState(
                targetValue = if (active) ActiveDotWidth else DotSize,
                animationSpec = tween(DOT_ANIMATION_MS),
                label = "dotWidth",
            )
            val color by animateColorAsState(
                targetValue = if (active) colors.accent else colors.borderWarm,
                animationSpec = tween(DOT_ANIMATION_MS),
                label = "dotColor",
            )
            Box(Modifier.size(width = width, height = DotSize).background(color, FeeloTheme.shapes.pill))
        }
    }
}

// region Showcase

@Composable
fun PagerDotsShowcase() {
    ShowcaseColumn {
        PagerDots(pageCount = 4, currentPage = 0)
        PagerDots(pageCount = 4, currentPage = 2)
    }
}

@Preview
@Composable
private fun PagerDotsPreview() = FeeloPreview { PagerDotsShowcase() }

// endregion
