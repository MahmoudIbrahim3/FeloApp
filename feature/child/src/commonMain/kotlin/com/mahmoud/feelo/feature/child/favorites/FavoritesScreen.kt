package com.mahmoud.feelo.feature.child.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.feelo.core.designsystem.component.EmptyState
import com.mahmoud.feelo.core.designsystem.component.Icon
import com.mahmoud.feelo.core.designsystem.component.Text
import com.mahmoud.feelo.core.designsystem.component.VideoThumbnail
import com.mahmoud.feelo.core.designsystem.icon.FeeloIcons
import com.mahmoud.feelo.core.designsystem.text.formatDuration
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.designsystem.theme.LocalWindowSize
import com.mahmoud.feelo.core.designsystem.theme.WindowSize
import com.mahmoud.feelo.core.domain.usecase.FavoriteItem
import com.mahmoud.feelo.feature.child.common.ChildTab
import com.mahmoud.feelo.feature.child.common.ChildTabsScaffold
import com.mahmoud.feelo.feature.child.resources.Res
import com.mahmoud.feelo.feature.child.resources.child_favorite_remove_named
import com.mahmoud.feelo.feature.child.resources.child_favorites_count
import com.mahmoud.feelo.feature.child.resources.child_favorites_count_description
import com.mahmoud.feelo.feature.child.resources.child_favorites_empty_message
import com.mahmoud.feelo.feature.child.resources.child_favorites_empty_title
import com.mahmoud.feelo.feature.child.resources.child_favorites_note
import com.mahmoud.feelo.feature.child.resources.child_favorites_subtitle
import com.mahmoud.feelo.feature.child.resources.child_favorites_title
import com.mahmoud.feelo.feature.child.resources.child_home_card_description
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Favorites tab: route wiring. The lock on the tablet rail opens the parental gate. */
@Composable
fun FavoritesRoute(
    viewModel: FavoritesViewModel,
    onEffect: (FavoritesEffect) -> Unit,
    onSelectTab: (ChildTab) -> Unit,
    onLock: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect(onEffect)
    }
    ChildTabsScaffold(
        selected = ChildTab.Favorites,
        onSelectTab = onSelectTab,
        onLock = onLock,
    ) {
        FavoritesScreen(state, viewModel::onEvent)
    }
}

@Composable
fun FavoritesScreen(
    state: FavoritesUiState,
    onEvent: (FavoritesEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val expanded = LocalWindowSize.current == WindowSize.Expanded
    val spacing = FeeloTheme.spacing
    val colors = FeeloTheme.colors
    val columns = if (expanded) 3 else 2

    Box(modifier.fillMaxSize().background(colors.childBackground).statusBarsPadding()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = spacing.gutter, end = spacing.gutter, bottom = spacing.xxl),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                val count = (state as? FavoritesUiState.Content)?.items?.size ?: 0
                // 24dp from the top, 32dp to the first row (12 here + the 20dp row gap).
                FavoritesHeader(count, Modifier.padding(top = spacing.xl, bottom = spacing.sm))
            }

            when (state) {
                FavoritesUiState.Loading -> Unit
                is FavoritesUiState.Content -> if (state.isEmpty) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyState(
                            icon = FeeloIcons.Heart,
                            title = stringResource(Res.string.child_favorites_empty_title),
                            message = stringResource(Res.string.child_favorites_empty_message),
                            iconTint = colors.heart,
                        )
                    }
                } else {
                    items(state.items, key = { it.video.youtubeId }) { favorite ->
                        FavoriteCard(favorite, onEvent)
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        NoteCard()
                    }
                }
            }
        }
    }
}

/** "المفضلة" and its subtitle, with the count pill on the end side (hidden when empty). */
@Composable
private fun FavoritesHeader(count: Int, modifier: Modifier = Modifier) {
    val colors = FeeloTheme.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.child_favorites_title),
                // A tighter line than displayMedium's 40sp, so the subtitle sits close under it.
                style = FeeloTheme.typography.displayMedium.copy(lineHeight = 32.sp),
                color = colors.ink,
                maxLines = 1,
            )
            Text(
                text = stringResource(Res.string.child_favorites_subtitle),
                style = FeeloTheme.typography.labelMedium,
                color = colors.muted,
            )
        }
        if (count > 0) {
            Spacer(Modifier.width(FeeloTheme.spacing.sm))
            CountPill(count)
        }
    }
}

/** "♥ 8 فيديوهات": not clickable; screen readers hear "8 فيديوهات في المفضلة". */
@Composable
private fun CountPill(count: Int) {
    val colors = FeeloTheme.colors
    val description = pluralStringResource(Res.plurals.child_favorites_count_description, count, count.toString())
    Row(
        Modifier
            .height(28.dp)
            .background(colors.accentSoft, FeeloTheme.shapes.pill)
            .padding(horizontal = FeeloTheme.spacing.sm)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(FeeloIcons.HeartFilled, contentDescription = null, tint = colors.heart, size = 12.dp)
        Spacer(Modifier.width(FeeloTheme.spacing.xxs))
        Text(
            text = pluralStringResource(Res.plurals.child_favorites_count, count, count.toString()),
            style = FeeloTheme.typography.badge.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.accentDeep,
            maxLines = 1,
        )
    }
}

/**
 * One favorite: 16:9 thumbnail (YouTube badge and duration only), then the title with the
 * unfavorite heart at the end of its row, then the collection chip in the collection's colors.
 * The card is one clickable element ("title، collection، duration"); the heart is its own button.
 */
@Composable
private fun FavoriteCard(favorite: FavoriteItem, onEvent: (FavoritesEvent) -> Unit) {
    val colors = FeeloTheme.colors
    val video = favorite.video
    val collection = favorite.collection
    val description = stringResource(
        Res.string.child_home_card_description,
        video.titleAr,
        collection.titleAr,
        formatDuration(video.durationSec),
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onEvent(FavoritesEvent.VideoClicked(video.youtubeId)) }
            // The heart stays a separate button: a clickable child is never merged into the card.
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        VideoThumbnail(
            thumbnailUrl = video.thumbnailUrl,
            durationSec = video.durationSec,
            // 16dp corners.
            shape = FeeloTheme.shapes.iconButton,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clearAndSetSemantics { },
        )
        Spacer(Modifier.height(FeeloTheme.spacing.xs))
        // Title and chip stack tightly; the heart sits beside the title. Its 48dp touch area is
        // as tall as title + chip, so it adds no space between them.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FeeloTheme.spacing.xxs)) {
                Text(
                    text = video.titleAr,
                    style = FeeloTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clearAndSetSemantics { },
                )
                CollectionChip(collection.titleAr, collection.cover.bg, collection.cover.fg)
            }
            UnfavoriteButton(
                title = video.titleAr,
                // The visible 24dp circle lines up with the thumbnail's end edge and is centered
                // on the title line (24dp tall): shift the 48dp touch area by its 12dp margin.
                modifier = Modifier.offset(x = HeartTouchMargin, y = -HeartTouchMargin),
            ) { onEvent(FavoritesEvent.Unfavorite(video.youtubeId)) }
        }
    }
}

/** Space between the heart's 24dp circle and its 48dp touch area, on each side. */
private val HeartTouchMargin = 12.dp

/** 24dp soft-red circle with a red heart, in a 48dp touch area. "شيل {title} من المفضلة". */
@Composable
private fun UnfavoriteButton(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = FeeloTheme.colors
    val description = stringResource(Res.string.child_favorite_remove_named, title)
    Box(
        modifier
            .size(FeeloTheme.sizes.minTouchTarget)
            .clip(FeeloTheme.shapes.pill)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(24.dp).background(colors.dangerSoft, FeeloTheme.shapes.pill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(FeeloIcons.HeartFilled, contentDescription = null, tint = colors.heart, size = 12.dp)
        }
    }
}

/** The collection's name on its own cover colors; wraps its content. */
@Composable
private fun CollectionChip(title: String, bg: Long, fg: Long) {
    Box(
        Modifier
            .height(20.dp)
            .background(Color(bg), FeeloTheme.shapes.pill)
            .padding(horizontal = FeeloTheme.spacing.xs)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = FeeloTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold),
            color = Color(fg),
            maxLines = 1,
        )
    }
}

@Composable
private fun NoteCard() {
    val colors = FeeloTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.surface, FeeloTheme.shapes.cardSmall)
            .padding(FeeloTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon = FeeloIcons.Info, contentDescription = null, tint = colors.muted, size = 22.dp)
        Spacer(Modifier.width(FeeloTheme.spacing.sm))
        Text(
            text = stringResource(Res.string.child_favorites_note),
            style = FeeloTheme.typography.bodyMedium,
            color = colors.muted,
            modifier = Modifier.weight(1f),
        )
    }
}
