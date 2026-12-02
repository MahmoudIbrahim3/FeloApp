package com.mahmoud.feelo.feature.child.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.feelo.core.designsystem.component.Text
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.model.DailyQuota
import com.mahmoud.feelo.core.model.QuotaUnit
import com.mahmoud.feelo.feature.child.resources.Res
import com.mahmoud.feelo.feature.child.resources.child_quota_minutes_pill
import com.mahmoud.feelo.feature.child.resources.child_quota_minutes_remaining
import com.mahmoud.feelo.feature.child.resources.child_quota_none
import com.mahmoud.feelo.feature.child.resources.child_quota_pill
import com.mahmoud.feelo.feature.child.resources.child_quota_remaining
import com.mahmoud.feelo.feature.child.resources.child_quota_remaining_of
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** "2 من 3" for videos, "4 من 10 دقيقة" for minutes. */
@Composable
fun quotaLabel(quota: DailyQuota): String = when (quota.unit) {
    QuotaUnit.Videos -> stringResource(
        Res.string.child_quota_pill,
        quota.used.toString(),
        quota.total.toString(),
    )
    QuotaUnit.Seconds -> stringResource(
        Res.string.child_quota_minutes_pill,
        (quota.used / 60).toString(),
        (quota.total / 60).toString(),
    )
}

/**
 * "فاضلك فيديو واحد" / "فاضلك فيديوهين" / "فاضلك 3 فيديوهات" / "فاضلك 11 فيديو", or
 * "فاضلك 12 دقيقة" for a minutes limit, or "خلصت فيديوهات النهارده".
 */
@Composable
fun remainingLabel(quota: DailyQuota): String {
    val remaining = quota.remaining
    if (quota.isReached) return stringResource(Res.string.child_quota_none)
    return when (quota.unit) {
        QuotaUnit.Videos -> pluralStringResource(Res.plurals.child_quota_remaining, remaining, remaining.toString())
        QuotaUnit.Seconds -> {
            val minutes = (remaining / 60).coerceAtLeast(1)
            pluralStringResource(Res.plurals.child_quota_minutes_remaining, minutes, minutes.toString())
        }
    }
}

/** [remainingLabel] for screen readers, with today's limit: "فاضلك فيديوهين من 6". */
@Composable
fun remainingDescription(quota: DailyQuota): String = when {
    quota.isReached || quota.unit == QuotaUnit.Seconds -> remainingLabel(quota)
    else -> pluralStringResource(
        Res.plurals.child_quota_remaining_of,
        quota.remaining,
        quota.remaining.toString(),
        quota.total.toString(),
    )
}

/** Round avatar: the child's first letter (ExtraBold, about half the circle) on their chosen color. */
@Composable
fun ChildAvatar(nickname: String, avatarColor: Long, size: Dp = 56.dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .background(Color(avatarColor), FeeloTheme.shapes.pill),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = nickname.take(1),
            style = FeeloTheme.typography.displayLarge.copy(
                fontSize = (size.value * 0.52f).sp,
                lineHeight = (size.value * 0.7f).sp,
            ),
            color = FeeloTheme.colors.ink,
        )
    }
}
