package br.ufpel.inpel.hub.nav

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Transition { Push, Dissolve, Instant }

class AppState(private val prefs: SharedPreferences) {
    private val stack = mutableStateListOf<Screen>(
        if (prefs.getBoolean(KEY_ONBOARDED, false)) Screen.Agenda else Screen.Welcome,
    )

    var transition by mutableStateOf(Transition.Dissolve)
        private set

    val current: Screen get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1

    /** Agenda 01 (false) vs 02 (true): card 1 attendance state, drives the toast. */
    var goingCard1 by mutableStateOf(false)

    /** Ideas 08/08b/08c and detail 09/09b: like flags of idea 1 (Maria Silva) and idea 2 (João Pereira). */
    var likedIdea1 by mutableStateOf(true)
    var likedIdea2 by mutableStateOf(false)

    /** Comments the user published on idea 1 (09d), oldest first. */
    val myComments = mutableStateListOf<String>()

    /** Onboarding 00c choices, shown again in Perfil 10. */
    var bairro by mutableStateOf("Fragata")
    val interesses = mutableStateListOf("Tecnologia", "Acessibilidade")

    /** Last idea sent from Propor ideia (06), shown on Ideia enviada (07). Reply: 0 WhatsApp, 1 e-mail, 2 none. */
    var sentIdea by mutableStateOf("")
    var sentIdeaBairro by mutableStateOf("")
    var sentIdeaReply by mutableStateOf(0)

    /** Push adds on top; Dissolve and Instant replace the top route. */
    fun navigate(screen: Screen, transition: Transition = Transition.Push) {
        this.transition = transition
        if (transition == Transition.Push) stack.add(screen) else stack[stack.lastIndex] = screen
    }

    fun back() {
        transition = Transition.Instant
        stack.removeAt(stack.lastIndex)
    }

    fun finishOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()
        transition = Transition.Dissolve
        stack.clear()
        stack.add(Screen.Agenda)
    }

    companion object {
        const val KEY_ONBOARDED = "onboarded"
    }
}
