package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahmoud.feelo.core.designsystem.preview.FeeloPreview
import com.mahmoud.feelo.core.designsystem.preview.ShowcaseColumn
import com.mahmoud.feelo.core.designsystem.resources.Res
import com.mahmoud.feelo.core.designsystem.resources.ds_auto_add_body
import com.mahmoud.feelo.core.designsystem.resources.ds_auto_add_title
import com.mahmoud.feelo.core.designsystem.resources.ds_new
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import org.jetbrains.compose.resources.stringResource

/** Small yellow pill with navy text: "جديد" by default. Not clickable. */
@Composable
fun NewBadge(modifier: Modifier = Modifier, text: String = stringResource(Res.string.ds_new)) {
    val colors = FeeloTheme.colors
    Text(
        text = text,
        style = FeeloTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = colors.onAccent,
        maxLines = 1,
        modifier = modifier
            .background(colors.accent, FeeloTheme.shapes.pill)
            .padding(horizontal = FeeloTheme.spacing.xs, vertical = FeeloTheme.spacing.xxxs),
    )
}

/** "Something is waiting" mark on an icon button. Yellow alone fades on white, so it has a navy edge. */
@Composable
internal fun AttentionDot(modifier: Modifier = Modifier) {
    val colors = FeeloTheme.colors
    Box(
        modifier
            .size(12.dp)
            .background(colors.accent, FeeloTheme.shapes.pill)
            .border(1.5.dp, colors.ink, FeeloTheme.shapes.pill),
    )
}

/**
 * The "add new collections automatically" setting, the same in onboarding and on the dashboard.
 * The whole row is one switch, also for screen readers.
 */
@Composable
fun AutoAddCollectionsRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = FeeloTheme.colors
    val title = stringResource(Res.string.ds_auto_add_title)
    val body = stringResource(Res.string.ds_auto_add_body)
    val description = "$title. $body"
    Row(
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .clearAndSetSemantics { contentDescription = description }
            .padding(vertical = FeeloTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = FeeloTheme.typography.labelLarge, color = colors.ink)
            Text(body, style = FeeloTheme.typography.bodySmall, color = colors.muted)
        }
        Spacer(Modifier.width(FeeloTheme.spacing.sm))
        Toggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// region Showcase

@Preview
@Composable
private fun NewCollectionControlsPreview() = FeeloPreview {
    ShowcaseColumn {
        NewBadge()
        AttentionDot()
        AutoAddCollectionsRow(checked = true, onCheckedChange = {})
        AutoAddCollectionsRow(checked = false, onCheckedChange = {})
    }
}

// endregion
