package br.ufpel.inpel.hub

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Density
import br.ufpel.inpel.hub.nav.AppState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("inpel_hub", MODE_PRIVATE)
        setContent {
            val state = remember { AppState(prefs) }
            // The design is a 390dp-wide frame: map it onto the real window width so every phone shows the
            // same layout and line breaks as the prototype. The user's font scale is kept.
            val width = LocalWindowInfo.current.containerSize.width
            val fontScale = LocalDensity.current.fontScale
            CompositionLocalProvider(LocalDensity provides Density(width / 390f, fontScale * state.textSize.scale)) {
                InpelApp(state)
            }
        }
    }
}
