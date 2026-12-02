package com.mahmoud.feelo

import androidx.compose.ui.window.ComposeUIViewController
import com.mahmoud.feelo.core.designsystem.component.StatusBarBridge
import com.mahmoud.feelo.di.initKoin
import platform.UIKit.UIViewController

/**
 * The Compose app for the iOS host (ContentView.swift). [onDarkStatusBarChange] gets true while a
 * dark screen (gate, grant, player, up next) is showing, so the host can turn the status bar text
 * light, and false otherwise.
 */
@Suppress("FunctionName", "unused") // Called from Swift (ContentView.swift).
fun MainViewController(onDarkStatusBarChange: (Boolean) -> Unit): UIViewController {
    initKoin()
    StatusBarBridge.onDarkChanged = onDarkStatusBarChange
    return ComposeUIViewController { App() }
}
