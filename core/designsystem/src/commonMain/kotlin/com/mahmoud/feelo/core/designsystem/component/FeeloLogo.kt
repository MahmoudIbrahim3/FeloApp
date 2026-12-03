package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahmoud.feelo.core.designsystem.resources.Res
import com.mahmoud.feelo.core.designsystem.resources.feelo_logo
import org.jetbrains.compose.resources.painterResource

/**
 * The Feelo logo: the elephant on its purple tile, rounded like the app icon.
 * Decorative by default (the app name is usually written next to it); pass [contentDescription]
 * when it stands alone. Its purple lives only inside the logo, never in the UI palette.
 */
@Composable
fun FeeloLogo(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(Res.drawable.feelo_logo),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            // Same corner ratio as an app icon (about 22% of the side).
            .clip(RoundedCornerShape(size * 0.22f)),
    )
}
