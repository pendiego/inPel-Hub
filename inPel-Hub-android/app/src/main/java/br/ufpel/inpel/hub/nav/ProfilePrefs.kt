package br.ufpel.inpel.hub.nav

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

private const val PROFILE_PREFS = "inpel_profile"
private const val KEY_WHATSAPP_ALERTS = "whatsapp_alerts"

@Composable
fun rememberWhatsappAlerts(context: Context): MutableState<Boolean> {
    val prefs = remember { context.applicationContext.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE) }
    return remember(prefs) {
        PersistedFlag(mutableStateOf(prefs.getBoolean(KEY_WHATSAPP_ALERTS, true)), prefs)
    }
}

private class PersistedFlag(
    private val flag: MutableState<Boolean>,
    private val prefs: SharedPreferences,
) : MutableState<Boolean> by flag {
    override var value: Boolean
        get() = flag.value
        set(next) {
            flag.value = next
            prefs.edit().putBoolean(KEY_WHATSAPP_ALERTS, next).apply()
        }
}
