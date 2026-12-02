package com.mahmoud.feelo.feature.child.upnext

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.feelo.core.designsystem.component.DarkSystemBars
import com.mahmoud.feelo.core.designsystem.component.Icon
import com.mahmoud.feelo.core.designsystem.component.IconButtonLarge
import com.mahmoud.feelo.core.designsystem.component.IconButtonTone
import com.mahmoud.feelo.core.designsystem.component.QuotaPill
import com.mahmoud.feelo.core.designsystem.component.Text
import com.mahmoud.feelo.core.designsystem.component.VideoThumbnail
import com.mahmoud.feelo.core.designsystem.icon.FeeloIcons
import com.mahmoud.feelo.core.designsystem.text.formatDuration
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.designsystem.theme.SurfaceTone
import com.mahmoud.feelo.core.model.QuotaUnit
import com.mahmoud.feelo.core.model.Video
import com.mahmoud.feelo.feature.child.common.DarkOutlineButton
import com.mahmoud.feelo.feature.child.common.remainingDescription
import com.mahmoud.feelo.feature.child.common.remainingLabel
import com.mahmoud.feelo.feature.child.resources.Res
import com.mahmoud.feelo.feature.child.resources.child_back
import com.mahmoud.feelo.feature.child.resources.child_home_card_description
import com.mahmoud.feelo.feature.child.resources.child_home_card_description_no_collection
import com.mahmoud.feelo.feature.child.resources.child_loading
import com.mahmoud.feelo.feature.child.resources.child_upnext_finished
import com.mahmoud.feelo.feature.child.resources.child_upnext_home
import com.mahmoud.feelo.feature.child.resources.child_upnext_next_in
import com.mahmoud.feelo.feature.child.resources.child_upnext_replay
import com.mahmoud.feelo.feature.child.resources.child_upnext_tag
import com.mahmoud.feelo.feature.child.resources.child_upnext_title
import org.jetbrains.compose.resources.stringResource

/** Up Next screen: route wiring. No autoplay and no countdown. */
@Composable
fun UpNextRoute(
    viewModel: UpNextViewModel,
    onEffect: (UpNextEffect) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect(onEffect)
    }
    UpNextScreen(state, viewModel::onEvent)
}

@Composable
fun UpNextScreen(
    state: UpNextUiState,
    onEvent: (UpNextEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Dark background: light status / navigation bar icons while this screen shows.
    DarkSystemBars()
    val colors = FeeloTheme.colors
    val spacing = FeeloTheme.spacing
    Column(
        modifier
            .fillMaxSize()
            .background(colors.darkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = spacing.gutter, end = spacing.gutter, top = spacing.md, bottom = spacing.xl),
    ) {
        when (state) {
            UpNextUiState.Loading -> Text(
                text = stringResource(Res.string.child_loading),
                style = FeeloTheme.typography.bodyLarge,
                color = colors.onDarkSecondary,
            )
            is UpNextUiState.Ready -> UpNextBody(state, onEvent)
        }
    }
}

/**
 * Top bar (close + quota pill), the video that just finished with "تاني", the heading, the next
 * video in the same collection, then up to two picks by shared tag. Scrolls; the home button
 * ends the list.
 */
@Composable
private fun UpNextBody(state: UpNextUiState.Ready, onEvent: (UpNextEvent) -> Unit) {
    val colors = FeeloTheme.colors
    val spacing = FeeloTheme.spacing

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButtonLarge(
            icon = FeeloIcons.Close,
            contentDescription = stringResource(Res.string.child_back),
            onClick = { onEvent(UpNextEvent.HomeClicked) },
            tone = IconButtonTone.OnDark,
            compact = true,
            iconSize = 20.dp,
        )
        Spacer(Modifier.weight(1f))
        QuotaPill(
            used = state.quota.used,
            total = state.quota.total,
            label = remainingLabel(state.quota),
            tone = SurfaceTone.Dark,
            // A minutes limit counts seconds: no countable dots, the text says it.
            showDots = state.quota.unit == QuotaUnit.Videos,
            accessibilityLabel = remainingDescription(state.quota),
        )
    }

    state.finished?.let { finished ->
        Spacer(Modifier.height(spacing.md))
        FinishedCard(finished, onReplay = { onEvent(UpNextEvent.ReplayClicked) })
    }

    Spacer(Modifier.height(spacing.xl))
    Text(
        text = stringResource(Res.string.child_upnext_title),
        style = FeeloTheme.typography.displayMedium,
        color = colors.onDark,
    )
    Spacer(Modifier.height(spacing.lg))

    state.primary?.let { primary ->
        PrimaryChoice(
            video = primary,
            collectionTitle = state.primaryCollectionTitle.orEmpty(),
            onClick = { onEvent(UpNextEvent.ChoiceClicked(primary.youtubeId)) },
        )
    }

    state.tagPicks?.let { picks ->
        Spacer(Modifier.height(spacing.xl))
        Text(
            text = stringResource(Res.string.child_upnext_tag, picks.tag),
            style = FeeloTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
            color = colors.onDarkSecondary,
        )
        Spacer(Modifier.height(spacing.md))
        Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            picks.videos.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                    row.forEach { video ->
                        SuggestionCard(
                            video = video,
                            collectionName = state.collectionTitles[video.collectionId],
                            onClick = { onEvent(UpNextEvent.ChoiceClicked(video.youtubeId)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // One suggestion keeps its column width; the other column stays empty.
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    Spacer(Modifier.height(spacing.xl))
    DarkOutlineButton(
        text = stringResource(Res.string.child_upnext_home),
        onClick = { onEvent(UpNextEvent.HomeClicked) },
        icon = FeeloIcons.Home,
    )
}

/** "خلّصته!" with the video that just finished and the free "تاني" replay. */
@Composable
private fun FinishedCard(video: Video, onReplay: () -> Unit) {
    val colors = FeeloTheme.colors
    val spacing = FeeloTheme.spacing
    val textStyle = FeeloTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.darkSurface, FeeloTheme.shapes.card)
            .padding(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VideoThumbnail(
            thumbnailUrl = video.thumbnailUrl,
            durationSec = null,
            shape = FeeloTheme.shapes.thumbnail,
            modifier = Modifier.width(96.dp).aspectRatio(16f / 10f),
        )
        Spacer(Modifier.width(spacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.child_upnext_finished),
                style = textStyle,
                color = colors.successOnDark,
            )
            Text(
                text = video.titleAr,
                style = textStyle,
                color = colors.onDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(spacing.sm))
        Row(
            Modifier
                .defaultMinSize(minHeight = FeeloTheme.sizes.minTouchTarget)
                .clip(FeeloTheme.shapes.button)
                .background(colors.darkSurfaceHigh)
                .clickable(role = Role.Button, onClick = onReplay)
                .padding(horizontal = spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon = FeeloIcons.Replay, contentDescription = null, tint = colors.onDark, size = 20.dp)
            Spacer(Modifier.width(spacing.xs))
            Text(text = stringResource(Res.string.child_upnext_replay), style = textStyle, color = colors.onDark)
        }
    }
}

/**
 * The next video in the same collection: big light-yellow card, 16:9 thumbnail with a play
 * circle (decoration: the whole card is the button), then "اللي بعده في …" and the title right
 * under it.
 */
@Composable
private fun PrimaryChoice(video: Video, collectionTitle: String, onClick: () -> Unit) {
    val colors = FeeloTheme.colors
    val description = videoDescription(video, collectionTitle.ifBlank { null })
    Column(
        Modifier
            .fillMaxWidth()
            .clip(FeeloTheme.shapes.card)
            .background(colors.accentSoft)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description }
            .padding(FeeloTheme.spacing.md),
    ) {
        VideoThumbnail(
            thumbnailUrl = video.thumbnailUrl,
            durationSec = video.durationSec,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            center = {
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .background(colors.accent, FeeloTheme.shapes.pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon = FeeloIcons.PlayFilled, contentDescription = null, tint = colors.onAccent, size = 28.dp)
                }
            },
        )
        Spacer(Modifier.height(FeeloTheme.spacing.sm))
        Text(
            text = stringResource(Res.string.child_upnext_next_in, collectionTitle),
            style = FeeloTheme.typography.labelMedium,
            color = colors.onAccentSoftMuted,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = video.titleAr,
            style = FeeloTheme.typography.titleLarge,
            color = colors.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A suggestion by tag: 16:10 thumbnail, white title (2 lines), the collection under it. */
@Composable
private fun SuggestionCard(video: Video, collectionName: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = FeeloTheme.colors
    val description = videoDescription(video, collectionName)
    Column(
        modifier
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        VideoThumbnail(
            thumbnailUrl = video.thumbnailUrl,
            durationSec = video.durationSec,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f),
        )
        Spacer(Modifier.height(FeeloTheme.spacing.xs))
        Text(
            text = video.titleAr,
            style = FeeloTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
            color = colors.onDark,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (collectionName != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = collectionName,
                style = FeeloTheme.typography.labelSmall,
                color = colors.onDarkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Screen-reader text of a video card: title, collection, duration. */
@Composable
private fun videoDescription(video: Video, collectionName: String?): String {
    val duration = formatDuration(video.durationSec)
    return if (collectionName != null) {
        stringResource(Res.string.child_home_card_description, video.titleAr, collectionName, duration)
    } else {
        stringResource(Res.string.child_home_card_description_no_collection, video.titleAr, duration)
    }
}
