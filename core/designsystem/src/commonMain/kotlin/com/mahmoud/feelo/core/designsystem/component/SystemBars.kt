package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.runtime.Composable

/**
 * Call at the top of a screen with a dark background (gate, grant, player, up next): while it is
 * on screen, the status and navigation bar icons turn light. The app's default is dark icons on
 * transparent bars (set once in MainActivity). Several dark screens may overlap during a
 * navigation transition; the icons go back to dark only when the last one leaves.
 */
@Composable
expect fun DarkSystemBars()
