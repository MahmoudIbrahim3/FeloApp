package com.mahmoud.feelo.feature.child.done

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.feelo.core.designsystem.component.Icon
import com.mahmoud.feelo.core.designsystem.component.PrimaryButton
import com.mahmoud.feelo.core.designsystem.component.PrimaryButtonTone
import com.mahmoud.feelo.core.designsystem.component.QuotaDots
import com.mahmoud.feelo.core.designsystem.component.ScaleDownToFit
import com.mahmoud.feelo.core.designsystem.component.Text
import com.mahmoud.feelo.core.designsystem.icon.FeeloIcons
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.designsystem.theme.IllustrationPalette
import com.mahmoud.feelo.core.model.QuotaUnit
import com.mahmoud.feelo.feature.child.resources.Res
import com.mahmoud.feelo.feature.child.resources.child_done_ask_parent
import com.mahmoud.feelo.feature.child.resources.child_done_home
import com.mahmoud.feelo.feature.child.resources.child_done_next
import com.mahmoud.feelo.feature.child.resources.child_done_subtitle
import com.mahmoud.feelo.feature.child.resources.child_done_subtitle_time
import com.mahmoud.feelo.feature.child.resources.child_done_title
import com.mahmoud.feelo.feature.child.resources.child_done_title_no_name
import com.mahmoud.feelo.feature.child.resources.child_done_watched
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** DoneToday: shown when today's limit is used up. */
@Composable
fun DoneTodayRoute(
    viewModel: DoneTodayViewModel,
    onEffect: (DoneTodayEffect) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect(onEffect)
    }
    DoneTodayScreen(state, viewModel::onEvent)
}

@Composable
fun DoneTodayScreen(
    state: DoneTodayUiState,
    onEvent: (DoneTodayEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FeeloTheme.colors
    val spacing = FeeloTheme.spacing
    val ready = state as? DoneTodayUiState.Ready
    val minutesLimit = ready?.quota?.unit == QuotaUnit.Seconds
    val center = TextAlign.Center
    Column(
        modifier
            .fillMaxSize()
            .background(colors.celebrate)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = spacing.gutter, end = spacing.gutter, bottom = spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The illustration takes the height the text and buttons leave, sits right above the
        // text, and shrinks on short screens so nothing overlaps.
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            ScaleDownToFit(Modifier.fillMaxWidth().heightIn(max = CelebrationSize)) { Celebration() }
        }
        Spacer(Modifier.height(spacing.xxxl))
        val name = ready?.childName?.trim().orEmpty()
        Text(
            // Empty while loading, so "بطل" never flashes before the name arrives.
            text = when {
                ready == null -> ""
                name.isEmpty() -> stringResource(Res.string.child_done_title_no_name)
                else -> stringResource(Res.string.child_done_title, name)
            },
            style = FeeloTheme.typography.displayLarge,
            color = colors.ink,
            textAlign = center,
        )
        Spacer(Modifier.height(spacing.md))
        Text(
            text = stringResource(if (minutesLimit) Res.string.child_done_subtitle_time else Res.string.child_done_subtitle),
            style = FeeloTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
            textAlign = center,
        )
        // One dot per allowed video, all filled. A minutes limit has no countable steps.
        if (ready != null && !minutesLimit) {
            val total = ready.quota.total
            Spacer(Modifier.height(spacing.md))
            QuotaDots(
                used = total,
                total = total,
                dotSize = 12.dp,
                outlined = true,
                accessibilityLabel = pluralStringResource(Res.plurals.child_done_watched, total, total.toString()),
            )
        }
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(Res.string.child_done_next),
            style = FeeloTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            color = colors.muted,
            textAlign = center,
        )
        // Keeps the buttons pinned to the bottom with some air above them.
        Spacer(Modifier.weight(0.25f).heightIn(min = spacing.xl))
        PrimaryButton(
            text = stringResource(Res.string.child_done_home),
            onClick = { onEvent(DoneTodayEvent.HomeClicked) },
            tone = PrimaryButtonTone.Ink,
            shape = FeeloTheme.shapes.card,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(spacing.lg))
        Box(
            Modifier
                .defaultMinSize(minHeight = FeeloTheme.sizes.minTouchTarget)
                .clip(FeeloTheme.shapes.pill)
                .clickable(role = Role.Button) { onEvent(DoneTodayEvent.AskParentClicked) }
                .padding(horizontal = spacing.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.child_done_ask_parent),
                style = FeeloTheme.typography.labelLarge,
                color = colors.ink,
                textAlign = center,
            )
        }
    }
}

/** The halo with the star medallion (its confetti stay inside this square). */
private val CelebrationSize = 260.dp

/**
 * Star medallion on a soft halo, with four confetti squares near the halo's diagonal corners
 * (blue top-start, red top-end, purple bottom-start, green bottom-end; start = right in RTL,
 * and offsets follow the layout direction). Decorative only.
 */
@Composable
private fun Celebration() {
    val colors = FeeloTheme.colors
    Box(Modifier.size(CelebrationSize).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(CelebrationSize).background(colors.accent.copy(alpha = 0.2f), FeeloTheme.shapes.pill))
        Box(Modifier.size(180.dp).background(colors.accent, FeeloTheme.shapes.pill), contentAlignment = Alignment.Center) {
            Icon(icon = FeeloIcons.StarFilled, contentDescription = null, tint = colors.surface, size = 92.dp)
        }
        Confetti(IllustrationPalette.confettiBlue, Modifier.offset(x = (-104).dp, y = (-92).dp))
        Confetti(IllustrationPalette.confettiRed, Modifier.offset(x = 96.dp, y = (-88).dp))
        Confetti(IllustrationPalette.purple, Modifier.offset(x = (-112).dp, y = 86.dp))
        Confetti(IllustrationPalette.confettiGreen, Modifier.offset(x = 96.dp, y = 94.dp))
    }
}

@Composable
private fun Confetti(color: Color, modifier: Modifier) {
    // Small decorative squares: 18dp with 4dp corners (the 8dp badge shape would look round).
    Box(modifier.size(18.dp).background(color, RoundedCornerShape(4.dp)))
}
