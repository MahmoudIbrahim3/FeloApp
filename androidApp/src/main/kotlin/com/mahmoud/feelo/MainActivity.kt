package com.mahmoud.feelo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Transparent system bars with dark icons: the app has no dark theme and almost every screen
        // is light. The dark screens (gate, grant, player, up next) switch to light icons with
        // DarkSystemBars(). "light" instead of the default "auto" also stops Android from drawing
        // its own white scrim behind the 3-button navigation bar, and keeps the icons dark when
        // the phone is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }
}
