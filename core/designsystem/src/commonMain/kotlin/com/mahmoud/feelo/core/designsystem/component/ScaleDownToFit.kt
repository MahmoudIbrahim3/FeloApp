package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints

/**
 * Measures its single child at its own size and scales it down (around its center) when the
 * space is smaller, in width or height. Never scales up. For illustrations that must give way on
 * short screens or large font scales (onboarding intro, DoneToday), so text is never cut.
 */
@Composable
fun ScaleDownToFit(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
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
