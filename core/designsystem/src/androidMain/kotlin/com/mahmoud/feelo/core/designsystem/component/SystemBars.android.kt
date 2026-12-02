package com.mahmoud.feelo.core.designsystem.component

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** How many dark screens are on screen now (main thread only). */
private var darkScreens = 0

@Composable
actual fun DarkSystemBars() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.context.findWindow()
        if (window == null || view.isInEditMode) return@DisposableEffect onDispose { }
        darkScreens++
        applyIcons(window, view)
        onDispose {
            darkScreens--
            applyIcons(window, view)
        }
    }
}

private fun applyIcons(window: Window, view: View) {
    val darkIcons = darkScreens <= 0
    WindowCompat.getInsetsController(window, view).apply {
        isAppearanceLightStatusBars = darkIcons
        isAppearanceLightNavigationBars = darkIcons
    }
}

private tailrec fun Context.findWindow(): Window? = when (this) {
    is Activity -> window
    is ContextWrapper -> baseContext.findWindow()
    else -> null
}
