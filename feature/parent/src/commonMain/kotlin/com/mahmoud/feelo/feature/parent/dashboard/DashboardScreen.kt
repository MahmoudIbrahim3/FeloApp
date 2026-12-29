package com.mahmoud.feelo.feature.parent.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.feelo.core.designsystem.component.AutoAddCollectionsRow
import com.mahmoud.feelo.core.designsystem.component.CoverTile
import com.mahmoud.feelo.core.designsystem.component.DailyLimitPicker
import com.mahmoud.feelo.core.designsystem.component.Icon
import com.mahmoud.feelo.core.designsystem.component.IconButtonLarge
import com.mahmoud.feelo.core.designsystem.component.IconButtonTone
import com.mahmoud.feelo.core.designsystem.component.NewBadge
import com.mahmoud.feelo.core.designsystem.component.ProgressTrack
import com.mahmoud.feelo.core.designsystem.component.PrimaryButton
import com.mahmoud.feelo.core.designsystem.component.PrimaryButtonTone
import com.mahmoud.feelo.core.designsystem.component.Text
import com.mahmoud.feelo.core.designsystem.component.Toggle
import com.mahmoud.feelo.core.designsystem.component.ageBandLabel
import com.mahmoud.feelo.core.designsystem.component.ageBandRange
import com.mahmoud.feelo.core.designsystem.component.ltrIsolate
import com.mahmoud.feelo.core.designsystem.component.nameIsolate
import com.mahmoud.feelo.core.designsystem.icon.FeeloIcon
import com.mahmoud.feelo.core.designsystem.icon.FeeloIcons
import com.mahmoud.feelo.core.designsystem.preview.FeeloPreview
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.domain.usecase.DailyLimitOptions
import com.mahmoud.feelo.core.domain.usecase.GetDailyQuotaUseCase
import com.mahmoud.feelo.core.domain.usecase.MINUTES_PER_EXTRA_VIDEO
import com.mahmoud.feelo.core.domain.usecase.canRemoveVideo
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.ChildProfile
import com.mahmoud.feelo.core.model.Collection
import com.mahmoud.feelo.core.model.CoverMark
import com.mahmoud.feelo.core.model.CoverStyle
import com.mahmoud.feelo.core.model.DailyLimit
import com.mahmoud.feelo.core.model.DailyQuota
import com.mahmoud.feelo.feature.parent.resources.Res
import com.mahmoud.feelo.feature.parent.resources.dash_about
import com.mahmoud.feelo.feature.parent.resources.dash_activity
import com.mahmoud.feelo.feature.parent.resources.dash_add_child
import com.mahmoud.feelo.feature.parent.resources.dash_child_chip
import com.mahmoud.feelo.feature.parent.resources.dash_child_locked
import com.mahmoud.feelo.feature.parent.resources.dash_collection_auto_added
import com.mahmoud.feelo.feature.parent.resources.dash_collection_new
import com.mahmoud.feelo.feature.parent.resources.dash_collection_off
import com.mahmoud.feelo.feature.parent.resources.dash_collection_on
import com.mahmoud.feelo.feature.parent.resources.dash_collection_row
import com.mahmoud.feelo.feature.parent.resources.dash_collection_row_labeled
import com.mahmoud.feelo.feature.parent.resources.dash_collections_caption
import com.mahmoud.feelo.feature.parent.resources.dash_collections_title
import com.mahmoud.feelo.feature.parent.resources.dash_grant_minutes_plus
import com.mahmoud.feelo.feature.parent.resources.dash_grant_title
import com.mahmoud.feelo.feature.parent.resources.dash_grant_videos_plus
import com.mahmoud.feelo.feature.parent.resources.dash_granted
import com.mahmoud.feelo.feature.parent.resources.dash_removed
import com.mahmoud.feelo.feature.parent.resources.dash_limit_minutes_caption
import com.mahmoud.feelo.feature.parent.resources.dash_limit_title
import com.mahmoud.feelo.feature.parent.resources.dash_limit_videos_caption
import com.mahmoud.feelo.feature.parent.resources.dash_lock
import com.mahmoud.feelo.feature.parent.resources.dash_minutes_count
import com.mahmoud.feelo.feature.parent.resources.dash_minutes_of
import com.mahmoud.feelo.feature.parent.resources.dash_minutes_watched
import com.mahmoud.feelo.feature.parent.resources.dash_new_add
import com.mahmoud.feelo.feature.parent.resources.dash_new_always
import com.mahmoud.feelo.feature.parent.resources.dash_new_not_now
import com.mahmoud.feelo.feature.parent.resources.dash_new_separator
import com.mahmoud.feelo.feature.parent.resources.dash_new_title
import com.mahmoud.feelo.feature.parent.resources.dash_new_title_neutral
import com.mahmoud.feelo.feature.parent.resources.dash_no_children
import com.mahmoud.feelo.feature.parent.resources.dash_subscribed
import com.mahmoud.feelo.feature.parent.resources.dash_subscription
import com.mahmoud.feelo.feature.parent.resources.dash_subtitle
import com.mahmoud.feelo.feature.parent.resources.dash_title
import com.mahmoud.feelo.feature.parent.resources.dash_today
import com.mahmoud.feelo.feature.parent.resources.dash_videos_of
import com.mahmoud.feelo.feature.parent.resources.dash_videos_watched
import kotlin.math.abs
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DashboardRoute(viewModel: DashboardViewModel, onEffect: (DashboardEffect) -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) { viewModel.effects.collect(onEffect) }
    DashboardScreen(state, viewModel::onEvent)
}

/** Parent.png. One column, centered and width-capped on tablets. */
@Composable
fun DashboardScreen(state: DashboardUiState, onEvent: (DashboardEvent) -> Unit, modifier: Modifier = Modifier) {
    val colors = FeeloTheme.colors
    val spacing = FeeloTheme.spacing
    Box(
        modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = spacing.gutter, end = spacing.gutter, top = spacing.md, bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Header(onLock = { onEvent(DashboardEvent.LockClicked) })
            when (state) {
                DashboardUiState.Loading -> Unit
                DashboardUiState.NoChildren -> {
                    Text(stringResource(Res.string.dash_no_children), style = FeeloTheme.typography.bodyLarge, color = colors.muted)
                    AddChildButton { onEvent(DashboardEvent.AddChildClicked) }
                }
                is DashboardUiState.Content -> Content(state, onEvent)
            }
        }
    }
}

@Composable
private fun Header(onLock: () -> Unit) {
    val colors = FeeloTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.dash_title), style = FeeloTheme.typography.displayMedium, color = colors.ink)
            Text(
                stringResource(Res.string.dash_subtitle),
                style = FeeloTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = colors.muted,
            )
        }
        IconButtonLarge(
            icon = FeeloIcons.Lock,
            contentDescription = stringResource(Res.string.dash_lock),
            onClick = onLock,
            tone = IconButtonTone.Ink,
            iconSize = 24.dp,
        )
    }
}

@Composable
private fun Content(state: DashboardUiState.Content, onEvent: (DashboardEvent) -> Unit) {
    val spacing = FeeloTheme.spacing
    // 20dp under the header (the column adds 16).
    ChildSwitcher(state, onEvent, Modifier.padding(top = spacing.xxs))
    TodayCard(
        quota = state.quota,
        onGrant = { onEvent(DashboardEvent.GrantExtra(it)) },
        onRemove = { onEvent(DashboardEvent.RemoveVideo) },
    )
    Card {
        CardHeader(
            title = stringResource(Res.string.dash_limit_title),
            caption = stringResource(
                if (state.selected.dailyLimit is DailyLimit.Minutes) Res.string.dash_limit_minutes_caption else Res.string.dash_limit_videos_caption,
            ),
        )
        Spacer(Modifier.height(spacing.md))
        DailyLimitPicker(
            limit = state.selected.dailyLimit,
            onChange = { onEvent(DashboardEvent.LimitChanged(it)) },
            videoOptions = DailyLimitOptions.videos,
            minuteOptions = DailyLimitOptions.minutes,
            defaultMinutes = DailyLimitOptions.DEFAULT_MINUTES,
        )
    }
    state.newCollections?.let { NewCollections(it, state.selected.nickname, onEvent) }
    Card {
        CardHeader(
            title = stringResource(Res.string.dash_collections_title),
            caption = stringResource(Res.string.dash_collections_caption, ageBandRange(state.selected.ageBand, isolated = true)),
        )
        Spacer(Modifier.height(spacing.xs))
        AutoAddCollectionsRow(
            checked = state.selected.autoAddNewCollections,
            onCheckedChange = { onEvent(DashboardEvent.AutoAddChanged(it)) },
        )
        state.collections.forEach { toggle ->
            Box(Modifier.fillMaxWidth().height(1.dp).background(FeeloTheme.colors.divider))
            CollectionRow(toggle) { on -> onEvent(DashboardEvent.CollectionToggled(toggle.collection.id, on)) }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            LinkCard(FeeloIcons.Chart, FeeloTheme.colors.ink, stringResource(Res.string.dash_activity), Modifier.weight(1f)) {
                onEvent(DashboardEvent.ActivityClicked)
            }
            if (state.isSubscribed) {
                LinkCard(FeeloIcons.Check, FeeloTheme.colors.success, stringResource(Res.string.dash_subscribed), Modifier.weight(1f)) {
                    onEvent(DashboardEvent.SubscriptionClicked)
                }
            } else {
                LinkCard(FeeloIcons.Star, FeeloTheme.colors.accent, stringResource(Res.string.dash_subscription), Modifier.weight(1f)) {
                    onEvent(DashboardEvent.SubscriptionClicked)
                }
            }
        }
        LinkCard(FeeloIcons.Info, FeeloTheme.colors.muted, stringResource(Res.string.dash_about), Modifier.fillMaxWidth()) {
            onEvent(DashboardEvent.AboutClicked)
        }
    }
}

/** Child chips. Free plan: children after the first carry a lock and open the paywall. */
@Composable
private fun ChildSwitcher(state: DashboardUiState.Content, onEvent: (DashboardEvent) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(FeeloTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(state.children, key = { it.id }) { child ->
            ChildChip(
                child = child,
                selected = child.id == state.selected.id,
                locked = child.id in state.lockedChildIds,
                onClick = { onEvent(DashboardEvent.SelectChild(child.id)) },
            )
        }
        if (state.addChild != AddChildAction.Hidden) {
            item { AddChildButton { onEvent(DashboardEvent.AddChildClicked) } }
        }
    }
}

/**
 * One child: their avatar (initial in white on the picked color), then "عُمر · 6–8 سنين" with the
 * age range LTR-isolated so it never merges with the name. Selected = yellow; others white with
 * a light border. A locked child (free plan) shows a lock after the name.
 */
@Composable
private fun ChildChip(child: ChildProfile, selected: Boolean, locked: Boolean, onClick: () -> Unit) {
    val colors = FeeloTheme.colors
    val shape = FeeloTheme.shapes.pill
    val label = stringResource(Res.string.dash_child_chip, child.nickname, ageBandLabel(child.ageBand, isolated = true))
    val description = if (locked) stringResource(Res.string.dash_child_locked, label) else label
    Row(
        Modifier
            .height(FeeloTheme.sizes.minTouchTarget)
            .clip(shape)
            .background(if (selected) colors.accent else colors.surface)
            .then(if (selected) Modifier else Modifier.border(1.dp, colors.divider, shape))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description }
            .padding(start = FeeloTheme.spacing.xs, end = FeeloTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(32.dp).background(Color(child.avatarColor), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                child.nickname.trim().take(1),
                style = FeeloTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.onDark,
            )
        }
        Spacer(Modifier.size(FeeloTheme.spacing.xs))
        Text(
            label,
            style = FeeloTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
            maxLines = 1,
        )
        if (locked) {
            Spacer(Modifier.size(FeeloTheme.spacing.xs))
            Icon(FeeloIcons.Lock, contentDescription = null, tint = colors.ink, size = 16.dp)
        }
    }
}

/** Dashed "+" circle at the end of the child chips. */
@Composable
private fun AddChildButton(onClick: () -> Unit) {
    val colors = FeeloTheme.colors
    val description = stringResource(Res.string.dash_add_child)
    Box(
        Modifier
            .size(FeeloTheme.sizes.minTouchTarget)
            .drawBehind {
                drawCircle(
                    color = colors.border,
                    radius = size.minDimension / 2 - 1.dp.toPx(),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(FeeloIcons.Plus, contentDescription = null, tint = colors.muted)
    }
}

/** "النهارده": usage against the limit, and -1 / +1 / +3 for today. */
@Composable
private fun TodayCard(quota: DailyQuota, onGrant: (Int) -> Unit, onRemove: () -> Unit) {
    val colors = FeeloTheme.colors
    val spacing = FeeloTheme.spacing
    val minutesMode = quota.limit is DailyLimit.Minutes
    val minutesWatched = quota.secondsWatched / 60
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(Res.string.dash_today),
                style = FeeloTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            // The other unit: minutes watched in videos mode, videos watched in minutes mode.
            Text(
                text = if (minutesMode) {
                    pluralStringResource(Res.plurals.dash_videos_watched, quota.videosWatched, quota.videosWatched.toString())
                } else {
                    pluralStringResource(Res.plurals.dash_minutes_watched, minutesWatched, minutesWatched.toString())
                },
                style = FeeloTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = colors.muted,
            )
        }
        Spacer(Modifier.height(spacing.md))
        Row {
            val big = if (minutesMode) quota.used / 60 else quota.used
            val small = if (minutesMode) {
                pluralStringResource(Res.plurals.dash_minutes_of, big, big.toString(), (quota.total / 60).toString())
            } else {
                pluralStringResource(Res.plurals.dash_videos_of, quota.total, quota.total.toString())
            }
            Text(
                big.toString(),
                style = FeeloTheme.typography.displayLarge.copy(fontSize = 40.sp, lineHeight = 48.sp),
                color = colors.ink,
                modifier = Modifier.alignByBaseline(),
            )
            Spacer(Modifier.size(spacing.xs))
            Text(small, style = FeeloTheme.typography.bodyLarge, color = colors.muted, modifier = Modifier.alignByBaseline())
        }
        Spacer(Modifier.height(spacing.md))
        ProgressTrack(fraction = if (quota.total <= 0) 1f else quota.used.toFloat() / quota.total)
        Spacer(Modifier.height(spacing.xl))
        Text(
            text = when {
                quota.extraVideosGranted > 0 ->
                    stringResource(Res.string.dash_granted, grantedAmount(quota.extraVideosGranted, minutesMode))
                quota.extraVideosGranted < 0 ->
                    stringResource(Res.string.dash_removed, grantedAmount(-quota.extraVideosGranted, minutesMode))
                else -> stringResource(Res.string.dash_grant_title)
            },
            style = FeeloTheme.typography.labelMedium,
            color = colors.muted,
        )
        Spacer(Modifier.height(spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            listOf(-1, 1, 3).forEach { videos ->
                PrimaryButton(
                    text = grantLabel(videos, minutesMode),
                    onClick = { if (videos < 0) onRemove() else onGrant(videos) },
                    enabled = videos > 0 || quota.canRemoveVideo,
                    tone = PrimaryButtonTone.Cream,
                    shape = FeeloTheme.shapes.cardSmall,
                    // Three in a row: less side padding, and more room for the longer "+3 فيديوهات".
                    horizontalPadding = spacing.xs,
                    modifier = Modifier.weight(if (videos == 3 && !minutesMode) 1.3f else 1f),
                )
            }
        }
    }
}

/**
 * "-1 فيديو" / "+1 فيديو" / "+3 فيديوهات", or in minutes mode "-10 دقايق" / "+10 دقايق" / "+30 دقيقة".
 * The signed number is LTR-isolated so the sign stays before the number in the RTL sentence.
 */
@Composable
private fun grantLabel(videos: Int, minutesMode: Boolean): String {
    val sign = if (videos < 0) "-" else "+"
    val count = abs(videos)
    return if (minutesMode) {
        val minutes = count * MINUTES_PER_EXTRA_VIDEO
        pluralStringResource(Res.plurals.dash_grant_minutes_plus, minutes, ltrIsolate("$sign$minutes"))
    } else {
        pluralStringResource(Res.plurals.dash_grant_videos_plus, count, ltrIsolate("$sign$count"))
    }
}

/** Videos already added or removed today: "3 فيديوهات" or "30 دقيقة". */
@Composable
private fun grantedAmount(videos: Int, minutesMode: Boolean): String =
    if (minutesMode) {
        val minutes = videos * MINUTES_PER_EXTRA_VIDEO
        pluralStringResource(Res.plurals.dash_minutes_count, minutes, minutes.toString())
    } else {
        pluralStringResource(Res.plurals.dash_videos_watched, videos, videos.toString())
    }

/**
 * Collections waiting for the parent: their names and three answers. Built from the dashboard's
 * card and buttons (no design image yet).
 */
@Composable
private fun NewCollections(card: NewCollectionsCard, childName: String, onEvent: (DashboardEvent) -> Unit) {
    val colors = FeeloTheme.colors
    val spacing = FeeloTheme.spacing
    Card {
        Text(
            stringResource(
                if (card.neutral) Res.string.dash_new_title_neutral else Res.string.dash_new_title,
                nameIsolate(childName.trim()),
            ),
            style = FeeloTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
        )
        Spacer(Modifier.height(spacing.xs))
        Text(
            card.collections.joinToString(stringResource(Res.string.dash_new_separator) + " ") { it.titleAr },
            style = FeeloTheme.typography.bodyMedium,
            color = colors.muted,
        )
        Spacer(Modifier.height(spacing.md))
        PrimaryButton(
            text = stringResource(Res.string.dash_new_add),
            onClick = { onEvent(DashboardEvent.AddNewClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(spacing.xs))
        PrimaryButton(
            text = stringResource(Res.string.dash_new_always),
            onClick = { onEvent(DashboardEvent.AlwaysAddNewClicked) },
            tone = PrimaryButtonTone.Cream,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(spacing.xxs))
        Box(
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = FeeloTheme.sizes.minTouchTarget)
                .clip(FeeloTheme.shapes.button)
                .clickable(role = Role.Button) { onEvent(DashboardEvent.NotNowClicked) },
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(Res.string.dash_new_not_now), style = FeeloTheme.typography.labelLarge, color = colors.primary)
        }
    }
}

/**
 * One collection: its cover tile (same style as Home), name and video count, and the switch.
 * The whole row is one switch for screen readers: "{name}، 48 فيديو، مفعّلة", then its label if any.
 */
@Composable
private fun CollectionRow(toggle: CollectionToggle, onChange: (Boolean) -> Unit) {
    val colors = FeeloTheme.colors
    val collection = toggle.collection
    val count = pluralStringResource(Res.plurals.dash_videos_watched, toggle.videoCount, toggle.videoCount.toString())
    val label = when (toggle.label) {
        CollectionLabel.New -> stringResource(Res.string.dash_collection_new)
        CollectionLabel.AutoAdded -> stringResource(Res.string.dash_collection_auto_added)
        null -> null
    }
    val row = stringResource(
        Res.string.dash_collection_row,
        collection.titleAr,
        count,
        stringResource(if (toggle.allowed) Res.string.dash_collection_on else Res.string.dash_collection_off),
    )
    val description = if (label == null) row else stringResource(Res.string.dash_collection_row_labeled, row, label)
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .toggleable(value = toggle.allowed, role = Role.Switch, onValueChange = onChange)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 12dp corners.
        CoverTile(style = collection.cover, size = 40.dp, shape = FeeloTheme.shapes.thumbnail)
        Spacer(Modifier.size(FeeloTheme.spacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                collection.titleAr,
                style = FeeloTheme.typography.labelLarge,
                color = if (toggle.allowed) colors.ink else colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(count, style = FeeloTheme.typography.bodySmall.copy(fontSize = 12.sp), color = colors.muted, maxLines = 1)
                if (label != null) {
                    Spacer(Modifier.size(FeeloTheme.spacing.xs))
                    NewBadge(text = label)
                }
            }
        }
        Toggle(checked = toggle.allowed, onCheckedChange = onChange)
    }
}

@Composable
private fun LinkCard(icon: FeeloIcon, tint: Color, text: String, modifier: Modifier, onClick: () -> Unit) {
    val colors = FeeloTheme.colors
    Row(
        modifier
            .defaultMinSize(minHeight = FeeloTheme.sizes.buttonHeight)
            .clip(FeeloTheme.shapes.cardSmall)
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = FeeloTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, size = 20.dp)
        Spacer(Modifier.size(FeeloTheme.spacing.xs))
        Text(text, style = FeeloTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = colors.ink)
    }
}

/** White card: 24dp corners, 20dp padding. Each card sets its own inner gaps. */
@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(FeeloTheme.colors.surface, FeeloTheme.shapes.card)
            .padding(FeeloTheme.spacing.lg),
        content = content,
    )
}

@Composable
private fun CardHeader(title: String, caption: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = FeeloTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
            color = FeeloTheme.colors.ink,
            modifier = Modifier.weight(1f),
        )
        Text(caption, style = FeeloTheme.typography.bodySmall, color = FeeloTheme.colors.muted)
    }
}

// region Previews

// Sample data for previews only (never shown in the app).
private const val PREVIEW_CHILD = "عُمر"
private const val PREVIEW_COLLECTION = "الحروف"

private val previewChild = ChildProfile("c1", PREVIEW_CHILD, 0xFFFFB627, AgeBand.A6_8, setOf("letters"), DailyLimit.Minutes(30))
private val previewContent = DashboardUiState.Content(
    children = listOf(previewChild, previewChild.copy(id = "c2", ageBand = AgeBand.A9_12)),
    selected = previewChild,
    quota = GetDailyQuotaUseCase.computeQuota(DailyLimit.Minutes(30), 0, emptyList()).copy(used = 18 * 60, videosWatched = 2, secondsWatched = 18 * 60),
    collections = listOf(
        CollectionToggle(Collection("letters", "letters", PREVIEW_COLLECTION, CoverStyle(0xFFFFE6B0, 0xFF8A5A00, CoverMark.Glyph("أ")), setOf(AgeBand.A6_8), 1), true),
        CollectionToggle(Collection("stories", "stories", PREVIEW_COLLECTION, CoverStyle(0xFFFFE3C7, 0xFFA3530E, CoverMark.Icon("moon")), setOf(AgeBand.A6_8), 2), false),
    ),
    lockedChildIds = setOf("c2"),
    addChild = AddChildAction.Subscribe,
)
private val previewNewContent = previewContent.copy(
    collections = previewContent.collections.zip(listOf(CollectionLabel.AutoAdded, CollectionLabel.New)) { row, label -> row.copy(label = label) },
    newCollections = NewCollectionsCard(listOf(previewContent.collections.last().collection), neutral = false),
)

@Preview
@Composable
private fun DashboardPreview() = FeeloPreview { DashboardScreen(previewContent, {}) }

@Preview
@Composable
private fun DashboardNewCollectionsPreview() = FeeloPreview { DashboardScreen(previewNewContent, {}) }

@Preview
@Composable
private fun DashboardLoadingPreview() = FeeloPreview { DashboardScreen(DashboardUiState.Loading, {}) }

@Preview
@Composable
private fun DashboardNoChildrenPreview() = FeeloPreview { DashboardScreen(DashboardUiState.NoChildren, {}) }

// endregion
