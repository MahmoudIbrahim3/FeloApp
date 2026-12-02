package com.mahmoud.feelo.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

/**
 * Tells the iOS host when the status bar text should be light (a dark screen is showing) or dark.
 * With the SwiftUI host the status bar style is SwiftUI's to decide, so ContentView.swift listens
 * here (through `MainViewController`) and switches its color scheme.
 */
object StatusBarBridge {
    /** How many dark screens are on screen now (main thread only). */
    private var darkScreens = 0

    /** Called with true when light status bar text is needed, false when dark. Called once when set. */
    var onDarkChanged: ((Boolean) -> Unit)? = null
        set(value) {
            field = value
            value?.invoke(darkScreens > 0)
        }

    internal fun change(delta: Int) {
        val before = darkScreens > 0
        darkScreens += delta
        val after = darkScreens > 0
        if (before != after) onDarkChanged?.invoke(after)
    }
}

@Composable
actual fun DarkSystemBars() {
    DisposableEffect(Unit) {
        StatusBarBridge.change(+1)
        onDispose { StatusBarBridge.change(-1) }
    }
}
